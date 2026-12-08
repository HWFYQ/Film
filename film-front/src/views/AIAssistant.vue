<template>
  <div class="ai-assistant-page">
    <!-- 顶部标题栏 -->
    <div class="ai-header">
      <div class="ai-header-left">
        <span class="ai-icon">🤖</span>
        <h2>星映AI助手</h2>
        <span class="ai-badge">Beta</span>
      </div>
      <div class="ai-header-right">
        <el-button text @click="clearChat" :disabled="messages.length === 0">
          <i class="fa-solid fa-broom"></i> 清空对话
        </el-button>
      </div>
    </div>

    <!-- 聊天区域 -->
    <div class="chat-container" ref="chatContainer">
      <!-- 欢迎界面 -->
      <div v-if="messages.length === 0" class="welcome-area">
        <div class="welcome-icon">🎬</div>
        <h3>你好，我是星映AI助手</h3>
        <p>我可以帮你推荐电影、解答观影疑问、查询订单等</p>
        <div class="feature-cards">
          <div class="feature-card" v-for="card in featureCards" :key="card.title"
               @click="sendQuick(card.question)">
            <span class="card-icon">{{ card.icon }}</span>
            <span class="card-title">{{ card.title }}</span>
            <span class="card-desc">{{ card.desc }}</span>
          </div>
        </div>
        <div class="quick-questions">
          <span>试试问我：</span>
          <el-tag v-for="q in quickQuestions" :key="q"
                  class="quick-tag" @click="sendQuick(q)" type="info">
            {{ q }}
          </el-tag>
        </div>
      </div>

      <!-- 消息列表 -->
      <div v-for="(msg, index) in messages" :key="index" :class="['message-row', msg.role]">
        <div class="message-avatar">
          <span v-if="msg.role === 'user'">{{ userAvatar }}</span>
          <span v-else>🤖</span>
        </div>
        <div class="message-bubble">
          <div class="message-content" v-html="renderContent(msg.content)"></div>
          <div class="message-time">{{ msg.time }}</div>
        </div>
      </div>

      <!-- 加载动画 -->
      <div v-if="loading" class="message-row assistant">
        <div class="message-avatar">🤖</div>
        <div class="message-bubble">
          <div class="typing-indicator">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部输入区 -->
    <div class="input-area">
      <div class="input-wrapper">
        <el-input
          v-model="inputText"
          placeholder="输入你想问的，比如「推荐一部好看的科幻片」..."
          @keydown.enter.exact="sendMessage"
          :disabled="loading"
          size="large"
          clearable
        >
          <template #suffix>
            <el-button
              type="primary"
              circle
              @click="sendMessage"
              :disabled="!inputText.trim() || loading"
              class="send-btn"
            >
              <i class="fa-solid fa-paper-plane"></i>
            </el-button>
          </template>
        </el-input>
      </div>
      <p class="input-hint">按 Enter 发送 · AI助手由扣子(Coze)智能体驱动</p>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { aiApi } from '@/api'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const userStore = useUserStore()

const chatContainer = ref(null)
const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const conversationId = ref('')

const userAvatar = computed(() => {
  return userStore.user?.username?.charAt(0)?.toUpperCase() || '我'
})

const featureCards = [
  { icon: '🎯', title: '推荐电影', desc: '根据喜好找好片', question: '推荐一部好看的悬疑片' },
  { icon: '🔍', title: '智能搜索', desc: '说你想看什么', question: '有没有像《流浪地球》一样的科幻片？' },
  { icon: '🎫', title: '购票帮助', desc: '下单相关问题', question: '买电影票的流程是怎样的？怎么选座？' },
  { icon: '📋', title: '订单查询', desc: '查看订单状态', question: '我想查我的订单，怎么申请退款？' },
]

const quickQuestions = [
  '最近有什么好看的电影？',
  '推荐一部评分高的喜剧片',
  '有没有适合带孩子看的动画片？',
  '怎么退票？',
  'IMAX厅和普通厅有什么区别？',
]

function scrollToBottom() {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

function addMessage(role, content) {
  messages.value.push({ role, content, time: dayjs().format('HH:mm') })
  scrollToBottom()
}

function renderContent(content) {
  if (!content) return ''
  return content
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/## (.+)/g, '<h4>$1</h4>')
    .replace(/### (.+)/g, '<h5>$1</h5>')
    .replace(/^- (.+)/gm, '<li>$1</li>')
    .replace(/\n/g, '<br>')
}

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  addMessage('user', text)
  inputText.value = ''
  loading.value = true

  try {
    const res = await aiApi.chat({
      message: text,
      userId: userStore.user?.id || 'anonymous',
      conversationId: conversationId.value || undefined,
    })

    if (res.code === 200 && res.data) {
      if (res.data.conversationId) {
        conversationId.value = res.data.conversationId
      }
      addMessage('assistant', res.data.reply || 'AI没有返回内容')
    } else {
      addMessage('assistant', '抱歉，AI服务暂时不可用：' + (res.message || '未知错误'))
    }
  } catch (error) {
    addMessage('assistant', '网络连接失败，请检查后台服务是否启动。')
  } finally {
    loading.value = false
  }
}

function sendQuick(question) {
  inputText.value = question
  sendMessage()
}

function clearChat() {
  messages.value = []
  conversationId.value = ''
  // 通知后端清除会话
  const uid = userStore.user?.id || 'anonymous'
  aiApi.clearSession(uid).catch(() => {})
}
</script>

<style scoped>
.ai-assistant-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  max-width: 900px;
  margin: 0 auto;
  background: #f8f9fa;
}

/* 顶部 */
.ai-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #eee;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
  position: sticky;
  top: 0;
  z-index: 10;
}
.ai-header-left { display: flex; align-items: center; gap: 10px; }
.ai-header-left h2 { margin: 0; font-size: 20px; font-weight: 700; color: #1a1a1a; }
.ai-icon { font-size: 28px; }
.ai-badge {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
}

/* 聊天区域 */
.chat-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 欢迎区域 */
.welcome-area {
  text-align: center;
  padding: 40px 20px;
}
.welcome-icon { font-size: 56px; margin-bottom: 10px; }
.welcome-area h3 { font-size: 22px; color: #333; margin: 0 0 6px; }
.welcome-area > p { color: #999; font-size: 14px; margin-bottom: 20px; }

.feature-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  max-width: 500px;
  margin: 0 auto 24px;
}
.feature-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 14px;
  cursor: pointer;
  transition: all 0.2s;
  text-align: left;
}
.feature-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 16px rgba(102,126,234,0.15);
  transform: translateY(-2px);
}
.card-icon { font-size: 22px; display: block; margin-bottom: 4px; }
.card-title { font-weight: 600; color: #333; font-size: 14px; }
.card-desc { display: block; color: #999; font-size: 12px; margin-top: 2px; }

.quick-questions { margin-top: 10px; }
.quick-questions span { color: #999; font-size: 13px; margin-right: 8px; }
.quick-tag { cursor: pointer; margin: 4px; }
.quick-tag:hover { opacity: 0.8; }

/* 消息行 */
.message-row { display: flex; gap: 10px; max-width: 80%; }
.message-row.user { align-self: flex-end; flex-direction: row-reverse; }
.message-row.assistant { align-self: flex-start; }

.message-avatar {
  width: 36px; height: 36px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; font-weight: 700;
  flex-shrink: 0;
}
.message-row.user .message-avatar {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}
.message-row.assistant .message-avatar {
  background: #e8f4fd;
  font-size: 18px;
}

.message-bubble {
  background: #fff;
  border-radius: 14px;
  padding: 12px 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
.message-row.user .message-bubble {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}
.message-row.user .message-bubble :deep(code) {
  background: rgba(255,255,255,0.2);
}

.message-content {
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
}
.message-content :deep(h4) { margin: 6px 0 4px; font-size: 15px; }
.message-content :deep(h5) { margin: 4px 0; font-size: 14px; }
.message-content :deep(strong) { font-weight: 700; }
.message-content :deep(code) {
  background: #f0f0f0; padding: 1px 6px;
  border-radius: 4px; font-size: 13px;
}
.message-content :deep(li) { margin-left: 16px; }

.message-time {
  font-size: 11px; color: #bbb;
  text-align: right; margin-top: 4px;
}
.message-row.user .message-time { color: rgba(255,255,255,0.6); }

/* 加载动画 */
.typing-indicator {
  display: flex; gap: 4px; padding: 4px 0;
}
.typing-indicator span {
  width: 7px; height: 7px;
  background: #bbb; border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}
.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }
@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.4; }
  30% { transform: translateY(-6px); opacity: 1; }
}

/* 输入区 */
.input-area {
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #eee;
}
.input-wrapper { max-width: 700px; margin: 0 auto; }
.send-btn { margin-right: -6px; }
.input-hint { text-align: center; color: #ccc; font-size: 12px; margin: 8px 0 0; }
</style>
