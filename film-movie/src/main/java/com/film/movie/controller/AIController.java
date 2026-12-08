package com.film.movie.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI助手控制器 - 对接扣子(Coze)智能体平台（流式模式）
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final RestTemplate externalRestTemplate;
    private final ObjectMapper objectMapper;

    @Value("${coze.api-key:}")
    private String cozeApiKey;

    @Value("${coze.bot-id:}")
    private String cozeBotId;

    @Value("${coze.base-url:https://api.coze.cn}")
    private String cozeBaseUrl;

    // 用户会话映射: userId -> conversationId
    private final ConcurrentHashMap<String, String> conversationMap = new ConcurrentHashMap<>();

    // 构造器注入（@Qualifier指定使用externalRestTemplate这个Bean）
    public AIController(@Qualifier("externalRestTemplate") RestTemplate externalRestTemplate,
                        ObjectMapper objectMapper) {
        this.externalRestTemplate = externalRestTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 发起AI对话（流式模式，实时获取回复）
     * POST /api/ai/chat
     */
    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> request) {
        //提取请求参数
        String message = request.get("message");
        String userId = request.getOrDefault("userId", "anonymous");
        String conversationId = request.get("conversationId");

        // 判断字符串是否为空或只包含空白字符
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("code", 400, "message", "消息不能为空"));
        }

        // 检查Coze配置是否完整
        if (cozeApiKey.isBlank() || cozeBotId.isBlank()) {
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", Map.of(
                            "conversationId", "",
                            "reply", "AI助手尚未配置，请先在 application.yml 中配置 coze.api-key 和 coze.bot-id"
                    )
            ));
        }


        try {
            //构建Coze API请求体（JSON格式）
            ObjectNode chatBody = objectMapper.createObjectNode(); //创建JSON对象
            chatBody.put("bot_id", cozeBotId);
            chatBody.put("user_id", userId);
            chatBody.put("stream", true);          // 流式模式
            chatBody.put("auto_save_history", true);

            //如果有会话ID，继续之前的对话（保持上下文）
            if (conversationId != null && !conversationId.isBlank()) {
                chatBody.put("conversation_id", conversationId);
                log.info("继续会话: conversationId={}", conversationId);
            }

            //添加用户消息到消息数组
            ArrayNode messages = objectMapper.createArrayNode();
            ObjectNode userMsg = objectMapper.createObjectNode();
            userMsg.put("role", "user");
            userMsg.put("content", message);
            userMsg.put("content_type", "text");
            messages.add(userMsg);
            chatBody.set("additional_messages", messages);

            //设置HTTP请求头
            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(chatBody), headers);

            log.info("发起Coze流式对话: message={}, userId={}", message, userId);

            // 发起流式请求到Coze APi，读取完整响应
            ResponseEntity<byte[]> response = externalRestTemplate.exchange(
                    cozeBaseUrl + "/v3/chat",
                    HttpMethod.POST,
                    entity,
                    byte[].class // 指定返回字节数组
            );

            //检查响应是否为空
            byte[] bodyBytes = response.getBody();
            if (bodyBytes == null || bodyBytes.length == 0) {
                return ResponseEntity.ok(Map.of(
                        "code", 500, "data", Map.of("conversationId", "", "reply", "AI无响应")
                ));
            }

            // 解析流式响应（NDJSON格式：每行一个JSON对象）
            String rawResponse = new String(bodyBytes, StandardCharsets.UTF_8);
            log.info("Coze原始响应(前500字符): {}", rawResponse.substring(0, Math.min(rawResponse.length(), 500)));
            log.info("Coze响应总长度: {}", rawResponse.length());

            StreamResult result = parseStreamResponse(rawResponse);
            log.info("解析结果: conversationId={}, reply长度={}", result.conversationId, result.reply.length());

            //保存会话ID（用于下次对话保持上下文）
            if (!result.conversationId.isEmpty()) {
                conversationMap.put(userId, result.conversationId);
                log.info("流式对话完成: conversationId={}", result.conversationId);
            }

            //返回结果给前端
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", Map.of(
                            "conversationId",
                            result.conversationId.isEmpty() ? (conversationId != null ? conversationId : "") : result.conversationId,
                            "reply", result.reply.isEmpty() ? "AI暂时无法回复" : result.reply
                    )
            ));

        } catch (Exception e) {
            log.error("AI对话异常", e);
            return ResponseEntity.ok(Map.of(
                    "code", 500,
                    "data", Map.of("conversationId", "", "reply", "AI服务异常: " + e.getMessage())
            ));
        }
    }

    @GetMapping("/recommend")
    public ResponseEntity<?> recommend(@RequestParam(required = false) String userId) {
        String prompt = "请向用户推荐当前正在热映的电影，列出3-5部，每部附带简短推荐理由。请以友好的语气回复。";
        Map<String, String> req = new java.util.HashMap<>();
        req.put("message", prompt);
        req.put("userId", userId != null ? userId : "anonymous");
        return chat(req);
    }


    /**
     * 清除用户会话
     * Java 泛型通配符，读作"未知类型"。
     */
    @DeleteMapping("/session/{userId}")
    public ResponseEntity<?> clearSession(@PathVariable String userId) {
        conversationMap.remove(userId); //从映射表中删除该用户的会话ID
        return ResponseEntity.ok(Map.of("code", 200, "message", "会话已清除"));
    }

    /**
     * 解析扣子流式响应（SSE格式）
     * 格式为两行一对：
     *   event:事件类型
     *   data:JSON数据
     * 最后以 event:message.completed + data:{...} 结束
     */
    private StreamResult parseStreamResponse(String rawResponse) {  // 私有方法：解析SSE响应
        StreamResult result = new StreamResult();  //创建结果对象
        String currentEvent = "";  //当前事件类型（如"conversation.chat.created"）
        java.util.Set<String> eventsSeen = new java.util.HashSet<>();  //记录出现过的事件类型（用于调试）
        int pluginCallCount = 0;  //插件调用次数统计

        // ↓↓↓ 逐行解析SSE响应
        for (String line : rawResponse.split("\n")) {  //按换行符分割
            line = line.trim();  // 去除首尾空格
            if (line.isEmpty()) continue;  // 跳过空行

            //识别事件类型行（以"event:"开头）
            if (line.startsWith("event:")) {
                currentEvent = line.substring(6).trim();  // 提取事件类型（去掉"event:"前缀）

                // ↓↓↓ 识别数据行（以"data:"开头）
            } else if (line.startsWith("data:")) {
                String jsonStr = line.substring(5).trim();  // 提取JSON字符串（去掉"data:"前缀）

                if ("[DONE]".equals(jsonStr)) {  //SSE结束标记
                    currentEvent = "";
                    continue;
                }

                try {
                    // 解析JSON数据
                    JsonNode payload = objectMapper.readTree(jsonStr);  //JSON字符串转JsonNode对象

                    //根据事件类型处理数据
                    switch (currentEvent) {
                        case "conversation.chat.created":  // 会话创建事件
                            result.conversationId = payload.path("conversation_id").asText("");  //提取会话ID
                            eventsSeen.add("chat.created");  // 记录事件
                            break;

                        case "message.stream": {  // 流式消息事件（逐字返回）
                            String role = payload.path("role").asText("");  // 角色：user/assistant/plugin
                            String contentType = payload.path("type").asText("");  // 内容类型：answer/tool_call等
                            String content = payload.path("content").asText("");  // 实际内容

                            if ("assistant".equals(role)) {  // AI助手的回复
                                if ("answer".equals(contentType) && !content.isEmpty()) {
                                    result.reply += content;  // 逐字拼接回复内容（如："你"+"好"+"！"）
                                    eventsSeen.add("answer_chunk");
                                } else if (!"answer".equals(contentType)) {
                                    // ← 插件调用、工具输出、推理等非回复内容，跳过不显示
                                    eventsSeen.add("msg_stream_" + contentType);
                                }
                            } else if ("plugin".equals(role) || "tool".equals(role)) {
                                // ← 插件/工具调用（如查询天气、搜索等）
                                pluginCallCount++;
                                eventsSeen.add("plugin_call");
                            }
                            break;
                        }

                        case "message.completed":  // ← 消息完成事件
                        case "message.finished": {
                            if (result.reply.isEmpty()) {  // ← 如果之前没收集到回复，尝试从这里获取
                                result.reply = payload.path("content").asText("");
                            }
                            eventsSeen.add("msg_done");
                            break;
                        }

                        case "conversation.message.completed": {  // ← 会话消息完成事件
                            if (result.reply.isEmpty()) {
                                // ← 兜底方案：遍历查找文本内容
                                JsonNode contentNode = payload.path("content");
                                if (contentNode.isTextual() && !contentNode.asText().isEmpty()) {
                                    result.reply = contentNode.asText();  // ← 直接是文本
                                } else if (contentNode.isArray()) {
                                    // ← 内容是数组，需要拼接
                                    StringBuilder sb = new StringBuilder();
                                    for (JsonNode item : contentNode) {
                                        if ("text".equals(item.path("type").asText(""))) {
                                            sb.append(item.path("text").asText(""));
                                        }
                                    }
                                    result.reply = sb.toString();
                                }
                            }
                            eventsSeen.add("conv_msg_completed");
                            break;
                        }

                        case "conversation.message.finished":  // ← 对话结束事件（多种可能）
                        case "conversation.chat.completed":
                        case "conversation.chat.finished":
                            // ← 最终兜底：确保一定能拿到回复
                            if (result.reply.isEmpty()) {
                                JsonNode contentNode = payload.findValue("content");  // ← 递归查找content字段
                                if (contentNode != null && contentNode.isTextual() && !contentNode.asText().isEmpty()) {
                                    result.reply = contentNode.asText();
                                }
                            }
                            eventsSeen.add("conv_" + currentEvent);
                            break;

                        default:  // ← 未识别的事件类型
                            if (!currentEvent.isEmpty()) {
                                eventsSeen.add("?" + currentEvent);  // ← 记录未知事件
                            }
                            break;
                    }
                } catch (Exception e) {
                    // ← JSON解析失败，记录调试日志但不中断流程
                    log.debug("解析SSE失败 [event={}]: {}", currentEvent,
                            jsonStr.substring(0, Math.min(jsonStr.length(), 200)), e);
                }

                currentEvent = "";  // ← 重置事件类型，准备下一轮
            }
        }

        // ← 打印调试信息：出现过哪些事件、插件调用次数、回复长度
        log.info("SSE事件统计: 已见事件={}, 插件调用={}次, 回复长度={}",
                eventsSeen, pluginCallCount, result.reply.length());
        return result;  // ← 返回解析结果
    }

    /** 流式响应解析结果（内部类） */
    static class StreamResult {
        String conversationId = "";  // ← 会话ID（用于下次对话）
        String reply = "";           // ← AI回复内容
    }

    /**
     * 创建HTTP请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);  // ← Content-Type: application/json
        headers.setBearerAuth(cozeApiKey);                   // ← Authorization: Bearer {API_KEY}
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));  // ← Accept: application/json
        return headers;
    }
}