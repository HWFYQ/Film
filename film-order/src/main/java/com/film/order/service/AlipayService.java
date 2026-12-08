package com.film.order.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.film.order.config.AlipayConfig;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝沙箱支付服务
 * 把 Java 类标记为 Spring Bean，让 Spring 容器自动管理这个类的实例。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayService {

    private final AlipayConfig alipayConfig;

    /**
     * 获取支付宝客户端实例
     */
    public AlipayClient getAlipayClient() {
        return new DefaultAlipayClient(
                "https://openapi-sandbox.dl.alipaydev.com/gateway.do",
                alipayConfig.getAppId(),
                alipayConfig.getAppPrivateKey(),
                "json",
                "UTF-8",
                alipayConfig.getAlipayPublicKey(),
                "RSA2"
        );
    }

    /**
     * 创建PC网页支付（页面跳转）
     * 返回支付宝生成的HTML表单，前端直接输出即可跳转到支付宝收银台
     *
     * @param orderNumber 订单号
     * @param amount      金额（元）
     * @param subject     商品名称
     * @return 支付宝返回的HTML表单字符串
     */
    public String createPagePay(String orderNumber, BigDecimal amount, String subject) {
        try {
            AlipayClient alipayClient = getAlipayClient();

            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            // 设置同步回调地址（用户支付完成后浏览器跳转）
            request.setReturnUrl(alipayConfig.getReturnUrl());
            // 设置异步通知地址（支付宝服务器回调）
            request.setNotifyUrl(alipayConfig.getNotifyUrl());

            // 构建订单参数
            AlipayTradePagePayModel model = new AlipayTradePagePayModel();
            model.setOutTradeNo(orderNumber);
            model.setTotalAmount(amount.toString());
            model.setSubject(subject);
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            model.setTimeoutExpress("15m"); // 15分钟超时
            request.setBizModel(model);

            // 调用API生成支付表单
            String form = alipayClient.pageExecute(request).getBody();
            log.info("支付宝下单成功, orderNumber={}", orderNumber);
            return form;

        } catch (AlipayApiException e) {
            log.error("支付宝下单失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建支付宝支付失败: " + e.getMessage());
        }
    }

    /**
     * 处理支付宝异步通知（服务器回调）
     * 验证签名并返回订单号和交易状态
     *
     * @param request HTTP请求
     * @return 包含订单号、交易号的Map
     */
    public Map<String, String> handleNotify(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();

        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            StringBuilder valueStr = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                valueStr.append((i == values.length - 1) ? values[i] : values[i] + ",");
            }
            params.put(name, valueStr.toString());
        }

        try {
            // 验证支付宝签名
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAlipayPublicKey(),
                    "UTF-8",
                    "RSA2"
            );

            if (signVerified) {
                String tradeStatus = params.get("trade_status");
                // TRADE_SUCCESS - 交易成功（付款完成后触发一次）
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    Map<String, String> result = new HashMap<>();
                    result.put("orderNumber", params.get("out_trade_no"));
                    result.put("transactionId", params.get("trade_no"));
                    result.put("status", "success");
                    log.info("支付宝异步通知验证成功, orderNumber={}, tradeNo={}",
                            params.get("out_trade_no"), params.get("trade_no"));
                    return result;
                }
            } else {
                log.warn("支付宝签名验证失败");
            }
        } catch (AlipayApiException e) {
            log.error("处理支付宝通知异常: {}", e.getMessage(), e);
        }

        Map<String, String> errorResult = new HashMap<>();
        errorResult.put("status", "error");
        return errorResult;
    }

    /**
     * 查询交易状态
     *
     * @param orderNumber 商户订单号
     * @return 是否已支付
     */
    public boolean queryPayStatus(String orderNumber) {
        try {
            AlipayClient alipayClient = getAlipayClient();
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();

            // 使用正确的JSON格式
            String bizContent = String.format("{\"out_trade_no\":\"%s\"}", orderNumber);
            request.setBizContent(bizContent);

            AlipayTradeQueryResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                String tradeStatus = response.getTradeStatus();
                log.info("查询支付宝交易状态, orderNumber={}, status={}", orderNumber, tradeStatus);
                return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
            } else {
                log.warn("查询支付宝交易状态失败, orderNumber={}, code={}, msg={}", orderNumber, response.getCode(), response.getMsg());
            }
        } catch (AlipayApiException e) {
            log.error("查询支付宝交易失败: {}", e.getMessage(), e);
        }
        return false;
    }
}
