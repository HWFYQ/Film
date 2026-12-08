<template>
  <div class="pay-page">
    <div class="container">
      <!-- 步骤指示器 -->
      <div class="step-indicator fade-in-up">
        <div class="step-item">
          <div class="step-circle active">1</div>
          <div class="step-text active">选择影片场次</div>
        </div>
        <div class="step-line active"></div>
        <div class="step-item">
          <div class="step-circle active">2</div>
          <div class="step-text active">选择座位</div>
        </div>
        <div class="step-line active"></div>
        <div class="step-item">
          <div class="step-circle active">3</div>
          <div class="step-text active">14分钟内付款</div>
        </div>
        <div class="step-line"></div>
        <div class="step-item">
          <div class="step-circle">4</div>
          <div class="step-text">影院取票观影</div>
        </div>
      </div>

      <!-- 倒计时区域 -->
      <div class="pay-tips">
        <div class="tip-urgent" v-if="!isExpired">
          请在
          <span id="countdown" class="countdown">
            <div class="countdown-box">
              <span class="countdown-digit">{{ minutes }}</span>
            </div>
            <span class="countdown-separator">:</span>
            <div class="countdown-box">
              <span class="countdown-digit">{{ seconds }}</span>
            </div>
          </span>
          内完成支付，超时订单会自动取消。
          如遇支付问题，请致电猫眼客服: <span class="service-phone">1010-5335</span>
        </div>
        <div class="tip-urgent" v-else>
          <div class="expired-content">
            <i class="fas fa-exclamation-triangle expired-icon"></i>
            <h3 class="expired-title">订单已超时</h3>
            <p class="expired-desc">很遗憾，您的订单因超时已自动取消</p>
            <button class="expired-btn" @click="goHome">
              返回首页重新选座
            </button>
          </div>
        </div>
        <div class="tip-normal">
          请仔细核对场次信息，出票后将无法退票和改签
        </div>
      </div>

      <!-- 订单信息 -->
      <div class="order-info fade-in-up-delay-2" v-if="order">
        <ul class="info-list">
          <li class="info-item">
            <span class="info-label">
              <span class="info-icon"><i class="fas fa-film"></i></span>
              影片：
            </span>
            <span class="info-content">
              {{ order.movieTitle }}
              <span class="highlight">🎬 热映中</span>
            </span>
          </li>
          <li class="info-item">
            <span class="info-label">
              <span class="info-icon"><i class="far fa-clock"></i></span>
              时间：
            </span>
            <span class="info-content">
              <i class="far fa-calendar-alt calendar-icon"></i>
              {{ formatDateTime(order.startTime) }}
              <span class="time-end">({{ formatTime(order.endTime) }} 结束)</span>
            </span>
          </li>
          <li class="info-item">
            <span class="info-label">
              <span class="info-icon"><i class="fas fa-video"></i></span>
              影院：
            </span>
            <span class="info-content">
              <i class="fas fa-map-marker-alt map-icon"></i>
              {{ order.cinemaName }}
              <span class="cinema-address">{{ order.cinemaAddress }}</span>
            </span>
          </li>
          <li class="info-item">
            <span class="info-label">
              <span class="info-icon"><i class="fas fa-chair"></i></span>
              座位：
            </span>
            <span class="info-content">
              <i class="fas fa-door-closed door-icon"></i>
              {{ order.hallName }}
              <span class="highlight">{{ order.seats }}</span>
              <span class="child-tip">（儿童需购票）</span>
            </span>
          </li>
        </ul>
      </div>

      <!-- 支付区域 -->
      <div class="pay-footer" v-if="order && !isExpired">
        <div class="total-price">
          实际支付金额：
          <span class="price-value">{{ order.totalPrice }}</span>
        </div>
        <button class="pay-btn" :disabled="isLoading" @click="handlePay">
  <i v-if="!isLoading" class="fas fa-lock" style="margin-right: 10px;"></i>
  <i v-else class="fas fa-spinner fa-spin" style="margin-right: 10px;"></i>
  {{ isLoading ? '支付处理中...' : '确认支付' }}
</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi, payApi } from '@/api'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const order = ref(null)
const isExpired = ref(false)
const isLoading = ref(false)
const minutes = ref(14)
const seconds = ref(0)
let countdownInterval = null
let expireTime = null
let pollInterval = null

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  return dayjs(dateStr).format('YYYY年MM月DD日 HH:mm')
}

const formatTime = (dateStr) => {
  if (!dateStr) return ''
  return dayjs(dateStr).format('HH:mm')
}

const updateCountdown = (remainingSeconds) => {
  minutes.value = Math.floor(remainingSeconds / 60)
  seconds.value = remainingSeconds % 60
}

const handleExpire = () => {
  clearInterval(countdownInterval)
  isExpired.value = true
  minutes.value = 0
  seconds.value = 0
  cancelExpiredOrder()
}

const cancelExpiredOrder = async () => {
  try {
    await orderApi.cancelOrder(order.value.orderNumber)
  } catch (error) {
    console.error("取消订单失败：", error)
  }
}

const handlePay = async () => {
  if (!userStore.isLoggedIn) {
    alert('请先登录')
    router.push('/login')
    return
  }
  isLoading.value = true
  try {
    // 调用后端接口获取支付宝支付表单
    const res = await payApi.submitPayment({
      orderNumber: route.params.orderNumber,
      paymentMethod: 'ALIPAY'
    })
    
    if (res.code === 200 && res.data.payForm) {
      // 在新窗口中打开支付宝支付页面，避免跨域问题
      const payWindow = window.open('about:blank', '_blank')
      if (payWindow) {
        payWindow.document.write(res.data.payForm)
        payWindow.document.close()
        // 启动轮询，检测支付状态
        startPayPolling(payWindow)
      } else {
        alert('请允许弹出窗口以完成支付')
        isLoading.value = false
      }
    } else {
      alert('创建支付失败：' + (res.message || '未知错误'))
      isLoading.value = false
    }
  } catch (error) {
    console.error('发起支付失败:', error)
    alert('发起支付失败，请稍后重试')
    isLoading.value = false
  }
}

const startPayPolling = (payWindow) => {
  const orderNumber = route.params.orderNumber
  let pollCount = 0
  const maxPollCount = 60

  pollInterval = setInterval(async () => {
    pollCount++
    if (pollCount > maxPollCount) {
      clearInterval(pollInterval)
      isLoading.value = false
      return
    }
    try {
      const res = await payApi.getPayStatus(orderNumber)
      if (res.code === 200 && res.data.paid) {
        clearInterval(pollInterval)
        isLoading.value = false
        // 延迟10秒，让支付宝页面有时间自己跳转（显示"您已成功付款"->"交易付款成功"）
        setTimeout(() => {
          if (payWindow && !payWindow.closed) {
            try {
              payWindow.close()
            } catch (e) {
            }
          }
          router.push(`/order/pay/success?orderNumber=${orderNumber}`)
        }, 10000)
      }
    } catch (error) {
      console.error('轮询支付状态失败:', error)
    }
  }, 5000) // 每5秒查询一次
}

const goHome = () => {
  router.push('/')
}

const loadOrder = async () => {
  try {
    const orderNumber = route.params.orderNumber
    const res = await orderApi.getOrderDetail(orderNumber)
    order.value = res.data
    expireTime = new Date().getTime() + 14 * 60 * 1000
    initCountdown()
    countdownInterval = setInterval(() => {
      const remainingTime = Math.ceil((expireTime - new Date().getTime()) / 1000)
      if (remainingTime > 0) {
        updateCountdown(remainingTime)
      } else {
        handleExpire()
      }
    }, 1000)
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const initCountdown = () => {
  const remainingTime = Math.ceil((expireTime - new Date().getTime()) / 1000)
  if (remainingTime > 0) {
    updateCountdown(remainingTime)
  } else {
    handleExpire()
  }
}

onMounted(() => {
  document.body.style.opacity = '0'
  document.body.style.transition = 'opacity 0.5s ease'
  setTimeout(() => {
    document.body.style.opacity = '1'
  }, 100)
  
  loadOrder()

  nextTick(() => {
    const infoItems = document.querySelectorAll('.info-item')
    infoItems.forEach(item => {
      item.addEventListener('mouseenter', function() {
        this.style.transform = 'translateX(8px)'
      })
      item.addEventListener('mouseleave', function() {
        this.style.transform = 'translateX(0)'
      })
    })
  })
})

onUnmounted(() => {
  if (countdownInterval) {
    clearInterval(countdownInterval)
  }
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})
</script>

<style scoped>
/* ========== 支付页面样式 ========== */
.pay-page {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  min-height: 100vh;
  padding-bottom: 150px;
  margin: 0;
  padding-top: 0;
}

.container {
  width: 1200px;
  margin: 0 auto;
  padding: 30px 10px;
}

/* ========== 步骤指示器 ========== */
.pay-page .step-indicator {
  display: flex;
  align-items: center;
  margin: 60px auto 20px;
  position: relative;
  padding: 0 30px;
  max-width: 900px;
}

.pay-page .step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
  flex: 1;
}

.pay-page .step-line {
  height: 3px;
  flex: 1;
  background: #eee;
  border-radius: 2px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.pay-page .step-line::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 0;
  height: 100%;
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  transition: width 0.6s ease;
}

.pay-page .step-line.active::after {
  width: 100%;
}

.pay-page .step-circle {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #f0f0f0;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
  font-weight: bold;
  font-size: 11px;
  border: 2px solid white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
}

.pay-page .step-circle.active {
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  color: white;
  box-shadow: 0 0 20px rgba(239, 66, 56, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(239, 66, 56, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(239, 66, 56, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(239, 66, 56, 0);
  }
}

.pay-page .step-text {
  color: #999;
  font-size: 14px;
  font-weight: 500;
  text-align: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  padding-top: 5px;
}

.pay-page .step-text.active {
  color: #ef4238;
  font-weight: 600;
  transform: translateY(-2px);
}

.pay-page .step-text::before {
  content: '';
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: #ef4238;
  opacity: 0;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .step-text.active::before {
  opacity: 1;
  top: -5px;
}

/* ========== 支付提示区域美化 ========== */
.pay-page .pay-tips {
  max-width: 1200px;
  margin: 0 auto 30px;
  padding: 0 10px;
}

.pay-page .tip-urgent {
  background: linear-gradient(135deg, #fff5f5 0%, #ffeaea 100%);
  border: none;
  border-radius: 16px;
  padding: 25px 30px;
  color: #333;
  font-size: 16px;
  margin-bottom: 20px;
  line-height: 1.6;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  border-left: 6px solid #ef4238;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .tip-urgent:hover {
  transform: translateY(-3px);
  box-shadow: 0 15px 40px rgba(239, 66, 56, 0.15);
}

.pay-page .tip-urgent::before {
  content: '⏰';
  position: absolute;
  right: 30px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 40px;
  opacity: 0.1;
}

.pay-page .tip-normal {
  color: #666;
  font-size: 14px;
  padding: 20px 30px;
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  gap: 15px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .tip-normal:hover {
  transform: translateY(-2px);
  box-shadow: 0 15px 40px rgba(239, 66, 56, 0.15);
}

.pay-page .tip-normal::before {
  content: '⚠';
  font-size: 24px;
  color: #ff9500;
}

/* ========== 倒计时美化 ========== */
.pay-page .countdown {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #ef4238;
  font-weight: bold;
  font-size: 18px;
  margin: 0 8px;
  vertical-align: middle;
}

.pay-page .countdown-separator {
  font-size: 24px;
  font-weight: bold;
  color: #ef4238;
  margin: 0 4px;
}

.pay-page .countdown-box {
  width: 36px;
  height: 48px;
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 10px rgba(239, 66, 56, 0.2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .countdown-box::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.pay-page .countdown-digit {
  color: white;
  font-family: 'Segoe UI', system-ui, sans-serif;
  font-size: 22px;
  font-weight: bold;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  position: relative;
  z-index: 1;
}

/* ========== 订单信息区域美化 ========== */
.pay-page .order-info {
  max-width: 1200px;
  margin: 40px auto 30px;
  padding: 0 10px;
}

.pay-page .info-list {
  list-style: none;
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .info-list:hover {
  box-shadow: 0 15px 40px rgba(239, 66, 56, 0.15);
  transform: translateY(-5px);
}

.pay-page .info-item {
  display: flex;
  align-items: center;
  padding: 25px 30px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  font-size: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.pay-page .info-item:last-child {
  border-bottom: none;
}

.pay-page .info-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  transform: scaleY(0);
  transition: transform 0.3s ease;
}

.pay-page .info-item:hover {
  background: rgba(239, 66, 56, 0.02);
  padding-left: 40px;
  transform: translateX(5px);
}

.pay-page .info-item:hover::before {
  transform: scaleY(1);
}

.pay-page .info-item:hover .info-icon {
  transform: scale(1.2) rotate(5deg);
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(239, 66, 56, 0.3);
}

.pay-page .info-label {
  width: 100px;
  color: #666;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 12px;
}

.pay-page .info-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: rgba(239, 66, 56, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #ef4238;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .info-content {
  color: #333;
  flex: 1;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 10px;
}

.pay-page .highlight {
  background: linear-gradient(135deg, #4361ee 0%, #7209b7 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 6px;
  font-size: 14px;
  margin-left: 10px;
}

.pay-page .calendar-icon {
  color: #4361ee;
}

.pay-page .time-end {
  color: #666;
  font-size: 14px;
  margin-left: 10px;
}

.pay-page .map-icon {
  color: #ef4238;
}

.pay-page .cinema-address {
  color: #4361ee;
  font-size: 14px;
  margin-left: 10px;
}

.pay-page .door-icon {
  color: #7209b7;
}

.pay-page .child-tip {
  color: #999;
  font-size: 13px;
  margin-left: 10px;
}

.pay-page .service-phone {
  color: #4361ee;
  font-weight: bold;
}

.pay-page .expired-content {
  text-align: center;
  padding: 20px;
}

.pay-page .expired-icon {
  font-size: 48px;
  color: #ff9500;
  margin-bottom: 15px;
}

.pay-page .expired-title {
  color: #333;
  margin-bottom: 10px;
}

.pay-page .expired-desc {
  color: #666;
  margin-bottom: 20px;
}

.pay-page .expired-btn {
  background: linear-gradient(135deg, #4361ee 0%, #7209b7 100%);
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.pay-page .expired-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(67, 97, 238, 0.3);
}

/* ========== 支付底部区域美化 ========== */
.pay-page .pay-footer {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 10px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 15px;
}

.pay-page .total-price {
  font-size: 20px;
  color: #666;
  font-weight: 500;
  padding: 15px 0;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  text-align: right;
  width: 100%;
  border-top: 2px solid rgba(239, 66, 56, 0.1);
  padding-top: 25px;
}

.pay-page .price-value {
  font-size: 36px;
  font-weight: 700;
  margin-left: 8px;
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  text-shadow: 0 2px 10px rgba(239, 66, 56, 0.1);
}

.pay-page .pay-btn {
  width: 200px;
  height: 60px;
  background: linear-gradient(135deg, #ef4238 0%, #ff6b6b 100%);
  color: white;
  border: none;
  border-radius: 16px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  box-shadow: 0 5px 20px rgba(239, 66, 56, 0.3);
  letter-spacing: 1px;
  margin-top: 10px;
}

.pay-page .pay-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.7s ease;
}

.pay-page .pay-btn:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(239, 66, 56, 0.4);
}

.pay-page .pay-btn:hover::before {
  left: 100%;
}

.pay-page .pay-btn:active {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(239, 66, 56, 0.3);
}

.pay-page .pay-btn:disabled {
  background: linear-gradient(135deg, #cccccc 0%, #999999 100%);
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.pay-page .pay-btn:disabled:hover {
  transform: none;
  box-shadow: none;
}

.pay-page .pay-btn:disabled::before {
  display: none;
}

/* 页面加载动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-in-up {
  animation: fadeInUp 0.6s ease-out forwards;
}

.fade-in-up-delay-1 {
  animation: fadeInUp 0.6s ease-out 0.1s forwards;
  opacity: 0;
}

.fade-in-up-delay-2 {
  animation: fadeInUp 0.6s ease-out 0.2s forwards;
  opacity: 0;
}

/* ========== 响应式设计 ========== */
@media (max-width: 1240px) {
  .pay-page .container,
  .pay-page .pay-tips,
  .pay-page .order-info,
  .pay-page .pay-footer {
    width: 95%;
    max-width: none;
  }
}

@media (max-width: 768px) {
  .pay-page .container {
    padding: 20px 15px;
  }

  .pay-page .step-indicator {
    flex-direction: column;
    gap: 20px;
    padding: 0;
  }

  .pay-page .step-line {
    width: 3px;
    height: 40px;
    margin: 5px 0;
  }

  .pay-page .step-line::after {
    width: 100%;
    height: 0;
    top: 0;
    left: 0;
  }

  .pay-page .step-line.active::after {
    height: 100%;
  }

  .pay-page .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 20px;
  }

  .pay-page .info-label {
    width: 100%;
  }

  .pay-page .pay-footer {
    align-items: stretch;
  }

  .pay-page .total-price {
    text-align: center;
    padding: 15px 0;
  }

  .pay-page .pay-btn {
    width: 100%;
    margin-top: 5px;
  }
}

@media (max-width: 480px) {
  .pay-page .tip-urgent,
  .pay-page .tip-normal {
    padding: 20px;
    font-size: 14px;
  }

  .pay-page .countdown {
    flex-wrap: wrap;
    justify-content: center;
    margin: 10px 0;
  }

  .pay-page .total-price {
    font-size: 18px;
    padding: 10px 0;
  }

  .pay-page .price-value {
    font-size: 28px;
  }

  .pay-page .pay-btn {
    height: 50px;
    font-size: 16px;
  }
}
</style>
