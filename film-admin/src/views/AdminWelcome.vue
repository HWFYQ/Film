<template>
  <div class="admin-dashboard">
    <!-- ============ 顶部统计卡片 ============ -->
    <div class="stats-row">
      <!-- 卡片1 - 电影总数 -->
      <div class="stat-card">
        <div class="card-top">
          <span class="card-label">电影总数</span>
        </div>
        <div class="card-body">
          <div class="card-number animate-number" ref="filmCount">0</div>
          <div ref="sparkChart1" class="spark-chart spark-chart-large"></div>
        </div>
        <div class="card-footer">
          <i class="fas fa-arrow-up trend-icon up"></i>
          <span class="trend-percent up">+15%</span>
          <span class="trend-label">比上周</span>
        </div>
      </div>

      <!-- 卡片2 - 总销售额 -->
      <div class="stat-card">
        <div class="card-top">
          <span class="card-label">总销售额</span>
        </div>
        <div class="card-body">
          <div class="card-number animate-number" ref="totalSales">¥0</div>
          <div ref="sparkChart2" class="spark-chart"></div>
        </div>
        <div class="card-footer">
          <i class="fas fa-arrow-up trend-icon up"></i>
          <span class="trend-percent up">+18%</span>
          <span class="trend-label">比昨天</span>
        </div>
      </div>

      <!-- 卡片3 - 订单完成率 -->
      <div class="stat-card">
        <div class="card-top">
          <span class="card-label">订单完成率</span>
        </div>
        <div class="card-body">
          <div class="card-number animate-number" ref="completionRate">0%</div>
          <div ref="sparkChart3" class="spark-chart"></div>
        </div>
        <div class="card-footer">
          <i class="fas fa-arrow-up trend-icon up"></i>
          <span class="trend-percent up">+2.1%</span>
          <span class="trend-label">比上周</span>
        </div>
      </div>

      <!-- 卡片4 - 总用户数 -->
      <div class="stat-card">
        <div class="card-top">
          <span class="card-label">总用户数</span>
        </div>
        <div class="card-body">
          <div class="card-number animate-number" ref="totalUserCount">0</div>
          <div ref="sparkChart4" class="spark-chart spark-chart-donut"></div>
        </div>
        <div class="card-footer">
          <i class="fas fa-arrow-up trend-icon up"></i>
          <span class="trend-percent up">+25%</span>
          <span class="trend-label">比上周</span>
        </div>
      </div>
    </div>

    <!-- ============ 中间区域：热销电影 + 月销售量折线图 ============ -->
    <div class="middle-section">
      <!-- 左侧：热销电影柱状图 -->
      <div class="left-panel">
        <div class="chart-card">
          <div class="chart-card-header">
            <h3>热销电影 Top 10</h3>
            <span class="chart-card-subtitle">按已支付订单数排名</span>
          </div>
          <div ref="barChart" class="bar-chart-container"></div>
        </div>
      </div>

      <!-- 右侧：月销售量折线图 -->
      <div class="right-panel">
        <div class="chart-card line-chart-wrapper">
          <div class="chart-card-header">
            <h3>{{ currentYear }}年月销售额</h3>
            <div class="line-chart-trend">
              <span>总销售额</span>
              <span class="trend-value text-primary">{{ chartTotalSales }}</span>
            </div>
          </div>
          <div ref="lineChart" class="line-chart-container"></div>
        </div>
      </div>
    </div>

    <!-- ============ 底部区域：新用户 + 动态 + 代办事项 ============ -->
    <div class="bottom-section">
      <!-- 新用户列表 -->
      <div class="bottom-card new-users-card">
        <div class="card-header">
          <div>
            <h3>新用户</h3>
            <div class="card-subtitle trend-up">
              <span>这个月增长</span>
              <span class="trend-value">+20%</span>
            </div>
          </div>
          <div class="time-tabs">
            <button class="tab-btn active">本月</button>
            <button class="tab-btn">上月</button>
            <button class="tab-btn">今年</button>
          </div>
        </div>
        
        <div class="user-list">
          <div class="user-list-header">
            <span>头像</span>
            <span>地区</span>
            <span>性别</span>
            <span>进度</span>
          </div>
          <div class="user-list-body">
            <div class="user-item" v-for="(user, index) in newUsers" :key="index">
              <div class="user-avatar-wrapper">
                <img :src="user.avatar" class="user-avatar" />
                <span class="user-name">{{ user.name }}</span>
              </div>
              <span class="user-region">{{ user.region }}</span>
              <span class="user-gender">{{ user.gender }}</span>
              <div class="user-progress">
                <div class="progress-bar-bg">
                  <div class="progress-bar-fill" :style="{ width: user.progress + '%', background: user.progressColor }"></div>
                </div>
                <span class="progress-text">{{ user.progress }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 动态 -->
      <div class="bottom-card activity-card">
        <div class="card-header">
          <div>
            <h3>动态</h3>
            <div class="card-subtitle">
              <span>新增</span>
              <span class="trend-value text-primary">+6</span>
            </div>
          </div>
        </div>
        
        <div class="activity-list">
          <div class="activity-item" v-for="(act, index) in activities" :key="index">
            <div class="activity-avatar">
              <img :src="act.avatar" />
            </div>
            <div class="activity-content">
              <p class="activity-text">
                <span class="activity-user">{{ act.user }}</span>
                <span class="activity-action">{{ act.action }}</span>
                <span class="activity-target" v-if="act.target">{{ act.target }}</span>
              </p>
              <span class="activity-time">{{ act.time }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 代办事项 -->
      <div class="bottom-card todo-card">
        <div class="card-header">
          <div>
            <h3>代办事项</h3>
            <div class="card-subtitle">
              <span>待处理</span>
              <span class="trend-value text-danger">{{ pendingTodos }}</span>
            </div>
          </div>
        </div>
        
        <div class="todo-list">
          <div class="todo-item" v-for="(todo, index) in todos" :key="index">
            <label class="todo-checkbox">
              <input type="checkbox" v-model="todo.completed" @change="updatePendingCount">
              <span class="checkmark"></span>
            </label>
            <div class="todo-content" :class="{ completed: todo.completed }">
              <div class="todo-title">{{ todo.title }}</div>
              <div class="todo-time">{{ todo.time }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ============ 底部新增：最近交易 + 热销产品 ============ -->
    <div class="bottom-new-section">
      <!-- 最近交易 -->
      <div class="bottom-card recent-transactions-card">
        <div class="card-header">
          <div>
            <h3>最近交易</h3>
          </div>
        </div>
        <div class="transactions-list">
          <div class="transaction-item" v-for="(tx, index) in recentTransactions" :key="index">
            <div class="tx-time">{{ tx.time }}</div>
            <div class="tx-dot" :class="'dot-' + tx.type"></div>
            <div class="tx-content">
              <div class="tx-title">{{ tx.title }}</div>
              <div class="tx-subtitle">{{ tx.subtitle }}</div>
            </div>
            <div class="tx-status">
              <span class="status-tag" :class="'tag-' + tx.type">{{ tx.statusLabel }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 热销产品 -->
      <div class="bottom-card hot-products-card">
        <div class="card-header">
          <div>
            <h3>热销产品</h3>
          </div>
        </div>
        <div class="products-table">
          <!-- 表头 -->
          <div class="products-header">
            <span class="col-product">产品</span>
            <span class="col-price">价格</span>
            <span class="col-stock">库存</span>
            <span class="col-sales">销量</span>
            <span class="col-trend">销售趋势</span>
          </div>
          <!-- 数据行 -->
          <div class="product-row" v-for="(prod, index) in hotProducts" :key="index">
            <div class="col-product">
              <div class="product-info">
                <img :src="prod.icon" class="product-icon" />
                <div>
                  <div class="product-name">{{ prod.name }}</div>
                  <div class="product-category">{{ prod.category }}</div>
                </div>
              </div>
            </div>
            <div class="col-price">
              <span class="price-value">{{ prod.price }}</span>
            </div>
            <div class="col-stock">
              <span class="stock-badge" :class="'stock-' + prod.stockStatus">{{ prod.stock }}</span>
            </div>
            <div class="col-sales">
              <span class="sales-value">{{ prod.sales }}</span>
            </div>
            <div class="col-trend">
              <div class="sales-bar">
                <div class="sales-bar-bg">
                  <div class="sales-bar-fill" :style="{ width: prod.trendPercent + '%', background: prod.trendColor }"></div>
                </div>
                <span class="sales-percent">{{ prod.trendPercent }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import adminApi from '../api/index.js'

// ============ 图表实例 ============
const barChart = ref(null)
const lineChart = ref(null)
const sparkChart1 = ref(null)
const sparkChart2 = ref(null)
const sparkChart3 = ref(null)
const sparkChart4 = ref(null)
let chartInstances = []

// ============ 统计数据（从API获取） ============
const filmCount = ref(null)
const totalSales = ref(null)
const completionRate = ref(null)
const totalUserCount = ref(null)

// ============ 统计数值（响应式） ============
const filmCountValue = ref(0)
const totalSalesValue = ref('¥0')
const completionRateValue = ref('0%')
const totalUserCountValue = ref(0)
const chartTotalSales = ref('¥0')
const currentYear = ref(new Date().getFullYear())

// ============ 数字动画函数 ============
const animateNumber = (element, target, duration = 1500, suffix = '', displayFn = null) => {
  if (!element) return
  const start = 0
  const startTime = performance.now()
  
  const update = (currentTime) => {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    
    // easeOutExpo
    const easeProgress = 1 - Math.pow(2, -10 * progress)
    const current = Math.floor(start + (target - start) * easeProgress)
    
    if (displayFn) {
      element.textContent = displayFn(current)
    } else {
      element.textContent = current.toLocaleString() + suffix
    }
    
    if (progress < 1) {
      requestAnimationFrame(update)
    }
  }
  
  requestAnimationFrame(update)
}

// ============ 格式化金额 ============
const formatSales = (amount) => {
  if (amount >= 10000) {
    return '¥' + (amount / 10000).toFixed(1) + '万'
  }
  return '¥' + amount.toFixed(2)
}

// ============ 加载仪表盘数据 ============
const loadDashboardData = async () => {
  try {
    const res = await adminApi.dashboard.getStats()
    // res 格式: { code: 200, message: "操作成功", data: { ... } }
    const data = res.data
    
    filmCountValue.value = data.movieCount || 0
    totalSalesValue.value = formatSales(data.totalSales || 0)
    completionRateValue.value = (data.completionRate || 0) + '%'
    totalUserCountValue.value = data.userCount || 0
    
    // 触发动画（四个卡片统一动画效果）
    nextTick(() => {
      setTimeout(() => {
        // 电影总数 - 直接数字动画
        if (filmCount.value) {
          animateNumber(filmCount.value, data.movieCount || 0)
        }
        // 总销售额 - 带¥前缀和.00后缀的动画
        if (totalSales.value) {
          const salesTarget = Math.round(data.totalSales || 0)
          animateNumber(totalSales.value, salesTarget, 1500, '', (v) => '¥' + v.toLocaleString() + '.00')
        }
        // 订单完成率 - 带小数的百分比动画（放大10倍做动画再除以10）
        if (completionRate.value) {
          const rateTarget = Math.round((data.completionRate || 0) * 10)
          animateNumber(completionRate.value, rateTarget, 1500, '', (v) => (v / 10).toFixed(1) + '%')
        }
        // 总用户数 - 直接数字动画
        if (totalUserCount.value) {
          animateNumber(totalUserCount.value, data.userCount || 0)
        }
      }, 100)
    })
    
    // 加载最近订单
    const orderRes = await adminApi.dashboard.getRecentOrders()
    if (orderRes.data && orderRes.data.length > 0) {
      const orderList = orderRes.data.slice(0, 8)  // 只取最新的8条
      recentTransactions.value = orderList.map(order => {
        const status = order.status || 'unknown'
        let type = 'buy'
        let statusLabel = '未知'
        if (status === 'paid' || status === 'completed' || status === '1') {
          type = 'buy'
          statusLabel = '已支付'
        } else if (status === 'pending') {
          type = 'comment'
          statusLabel = '待支付'
        } else if (status === 'cancelled') {
          type = 'cancel'
          statusLabel = '已取消'
        } else if (status === 'refunded') {
          type = 'refund'
          statusLabel = '已退款'
        } else if (status === 'expired') {
          type = 'cancel'
          statusLabel = '已过期'
        }
        const movieName = order.movieName || '未知电影'
        const userName = order.userName || '未知用户'
        const price = order.total_price ? '¥' + Number(order.total_price).toFixed(2) : '¥0.00'
        const orderNo = order.orderNumber || 'N/A'
        const time = order.create_time ? order.create_time.substring(11, 16) : ''
        
        return {
          time: time,
          type: type,
          title: `用户${userName}购买了《${movieName}》`,
          subtitle: `订单号：${orderNo} · ${price}`,
          statusLabel: statusLabel
        }
      })
    }

    // 加载热销产品
    const productRes = await adminApi.dashboard.getHotProducts()
    if (productRes.data && productRes.data.length > 0) {
      const list = productRes.data
      const maxSales = Math.max(...list.map(p => Number(p.sales) || 0), 1)
      const colors = ['#4285f4', '#34a853', '#9c27b0', '#fbbc04', '#ea4335']
      hotProducts.value = list.map((p, i) => {
        const stock = Number(p.stock) || 0
        const sales = Number(p.sales) || 0
        const price = Number(p.price) || 0
        let stockStatus = 'out'
        let stockLabel = '缺货'
        if (stock > 5) {
          stockStatus = 'sufficient'
          stockLabel = '充足'
        } else if (stock > 0) {
          stockStatus = 'normal'
          stockLabel = '适中'
        }
        return {
          name: p.name || '未知电影',
          category: p.category || '未知类型',
          icon: p.icon || ('https://api.dicebear.com/7.x/icons/svg?seed=movie' + i),
          price: '¥' + price.toFixed(2),
          stock: stockLabel,
          stockStatus: stockStatus,
          sales: sales,
          trendPercent: Math.round(sales * 100 / maxSales),
          trendColor: colors[i % colors.length]
        }
      })
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  }
  
  // 初始化小图表（延迟确保DOM已渲染）
  nextTick(() => {
    setTimeout(() => {
      initSparkCharts()
    }, 300)
  })
}

// ============ 小图表初始化 ============
const initSparkCharts = () => {
  initSparkChart1()
  initSparkChart2()
  initSparkChart3()
  initSparkChart4()
}

// 卡片1 - 蓝色折线图（平滑带起伏）
const initSparkChart1 = () => {
  if (!sparkChart1.value) return
  const chart = echarts.init(sparkChart1.value)
  chart.setOption({
    grid: { top: 4, right: 2, bottom: 4, left: 2 },
    xAxis: { type: 'category', show: false },
    yAxis: { type: 'value', show: false },
    series: [{
      data: [30, 45, 35, 50, 40, 55, 48],
      type: 'line',
      smooth: 0.4,
      symbol: 'none',
      lineStyle: { width: 2.5, color: '#4285f4' }
    }]
  })
  chartInstances.push(chart)
}

// 卡片2 - 蓝色柱状图（不同高度）
const initSparkChart2 = () => {
  if (!sparkChart2.value) return
  const chart = echarts.init(sparkChart2.value)
  chart.setOption({
    grid: { top: 4, right: 2, bottom: 4, left: 2 },
    xAxis: { type: 'category', show: false },
    yAxis: { type: 'value', show: false },
    series: [{
      data: [30, 55, 40, 65, 35, 45, 55],
      type: 'bar',
      barWidth: 5,
      itemStyle: {
        borderRadius: [2, 2, 0, 0],
        color: '#4285f4'
      }
    }]
  })
  chartInstances.push(chart)
}

// 卡片3 - 蓝色折线面积图（渐变填充）
const initSparkChart3 = () => {
  if (!sparkChart3.value) return
  const chart = echarts.init(sparkChart3.value)
  chart.setOption({
    grid: { top: 4, right: 2, bottom: 4, left: 2 },
    xAxis: { type: 'category', show: false },
    yAxis: { type: 'value', show: false },
    series: [{
      data: [35, 40, 38, 45, 42, 50, 48],
      type: 'line',
      smooth: 0.4,
      symbol: 'none',
      lineStyle: { width: 2, color: '#4285f4' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(66,133,244,0.25)' },
          { offset: 1, color: 'rgba(66,133,244,0.02)' }
        ])
      }
    }]
  })
  chartInstances.push(chart)
}

// 卡片4 - 蓝色环形进度图
const initSparkChart4 = () => {
  if (!sparkChart4.value) return
  const chart = echarts.init(sparkChart4.value)
  chart.setOption({
    series: [{
      type: 'pie',
      radius: ['65%', '85%'],
      center: ['50%', '50%'],
      data: [
        { value: 68, itemStyle: { color: '#4285f4' } },
        { value: 32, itemStyle: { color: '#e8eaf6' } }
      ],
      label: { show: false },
      silent: true,
      animationDuration: 800
    }]
  })
  chartInstances.push(chart)
}

// ============ 启动数字动画（页面加载时使用API数据） ============
const startNumberAnimations = () => {
  loadDashboardData()
}

// ============ 新用户数据 ============
const newUsers = ref([
  { name: 'zhangsan', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhangsan', region: '北京', gender: '男', progress: 85, progressColor: '#4285f4' },
  { name: 'lisi', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=lisi', region: '上海', gender: '女', progress: 72, progressColor: '#34a853' },
  { name: 'wangwu', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangwu', region: '广州', gender: '男', progress: 65, progressColor: '#ea4335' },
  { name: 'zhaoliu', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhaoliu', region: '深圳', gender: '女', progress: 90, progressColor: '#fbbc04' },
  { name: 'qianqi', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=qianqi', region: '杭州', gender: '男', progress: 55, progressColor: '#9c27b0' },
  { name: 'hw', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=hw', region: '成都', gender: '女', progress: 78, progressColor: '#00bcd4' },
])

// ============ 动态数据 ============
const activities = ref([
  { user: 'zhangsan', action: '购买了电影票', target: '《流浪地球3》', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhangsan', time: '上午 09:30' },
  { user: 'lisi', action: '发表影评', target: '《热辣滚烫》', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=lisi', time: '上午 10:30' },
  { user: 'wangwu', action: '收藏了电影', target: '《封神第二部》', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangwu', time: '上午 11:00' },
  { user: 'qianqi', action: '购买了电影票', target: '《熊出没·逆转时空》', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=qianqi', time: '下午 02:00' },
  { user: 'hw', action: '评价了电影', target: '《哪吒之魔童闹海》', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=hw', time: '下午 03:30' },
  { user: 'zhaoliu', action: '取消了订单', target: '《长津湖》', avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhaoliu', time: '下午 06:30' },
])

// ============ 代办事项 ============
const pendingTodos = ref(4)
const todos = ref([
  { title: '审核新发布电影《熊出没·逆转时空》', time: '上午 09:30', completed: true },
  { title: '处理 zhangsan 的影评举报', time: '上午 10:30', completed: true },
  { title: '更新《流浪地球3》的排片场次', time: '上午 11:00', completed: false },
  { title: '回复 lisi 的用户反馈', time: '下午 02:00', completed: false },
  { title: '检查《热辣滚烫》票房数据', time: '下午 03:30', completed: false },
  { title: '安排下周新片上映计划', time: '下午 06:30', completed: false },
])

const updatePendingCount = () => {
  pendingTodos.value = todos.value.filter(t => !t.completed).length
}

// ============ 最近交易 ============
const recentTransactions = ref([
  { time: '15:10', type: 'buy', title: '用户张强购买了《流浪地球3》IMAX电影票x2', subtitle: '订单号：#20260625001 · ¥156.00', statusLabel: '已支付' },
  { time: '14:35', type: 'refund', title: '用户李慕申请退款《封神2》普通场x1', subtitle: '订单号：#20260625002 · ¥49.90', statusLabel: '退款中' },
  { time: '13:22', type: 'comment', title: '用户王亚飞对《热辣滚烫》发表影评', subtitle: '评分：★★★★★ · 内容审核中', statusLabel: '待审核' },
  { time: '11:08', type: 'cancel', title: '用户赵明取消订单《熊出没·逆转时空》x3', subtitle: '订单号：#20260625003 · ¥119.70', statusLabel: '已取消' },
  { time: '10:45', type: 'buy', title: '用户陈华购买了《哪吒之魔童闹海》VIP场x2', subtitle: '订单号：#20260625004 · ¥298.00', statusLabel: '已支付' },
])

// ============ 热销产品 ============
const hotProducts = ref([])

// ============ 柱状图 - 热销电影 Top 10 ============
const initBarChart = async () => {
  if (!barChart.value) return
  
  // 加载热销电影数据
  let movieNames = []
  let movieSales = []
  try {
    const res = await adminApi.dashboard.getTopMovies()
    if (res.data && res.data.length > 0) {
      // 反转以便名次从上到下
      const list = [...res.data].reverse()
      movieNames = list.map(m => m.name.length > 6 ? m.name.substring(0, 6) + '…' : m.name)
      movieSales = list.map(m => Number(m.sales) || 0)
    }
  } catch (e) {
    console.error('加载热销电影失败:', e)
    movieNames = ['无数据']
    movieSales = [0]
  }
  
  const chart = echarts.init(barChart.value)
  const maxVal = Math.max(...movieSales, 1)
  
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e8ecf1',
      borderWidth: 1,
      padding: [8, 12],
      textStyle: { color: '#333', fontSize: 12 },
      extraCssText: 'box-shadow: 0 4px 12px rgba(0,0,0,0.1); border-radius: 6px;',
      formatter: (params) => {
        const p = params[0]
        return `<div>
          <div style="font-size:14px;font-weight:600;color:#333;margin-bottom:4px">${p.name}</div>
          <div style="display:flex;align-items:center;gap:6px;">
            <span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:#f97316;"></span>
            <span style="font-size:16px;font-weight:700;color:#333">${p.value} 单</span>
          </div>
        </div>`
      }
    },
    grid: { top: 10, right: 30, bottom: 30, left: 80 },
    xAxis: {
      type: 'value',
      name: '订单数',
      nameTextStyle: { color: '#8c9ba5', fontSize: 11 },
      max: Math.ceil(maxVal * 1.2),
      splitLine: { lineStyle: { color: '#f1f4f7', type: 'dashed' } },
      axisLabel: { color: '#8c9ba5', fontSize: 10 },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      data: movieNames,
      axisLine: { lineStyle: { color: '#e8ecf1' } },
      axisLabel: { color: '#333', fontSize: 11 },
      axisTick: { show: false },
      inverse: true
    },
    series: [{
      type: 'bar',
      data: movieSales,
      barWidth: '50%',
      label: {
        show: true,
        position: 'right',
        fontSize: 11,
        color: '#333',
        formatter: '{c} 单'
      },
      itemStyle: {
        borderRadius: [0, 4, 4, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#f97316' },
          { offset: 1, color: '#fb923c' }
        ])
      },
      emphasis: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#ea580c' },
            { offset: 1, color: '#f97316' }
          ])
        }
      }
    }]
  })
  
  chartInstances.push(chart)
}

// ============ 折线图 - 月销售额 ============
const initLineChart = async () => {
  if (!lineChart.value) return
  
  // 加载月度销售数据
  let monthLabels = []
  let monthSales = []
  try {
    const res = await adminApi.dashboard.getMonthlySales()
    if (res.data && res.data.length > 0) {
      // SQL DATE_FORMAT %m 返回 '06月'，统一去掉前导0变成 '6月'
      monthLabels = res.data.map(m => String(m.month).replace(/^0/, ''))
      monthSales = res.data.map(m => Number(m.sales) || 0)
    }
  } catch (e) {
    console.error('加载月度销售失败:', e)
    monthLabels = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    monthSales = [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
  }
  
  // 如果数据不足12个月，补齐
  const allMonths = []
  for (let i = 1; i <= 12; i++) {
    allMonths.push(i + '月')
  }
  const salesMap = {}
  monthLabels.forEach((m, i) => { salesMap[m] = monthSales[i] })
  const fullSales = allMonths.map(m => salesMap[m] || 0)

  // 更新图表右上角的总销售额为当年各月总和
  const yearlyTotal = fullSales.reduce((sum, v) => sum + v, 0)
  chartTotalSales.value = formatSales(yearlyTotal)

  const chart = echarts.init(lineChart.value)
  const maxVal = Math.max(...fullSales, 1)
  
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e8ecf1',
      borderWidth: 1,
      padding: [8, 12],
      textStyle: { color: '#333', fontSize: 12 },
      extraCssText: 'box-shadow: 0 4px 12px rgba(0,0,0,0.1); border-radius: 6px;',
      formatter: (params) => {
        const p = params[0]
        return `<div>
          <div style="font-size:14px;font-weight:600;color:#333;margin-bottom:4px">${p.axisValue}</div>
          <div style="display:flex;align-items:center;gap:6px;">
            <span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:#4285f4;"></span>
            <span style="font-size:16px;font-weight:700;color:#333">¥${p.value.toLocaleString()}</span>
          </div>
        </div>`
      }
    },
    grid: { top: 20, right: 20, bottom: 30, left: 55 },
    xAxis: {
      type: 'category',
      data: allMonths,
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#e8ecf1' } },
      axisLabel: { color: '#8c9ba5', fontSize: 11 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      name: '销售额(¥)',
      nameTextStyle: { color: '#8c9ba5', fontSize: 11 },
      max: Math.ceil(maxVal * 1.2),
      splitLine: { lineStyle: { color: '#f1f4f7', type: 'dashed' } },
      axisLabel: { color: '#8c9ba5', fontSize: 10 },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    series: [{
      type: 'line',
      data: fullSales,
      smooth: 0.4,
      symbol: 'circle',
      symbolSize: 6,
      showSymbol: true,
      lineStyle: {
        width: 2.5,
        color: '#4285f4',
        shadowBlur: 10,
        shadowColor: 'rgba(66,133,244,0.3)',
        shadowOffsetY: 4
      },
      itemStyle: {
        color: '#4285f4',
        borderColor: '#fff',
        borderWidth: 2
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(66,133,244,0.15)' },
          { offset: 0.5, color: 'rgba(66,133,244,0.05)' },
          { offset: 1, color: 'rgba(66,133,244,0.01)' }
        ])
      },
      emphasis: {
        focus: 'series',
        symbol: 'circle',
        symbolSize: 10,
        itemStyle: {
          color: '#4285f4',
          borderColor: '#fff',
          borderWidth: 3,
          shadowBlur: 8,
          shadowColor: 'rgba(66,133,244,0.5)'
        }
      }
    }]
  })
  
  chartInstances.push(chart)
}

onMounted(() => {
  startNumberAnimations()
  updatePendingCount()
  
  nextTick(() => {
    initBarChart()
    initLineChart()
  })
  
  window.addEventListener('resize', () => {
    chartInstances.forEach(c => c && c.resize())
  })
})

onUnmounted(() => {
  chartInstances.forEach(c => c && c.dispose())
  chartInstances = []
})
</script>

<style scoped>
.admin-dashboard {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* ============ 顶部统计卡片 ============ */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
  align-items: start;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 10px 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  transition: box-shadow 0.3s;
}

.stat-card:hover {
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0;
}

.card-label {
  font-size: 13px;
  color: #8c9ba5;
}



.card-body {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 6px;
  margin-bottom: 0;
}

.card-number {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  white-space: nowrap;
}

.spark-chart {
  width: 75px;
  height: 42px;
  flex-shrink: 0;
}

.spark-chart-large {
  width: 90px;
  height: 45px;
  margin-left: auto;
}

.spark-chart-donut {
  width: 48px;
  height: 48px;
  margin-left: auto;
  margin-top: -3px;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.trend-icon {
  font-size: 10px;
  margin-right: 2px;
}

.trend-icon.up {
  color: #34a853;
}

.trend-icon.down {
  color: #ea4335;
}

.trend-percent {
  font-weight: 600;
}

.trend-percent.up {
  color: #34a853;
}

.trend-percent.down {
  color: #ea4335;
}

.trend-label {
  color: #8c9ba5;
  margin-left: 2px;
}

/* ============ 中间区域 ============ */
.middle-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.left-panel,
.right-panel {
  display: flex;
  flex-direction: column;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  flex: 1;
}

.chart-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.chart-card-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.chart-card-subtitle {
  font-size: 12px;
  color: #8c9ba5;
}

.bar-chart-container {
  width: 100%;
  height: 300px;
}

/* ============ 用户概述 ============ */
.user-overview {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f2f5;
}

.overview-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.overview-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.overview-desc {
  font-size: 12px;
  color: #8c9ba5;
  margin: 0 0 16px 0;
  line-height: 1.5;
}

.overview-stats {
  display: flex;
  gap: 24px;
}

.overview-item {
  text-align: left;
}

.overview-value {
  font-size: 22px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.trend-text {
  color: #34a853;
}

.overview-label {
  font-size: 11px;
  color: #8c9ba5;
}

/* ============ 折线图 ============ */
.line-chart-wrapper {
  display: flex;
  flex-direction: column;
}

.line-chart-container {
  width: 100%;
  height: 300px;
}

/* ============ 底部区域 ============ */
.bottom-section {
  display: grid;
  grid-template-columns: 1fr 300px 280px;
  gap: 20px;
}

.bottom-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.card-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 4px 0;
}

.card-subtitle {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #8c9ba5;
}

.time-tabs {
  display: flex;
  gap: 4px;
}

.tab-btn {
  padding: 4px 12px;
  border-radius: 4px;
  border: 1px solid #e8ecf1;
  background: #fff;
  font-size: 12px;
  color: #8c9ba5;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn.active {
  background: #f0f4ff;
  color: #4285f4;
  border-color: #4285f4;
}

/* ============ 新用户列表 ============ */
.user-list {
  margin-top: 8px;
}

.user-list-header {
  display: grid;
  grid-template-columns: 100px 60px 50px 1fr;
  gap: 12px;
  padding: 8px 0;
  font-size: 11px;
  color: #8c9ba5;
  border-bottom: 1px solid #f0f2f5;
}

.user-item {
  display: grid;
  grid-template-columns: 100px 60px 50px 1fr;
  gap: 12px;
  padding: 12px 0;
  align-items: center;
  border-bottom: 1px solid #f8f9fa;
}

.user-item:last-child {
  border-bottom: none;
}

.user-avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #f0f2f5;
}

.user-name {
  font-size: 13px;
  color: #1a1a2e;
}

.user-region,
.user-gender {
  font-size: 12px;
  color: #5a6c7d;
}

.user-progress {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-bar-bg {
  flex: 1;
  height: 4px;
  background: #f0f2f5;
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar-fill {
  height: 100%;
  border-radius: 2px;
  transition: width 1s ease;
}

.progress-text {
  font-size: 11px;
  color: #8c9ba5;
  min-width: 28px;
  text-align: right;
}

/* ============ 动态列表 ============ */
.activity-list {
  margin-top: 8px;
}

.activity-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f8f9fa;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-avatar img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-text {
  margin: 0 0 4px 0;
  font-size: 12px;
  line-height: 1.5;
  color: #5a6c7d;
}

.activity-user {
  color: #1a1a2e;
  font-weight: 500;
}

.activity-action {
  color: #8c9ba5;
}

.activity-target {
  color: #4285f4;
}

.activity-time {
  font-size: 11px;
  color: #b0bec5;
}

/* ============ 代办事项 ============ */
.todo-list {
  margin-top: 8px;
}

.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f8f9fa;
}

.todo-item:last-child {
  border-bottom: none;
}

.todo-checkbox {
  position: relative;
  cursor: pointer;
  user-select: none;
}

.todo-checkbox input {
  position: absolute;
  opacity: 0;
  cursor: pointer;
  width: 0;
  height: 0;
}

.checkmark {
  display: block;
  width: 18px;
  height: 18px;
  border: 2px solid #e8ecf1;
  border-radius: 4px;
  transition: all 0.2s;
}

.todo-checkbox input:checked ~ .checkmark {
  background: #4285f4;
  border-color: #4285f4;
}

.checkmark::after {
  content: '';
  position: absolute;
  display: none;
  left: 6px;
  top: 2px;
  width: 4px;
  height: 9px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.todo-checkbox input:checked ~ .checkmark::after {
  display: block;
}

.todo-content {
  flex: 1;
}

.todo-content.completed .todo-title {
  color: #b0bec5;
  text-decoration: line-through;
}

.todo-title {
  font-size: 13px;
  color: #1a1a2e;
  margin-bottom: 4px;
  transition: all 0.2s;
}

.todo-time {
  font-size: 11px;
  color: #b0bec5;
}

/* ============ 底部新增：最近交易 + 热销产品 ============ */
.bottom-new-section {
  display: grid;
  grid-template-columns: 0.65fr 1fr;
  gap: 20px;
  margin-top: 20px;
}

/* ============ 最近交易 - 时间线 ============ */
.transactions-list {
  margin-top: 8px;
}

.transaction-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f8f9fa;
  position: relative;
}

.transaction-item:last-child {
  border-bottom: none;
}

.tx-time {
  font-size: 12px;
  color: #8c9ba5;
  min-width: 40px;
  padding-top: 2px;
}

.tx-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-top: 5px;
  flex-shrink: 0;
}

.dot-buy {
  background: #4285f4;
  box-shadow: 0 0 0 3px rgba(66, 133, 244, 0.15);
}

.dot-refund {
  background: #fbbc04;
  box-shadow: 0 0 0 3px rgba(251, 188, 4, 0.15);
}

.dot-comment {
  background: #34a853;
  box-shadow: 0 0 0 3px rgba(52, 168, 83, 0.15);
}

.dot-cancel {
  background: #ea4335;
  box-shadow: 0 0 0 3px rgba(234, 67, 53, 0.15);
}

.tx-content {
  flex: 1;
  min-width: 0;
}

.tx-title {
  font-size: 13px;
  color: #1a1a2e;
  font-weight: 500;
  margin-bottom: 4px;
  line-height: 1.4;
}

.tx-subtitle {
  font-size: 12px;
  color: #8c9ba5;
}

.tx-status {
  flex-shrink: 0;
}

.status-tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 4px;
  font-weight: 500;
}

.tag-buy {
  background: #e8f0fe;
  color: #4285f4;
}

.tag-refund {
  background: #fef7e0;
  color: #e8a838;
}

.tag-comment {
  background: #e6f4ea;
  color: #34a853;
}

.tag-cancel {
  background: #fce8e6;
  color: #ea4335;
}

/* ============ 热销产品 - 表格 ============ */
.products-table {
  margin-top: 8px;
}

.products-header {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 0.8fr 1.2fr;
  gap: 12px;
  padding: 8px 0;
  font-size: 11px;
  color: #8c9ba5;
  border-bottom: 1px solid #f0f2f5;
}

.product-row {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 0.8fr 1.2fr;
  gap: 12px;
  padding: 14px 0;
  align-items: center;
  border-bottom: 1px solid #f8f9fa;
}

.product-row:last-child {
  border-bottom: none;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #f5f7fa;
  object-fit: cover;
}

.product-name {
  font-size: 13px;
  color: #1a1a2e;
  font-weight: 500;
  margin-bottom: 2px;
}

.product-category {
  font-size: 11px;
  color: #8c9ba5;
}

.price-value {
  font-size: 13px;
  color: #ea4335;
  font-weight: 600;
}

.stock-badge {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 4px;
  font-weight: 500;
}

.stock-sufficient {
  background: #e6f4ea;
  color: #34a853;
}

.stock-low {
  background: #fef7e0;
  color: #e8a838;
}

.stock-out {
  background: #fce8e6;
  color: #ea4335;
}

.stock-normal {
  background: #e8f0fe;
  color: #4285f4;
}

.sales-value {
  font-size: 13px;
  color: #1a1a2e;
  font-weight: 500;
}

.sales-bar {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sales-bar-bg {
  flex: 1;
  height: 5px;
  background: #f0f2f5;
  border-radius: 3px;
  overflow: hidden;
}

.sales-bar-fill {
  height: 100%;
  border-radius: 3px;
}

.sales-percent {
  font-size: 11px;
  color: #8c9ba5;
  min-width: 28px;
  text-align: right;
}

/* ============ 响应式 ============ */
@media (max-width: 1400px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .middle-section {
    grid-template-columns: 1fr;
  }
  
  .bottom-section {
    grid-template-columns: 1fr 1fr;
  }
  
  .bottom-new-section {
    grid-template-columns: 1fr;
  }
  
  .todo-card {
    grid-column: span 2;
  }
}

@media (max-width: 900px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
  
  .bottom-section {
    grid-template-columns: 1fr;
  }
  
  .bottom-new-section {
    grid-template-columns: 1fr;
  }
  
  .todo-card {
    grid-column: span 1;
  }
}
</style>
