import request from './request'

// 用户相关API
export const userApi = {
  // 登录
  login(data) {
    return request.post('/user/login', data)
  },
  // 注册
  register(data) {
    return request.post('/user/register', data)
  },
  // 获取验证码
  getVerifyCode() {
    return request.get('/user/verifycode')
  },
  // 发送注册验证码
  sendCode(phone) {
    return request.get('/user/sendcode', { params: { phone } })
  },
  // 检查账号
  checkAccount(account) {
    return request.get('/user/check', { params: { account } })
  },
  // 获取当前用户
  getCurrentUser() {
    return request.get('/user/current')
  },
  // 用户中心
  getUserCenter() {
    return request.get('/user/center')
  },
  // 更新用户中心
  updateUserCenter(data) {
    return request.put('/user/center', data)
  },
  // 修改密码
  changePassword(data) {
    return request.put('/user/password', data)
  },
  // 更新头像
  updateAvatar(data) {
    return request.put('/user/avatar', data)
  },
  // 登出
  logout() {
    return request.post('/user/logout')
  },
  // 切换想看状态
  toggleWish(movieId) {
    return request.post(`/user/wish/${movieId}`)
  },
  // 检查是否想看
  checkWish(movieId) {
    return request.get(`/user/wish/${movieId}`)
  },
  // 获取我的收藏列表（分页）
  getMyWishes(pageNum = 1, pageSize = 10) {
    return request.get('/user/wishes', { params: { pageNum, pageSize } })
  }
}

// 电影相关API
export const movieApi = {
  // 获取首页数据
  getIndexData() {
    return request.get('/movie/index')
  },
  // 电影列表
  getMovieList(params) {
    return request.get('/movie/list', { params })
  },
  // 电影详情
  getMovieDetail(id) {
    return request.get(`/movie/detail/${id}`)
  },
  // 搜索电影
  searchMovies(params) {
    return request.get('/movie/search', { params })
  },
  // 即将上映
  getUpcomingMovies() {
    return request.get('/movie/upcoming')
  },
  // 正在热映
  getNowShowingMovies() {
    return request.get('/movie/nowshowing')
  },
  // 获取所有类型
  getAllTypes() {
    return request.get('/movie/types')
  },
  // 获取所有地区
  getAllAreas() {
    return request.get('/movie/areas')
  },
  // 获取所有年代
  getAllYears() {
    return request.get('/movie/years')
  },
  // 获取日历数据（按日期查询上映电影）
  getCalendar(date) {
    return request.get('/movie/calendar', { params: { date } })
  }
}

// 影院相关API
export const cinemaApi = {
  // 影院列表
  getCinemaList(params) {
    return request.get('/cinema/list', { params })
  },
  // 影院详情
  getCinemaDetail(id) {
    return request.get(`/cinema/detail/${id}`)
  },
  // 选择影院（电影可选影院）
  selectCinema(movieId) {
    return request.get('/cinema/select', { params: { movieId } })
  },
  // 场次列表
  getSessionList(params) {
    return request.get('/cinema/session/list', { params })
  },
  // 筛选影院
  filterCinemas(params) {
    return request.get('/cinema/filter', { params })
  }
}

// 场次相关API
export const sessionApi = {
  // 场次详情
  getSessionDetail(id) {
    return request.get(`/session/detail/${id}`)
  },
  // 场次列表
  getSessionList(movieId, cinemaId) {
    return request.get('/session/list', { params: { movieId, cinemaId } })
  },
  // 获取电影可选日期（根据影院和电影）
  getShowDatesByMovie(cinemaId, movieId) {
    return request.get('/session/dates', { params: { cinemaId, movieId } })
  },
  // 更新座位状态
  updateSeatStatus(data) {
    return request.post('/session/seat/update', data)
  }
}

// 影厅相关API
export const hallApi = {
  // 影厅列表
  getHallList(cinemaId) {
    return request.get(`/hall/list/${cinemaId}`)
  },
  // 影厅详情
  getHallDetail(id) {
    return request.get(`/hall/detail/${id}`)
  }
}

// 订单相关API
export const orderApi = {
  // 创建订单
  createOrder(data) {
    return request.post('/order/create', data)
  },
  // 订单列表
  getOrderList(page = 1, pageSize = 10) {
    return request.get(`/order/my?page=${page}&pageSize=${pageSize}`)
  },
  // 订单详情
  getOrderDetail(orderNumber) {
    return request.get(`/order/detail/${orderNumber}`)
  },
  // 取消订单
  cancelOrder(orderNumber) {
    return request.post(`/order/cancel/${orderNumber}`)
  },
  // 获取已售座位
  getSoldSeats(sessionId) {
    return request.get(`/order/seats/${sessionId}`)
  }
}

// 支付相关API
export const payApi = {
  // 发起支付
  submitPayment(data) {
    return request.post('/pay/submit', data)
  },
  // 查询支付状态
  getPayStatus(orderNumber) {
    return request.get(`/pay/status/${orderNumber}`)
  },
  // 支付成功
  getPaySuccess(orderNumber) {
    return request.get(`/pay/success/${orderNumber}`)
  },
  // 支付失败
  getPayError(orderNumber) {
    return request.get(`/pay/error/${orderNumber}`)
  }
}

// AI助手相关API（AI对话需要较长超时时间，因为要调用扣子API并轮询等待回复）
export const aiApi = {
  // 发起对话
  chat(data) {
    return request.post('/ai/chat', data, { timeout: 60000 })  // 60秒超时
  },
  // 清除会话
  clearSession(userId) {
    return request.delete(`/ai/session/${userId}`)
  }
}

// 评论相关API
export const commentApi = {
  // 添加评论
  addComment(data) {
    return request.post('/comment/add', data)
  },
  // 删除评论
  deleteComment(id) {
    return request.delete(`/comment/${id}`)
  },
  // 获取电影评论
  getMovieComments(movieId) {
    return request.get(`/comment/movie/${movieId}`)
  }
}
