<template>
  <div class="pay-success-page">
    <div class="container">
      <!-- 成功图标和提示 -->
      <div class="success-card fade-in-up">
        <div class="success-icon-wrapper">
          <i class="fas fa-check-circle success-icon"></i>
        </div>
        <h1 class="success-title">支付成功</h1>
        <p class="success-desc">您的电影票购买成功，请凭取票码到影院自助取票机取票观影。</p>

        <!-- 订单信息 -->
        <div class="order-detail" v-if="order">
          <div class="detail-row">
            <span class="detail-label">订单号</span>
            <span class="detail-value">{{ order.orderNumber }}</span>
          </div>
          <div class="detail-row" v-if="order.totalPrice">
            <span class="detail-label">支付金额</span>
            <span class="detail-value price">¥{{ order.totalPrice }}</span>
          </div>
          <div class="detail-row" v-if="paymentTime">
            <span class="detail-label">支付时间</span>
            <span class="detail-value">{{ paymentTime }}</span>
          </div>
          <div class="detail-row pick-code" v-if="pickCode">
            <span class="detail-label">取票码</span>
            <span class="detail-value code">{{ pickCode }}</span>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <button class="btn btn-primary" @click="goToOrders">
            <i class="fas fa-list-alt"></i> 查看我的订单
          </button>
          <button class="btn btn-secondary" @click="goHome">
            <i class="fas fa-home"></i> 返回首页
          </button>
        </div>
      </div>

      <!-- 温馨提示 -->
      <div class="tips fade-in-up-delay-1">
        <h3><i class="fas fa-info-circle"></i> 温馨提示</h3>
        <ul>
          <li>请在电影开场前30分钟到达影院取票，以免排队耽误观影</li>
          <li>如需退票或改签，请在开场前2小时联系客服 1010-5335</li>
          <li>请妥善保管您的取票码，不要泄露给他人</li>
          <li>儿童全票入场（含婴幼儿），请提前购票</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { payApi, orderApi } from '@/api'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const order = ref(null)
const paymentTime = ref('')
// 简单生成6位取票码
const pickCode = ref('')

const generatePickCode = () => {
  const chars = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ'
  let code = ''
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return code
}

const loadOrderData = async () => {
  try {
    const orderNumber = route.query.orderNumber
    if (orderNumber) {
      // 先尝试从支付成功接口获取
      try {
        const res = await payApi.getPaySuccess(orderNumber)
        if (res.data && res.data.order) {
          order.value = res.data.order
          if (res.data.order.paymentTime) {
            paymentTime.value = dayjs(res.data.order.paymentTime).format('YYYY-MM-DD HH:mm:ss')
          }
        }
      } catch {
        // 如果支付成功接口失败，尝试从订单详情接口获取
        const res = await orderApi.getOrderDetail(orderNumber)
        if (res.data) {
          order.value = res.data
          if (res.data.paymentTime) {
            paymentTime.value = dayjs(res.data.paymentTime).format('YYYY-MM-DD HH:mm:ss')
          }
        }
      }

      // 生成取票码
      pickCode.value = generatePickCode()

      // 如果没有支付时间，使用当前时间
      if (!paymentTime.value) {
        paymentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
      }
    }
  } catch (error) {
    console.error('加载订单数据失败:', error)
  }
}

const goToOrders = () => {
  router.push('/order/my')
}

const goHome = () => {
  router.push('/')
}

onMounted(() => {
  document.body.style.opacity = '0'
  document.body.style.transition = 'opacity 0.5s ease'
  setTimeout(() => {
    document.body.style.opacity = '1'
  }, 100)

  loadOrderData()
})
</script>

<style scoped>
.pay-success-page {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 50%, #d1fae5 100%);
  min-height: 100vh;
  padding-bottom: 80px;
  margin: 0;
  padding-top: 0;
}

.container {
  width: 1200px;
  margin: 0 auto;
  padding: 60px 10px;
}

/* ========== 成功卡片 ========== */
.success-card {
  max-width: 700px;
  margin: 0 auto 40px;
  background: white;
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(16, 185, 129, 0.15);
  padding: 60px 50px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.success-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: linear-gradient(90deg, #10b981, #34d399, #10b981);
}

.success-icon-wrapper {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  position: relative;
}

.success-icon-wrapper::before {
  content: '';
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  background: linear-gradient(135deg, #10b981, #34d399);
  opacity: 0.15;
  animation: pulse-ring 2s infinite;
}

@keyframes pulse-ring {
  0% { transform: scale(1); opacity: 0.3; }
  100% { transform: scale(1.4); opacity: 0; }
}

.success-icon {
  font-size: 52px;
  color: #10b981;
  position: relative;
  z-index: 1;
  animation: bounce-in 0.8s cubic-bezier(0.68, -0.55, 0.265, 1.55);
}

@keyframes bounce-in {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

.success-title {
  font-size: 32px;
  font-weight: 700;
  color: #065f46;
  margin-bottom: 12px;
}

.success-desc {
  font-size: 16px;
  color: #6b7280;
  line-height: 1.6;
  max-width: 480px;
  margin: 0 auto 36px;
}

/* ========== 订单信息 ========== */
.order-detail {
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-radius: 16px;
  padding: 24px 32px;
  margin-bottom: 36px;
  text-align: left;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed rgba(0, 0, 0, 0.08);
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  color: #9ca3af;
  font-size: 14px;
  font-weight: 500;
}

.detail-value {
  color: #374151;
  font-size: 15px;
  font-weight: 600;
}

.detail-value.price {
  color: #ef4444;
  font-size: 22px;
  font-weight: 700;
}

.detail-value.code {
  color: #10b981;
  font-size: 26px;
  font-weight: 800;
  letter-spacing: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
}

.pick-code {
  background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
  margin: 12px -32px -24px;
  padding: 20px 32px !important;
  border-bottom-left-radius: 16px;
  border-bottom-right-radius: 16px;
  border-bottom: none !important;
  justify-content: center;
  gap: 20px;
}

.pick-code .detail-label {
  color: #059669;
  font-size: 16px;
  font-weight: 600;
}

/* ========== 按钮 ========== */
.action-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.btn {
  padding: 14px 36px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: none;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

.btn-primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(16, 185, 129, 0.45);
}

.btn-secondary {
  background: white;
  color: #374151;
  border: 2px solid #e5e7eb;
}

.btn-secondary:hover {
  border-color: #10b981;
  color: #10b981;
  transform: translateY(-2px);
}

/* ========== 温馨提示 ========== */
.tips {
  max-width: 700px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.85);
  border-radius: 16px;
  padding: 28px 36px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
}

.tips h3 {
  color: #374151;
  font-size: 17px;
  font-weight: 600;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.tips h3 i {
  color: #10b981;
}

.tips ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tips li {
  color: #6b7280;
  font-size: 14px;
  line-height: 2;
  padding-left: 20px;
  position: relative;
}

.tips li::before {
  content: '•';
  color: #10b981;
  font-weight: bold;
  position: absolute;
  left: 0;
}

/* ========== 动画 ========== */
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.fade-in-up {
  animation: fadeInUp 0.6s ease-out forwards;
}

.fade-in-up-delay-1 {
  animation: fadeInUp 0.6s ease-out 0.2s forwards;
  opacity: 0;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .container {
    padding: 30px 16px;
  }
  .success-card {
    padding: 40px 24px;
    border-radius: 18px;
  }
  .success-icon-wrapper {
    width: 80px;
    height: 80px;
  }
  .success-icon {
    font-size: 42px;
  }
  .success-title {
    font-size: 26px;
  }
  .action-buttons {
    flex-direction: column;
  }
  .btn {
    width: 100%;
    justify-content: center;
  }
  .tips {
    padding: 20px 20px;
  }
}
</style>
