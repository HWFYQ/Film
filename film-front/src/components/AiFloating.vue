<template>
  <!-- 全局AI悬浮助手 -->
  <div class="ai-floating-wrapper">
    <!-- 悬浮按钮 -->
    <transition name="bounce">
      <div v-if="!isOpen" class="ai-float-btn" @click="openPanel" title="AI助手">
        <span class="btn-icon">🤖</span>
      </div>
    </transition>

    <!-- 展开的面板 -->
    <transition name="fade-up">
      <div v-if="isOpen" class="ai-panel">
        <!-- 头部：标题 + 新增对话 + 关闭 -->
        <div class="panel-header">
          <span class="header-title">星映AI助手</span>
          <div class="header-actions">
            <button class="action-btn" @click="newConversation" title="新建对话">
              <i class="fa-regular fa-file-lines"></i>
            </button>
            <button class="action-btn close-btn" @click="closePanel" title="关闭">
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>
        </div>

        <!-- 聊天内容区 -->
        <div class="panel-body" ref="bodyRef">
          <!-- 欢迎界面（无消息时显示） -->
          <div v-if="messages.length === 0" class="welcome-area">
            <div class="welcome-msg-row">
              <div class="welcome-avatar">🎬</div>
              <div class="welcome-name">星映AI助手</div>
            </div>
            <div class="welcome-bubble">
              <p>你好，欢迎来到星映电影 🎬</p>
              <p>如果你有关于<strong>电影推荐、影评分析、购票指南、影院信息</strong>的问题或意见反馈，可以直接发送给我～</p>
            </div>
          </div>

          <!-- 消息列表 -->
          <template v-for="(msg, i) in messages" :key="i">
            <div :class="['msg-row', msg.role]">
              <div v-if="msg.role === 'assistant'" class="msg-avatar bot">🎬</div>
              <div :class="['msg-bubble', msg.role]">
                <div class="msg-text" v-html="renderMsg(msg.content)"></div>
              </div>
              <div v-if="msg.role === 'user'" class="msg-avatar user">{{ userInitial }}</div>
            </div>
          </template>

          <!-- 加载动画 -->
          <div v-if="loading" class="msg-row assistant">
            <div class="msg-avatar bot">🎬</div>
            <div class="msg-bubble assistant">
              <div class="typing-dots"><span></span><span></span><span></span></div>
            </div>
          </div>
        </div>

        <!-- 底部输入区 -->
        <div class="panel-footer">
          <div class="input-row">
            <button class="new-chat-btn" @click="newConversation" title="新建对话">
              <i class="fa-regular fa-pen-to-square"></i>
            </button>
            <textarea
              v-model="inputText"
              placeholder="输入你想问的..."
              @keydown.enter.exact.prevent="sendMessage"
              :disabled="loading"
              rows="1"
              class="ai-input"
            ></textarea>
            <button
              class="send-btn"
              @click="sendMessage"
              :disabled="!inputText.trim() || loading"
            >
              <i class="fa-solid fa-paper-plane"></i>
            </button>
          </div>
          <p class="footer-hint">内容由 AI 生成，无法确保真实准确，仅供参考。</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, computed } from 'vue'
import { aiApi } from '@/api'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const isOpen = ref(false)
const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const bodyRef = ref(null)
const conversationId = ref('')

const userInitial = computed(() => userStore.user?.username?.charAt(0)?.toUpperCase() || '我')

function scrollBottom() {
  nextTick(() => {
    if (bodyRef.value) bodyRef.value.scrollTop = bodyRef.value.scrollHeight
  })
}

function renderMsg(content) {
  if (!content) return ''
  return content
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/## (.+)/g, '<strong>$1</strong>')
    .replace(/^- (.+)/gm, '<li>$1</li>')
    .replace(/\n/g, '<br>')
}

function openPanel() {
  isOpen.value = true
}
function closePanel() {
  isOpen.value = false
}

function newConversation() {
  messages.value = []
  conversationId.value = ''
  inputText.value = ''
}

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text, time: dayjs().format('HH:mm') })
  inputText.value = ''
  loading.value = true
  scrollBottom()

  try {
    const res = await aiApi.chat({
      message: text,
      userId: userStore.user?.id || 'anonymous',
      conversationId: conversationId.value || undefined,
    })

    if (res.code === 200 && res.data) {
      conversationId.value = res.data.conversationId || ''
      messages.value.push({
        role: 'assistant',
        content: res.data.reply || '抱歉，我暂时无法回答这个问题。',
        time: dayjs().format('HH:mm'),
      })
    }
  } catch (e) {
    messages.value.push({
      role: 'assistant',
      content: '网络连接失败，请稍后重试。',
      time: dayjs().format('HH:mm'),
    })
  } finally {
    loading.value = false
    scrollBottom()
  }
}
</script>

<style scoped>
.ai-floating-wrapper {
  position: fixed;
  z-index: 9999;
}

/* ========== 悬浮按钮 ========== */
.ai-float-btn {
  position: fixed;
  right: 24px;
  bottom: 28px;
  width: auto; height: auto;
  background: transparent;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  box-shadow: none;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  border: none;
  user-select: none;
}
.ai-float-btn .btn-icon { font-size: 36px; filter: drop-shadow(0 2px 8px rgba(102,126,234,0.35)); }
.ai-float-btn:hover { transform: scale(1.15); }
.ai-float-btn:active { transform: scale(0.95); }

/* ========== 面板容器 ========== */
.ai-panel {
  position: fixed;
  right: 20px;
  bottom: 24px;
  width: 380px;
  height: 620px;
  max-height: calc(100vh - 60px);
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.12), 0 0 0 1px rgba(0,0,0,0.05);
  display: flex; flex-direction: column;
  overflow: hidden;
}

/* ========== 头部（模仿扣子：简洁白底）========== */
.panel-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px 20px;
  flex-shrink: 0;
  border-bottom: 1px solid #f0f0f0;
}
.header-title {
  font-size: 15.5px;
  font-weight: 600;
  color: #1a1a1a;
}
.header-actions { display: flex; gap: 4px; }
.action-btn {
  background: transparent; border: none; color: #999;
  width: 32px; height: 32px; border-radius: 8px;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
  font-size: 14.5px; transition: all 0.2s;
}
.action-btn:hover { color: #333; background: #f5f5f5; }
.close-btn:hover { color: #333; background: #f5f5f5; }

/* ========== 聊天区域 ========== */
.panel-body {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 20px 18px;
  background: #fff;
  display: flex; flex-direction: column; gap: 12px;
}
.panel-body::-webkit-scrollbar { width: 3px; }
.panel-body::-webkit-scrollbar-thumb { background: #ddd; border-radius: 3px; }

/* 次迎界面（模仿扣子） */
.welcome-area { padding-bottom: 8px; }
.welcome-msg-row {
  display: flex; align-items: center; gap: 10px;
  margin-bottom: 10px;
}
.welcome-avatar {
  width: 36px; height: 36px; border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex; align-items: center; justify-content: center;
  font-size: 19px; flex-shrink: 0;
}
.welcome-name {
  font-size: 14px; color: #666; font-weight: 500;
}
.welcome-bubble {
  background: #f7f7f8;
  border-radius: 12px;
  padding: 14px 16px;
  margin-left: 46px;
}
.welcome-bubble p {
  margin: 0 0 6px;
  font-size: 13.5px;
  line-height: 1.65;
  color: #333;
}
.welcome-bubble p:last-child { margin-bottom: 0; }
.welcome-bubble strong { font-weight: 600; color: #1a1a1a; }

/* 消息行 */
.msg-row { display: flex; gap: 8px; align-items: flex-start; max-width: 88%; }
.msg-row.user { flex-direction: row-reverse; align-self: flex-end; }
.msg-row.assistant { align-self: flex-start; }

.msg-avatar {
  width: 30px; height: 30px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; font-size: 14px; font-weight: 700;
}
.msg-avatar.bot {
  background: linear-gradient(135deg, #667eea, #764ba2); font-size: 16px;
}
.msg-avatar.user { background: #e8eaf0; color: #555; font-size: 12px; }

.msg-bubble {
  background: #f7f7f8; border-radius: 12px; padding: 11px 14px;
  max-width: 100%;
}
.msg-bubble.user {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}
.msg-bubble.user code { background: rgba(255,255,255,0.22); padding: 1px 5px; border-radius: 3px; font-size: 12px; }

.msg-text { font-size: 13.5px; line-height: 1.68; word-break: break-word; }
.msg-text strong { font-weight: 600; }
.msg-text code { background: #eee; padding: 1px 5px; border-radius: 3px; font-size: 12px; color: #e83e8c; }

/* 加载动画 */
.typing-dots { display: flex; gap: 4px; padding: 6px 2px; }
.typing-dots span {
  width: 6px; height: 6px; background: #bbb; border-radius: 50%;
  animation: dotBounce 1.4s infinite ease-in-out both;
}
.typing-dots span:nth-child(2) { animation-delay: 0.2s; }
.typing-dots span:nth-child(3) { animation-delay: 0.4s; }
@keyframes dotBounce { 0%,80%,100%{transform:scale(0.6);opacity:.4} 40%{transform:scale(1);opacity:1} }

/* ========== 底部输入（模仿扣子）========== */
.panel-footer {
  flex-shrink: 0;
  padding: 12px 16px 16px;
  background: #fff;
}
.input-row {
  display: flex; gap: 6px; align-items: flex-end;
  background: #fff;
  border: 1.5px solid #e0e0e0;
  border-radius: 22px;
  padding: 6px 10px;
  transition: border-color 0.2s;
}
.input-row:focus-within { border-color: #667eea; }

.new-chat-btn {
  background: transparent; border: none; color: #999;
  width: 30px; height: 30px; border-radius: 50%; flex-shrink: 0;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
  font-size: 14px; transition: color 0.2s; padding: 0;
}
.new-chat-btn:hover { color: #555; }

.input-row .ai-input {
  border: none !important; box-shadow: none !important;
  background: transparent; padding: 4px 0; font-size: 13.5px;
  resize: none; min-height: auto !important;
  flex: 1; outline: none; font-family: inherit;
  line-height: 1.5; color: #333; max-height: 80px;
}
.input-row .ai-input::placeholder { color: #bbb; }
.input-row .ai-input:disabled { opacity: 0.5; cursor: not-allowed; }

.send-btn {
  width: 30px; height: 30px; border-radius: 50%; border: none;
  background: transparent; color: #999;
  cursor: pointer; display: flex; align-items: center;
  justify-content: center; flex-shrink: 0; font-size: 13px;
  transition: all 0.2s; padding: 0;
}
.send-btn:hover:not(:disabled) { color: #667eea; }
.send-btn:disabled { opacity: 0.35; cursor: not-allowed; }

.footer-hint {
  text-align: center; color: #ccc; font-size: 11px; margin-top: 8px;
}

/* ========== 动画 ========== */
.bounce-enter-active { animation: bounceIn 0.45s cubic-bezier(0.175, 0.885, 0.32, 1.275); }
.bounce-leave-active { animation: bounceOut 0.25s ease-in; }
@keyframes bounceIn { from { opacity:0; transform:scale(0.3); } to { opacity:1; transform:scale(1); } }
@keyframes bounceOut { from { opacity:1; transform:scale(1); } to { opacity:0; transform:scale(0.3); } }

.fade-up-enter-active { animation: fadeUpIn 0.28s ease-out; }
.fade-up-leave-active { animation: fadeUpOut 0.2s ease-in; }
@keyframes fadeUpIn { from { opacity:0; transform:translateY(20px) scale(0.96); } to { opacity:1; transform:translateY(0) scale(1); } }
@keyframes fadeUpOut { from { opacity:1; transform:translateY(0) scale(1); } to { opacity:0; transform:translateY(15px) scale(0.97); } }
</style>
