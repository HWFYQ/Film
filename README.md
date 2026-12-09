# Film 电影订票微服务系统

基于 **Spring Cloud + Spring Boot + Vue 3** 的前后端分离电影订票项目，包含用户端、后台管理端、统一网关及多个业务微服务，覆盖从浏览电影、选择影院和场次、在线选座到订单支付的完整购票流程。

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.12-brightgreen)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.3-green)
![Vue](https://img.shields.io/badge/Vue-3.x-4FC08D)
![Vite](https://img.shields.io/badge/Vite-4.x-646CFF)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1)

## 项目简介

本项目采用微服务架构，将用户、电影、影院、订单等核心业务拆分为独立服务，通过 Nacos 实现服务注册与发现，通过 Spring Cloud Gateway 统一处理请求路由和身份鉴权。

前端分为用户端与后台管理端：用户端提供电影浏览、选座购票、订单管理和 AI 助手等功能；后台管理端提供电影、影院、放映厅、场次、用户、订单和评论等管理功能。

## 功能简介

### 用户端

1. 用户注册、登录、个人资料管理和愿望单管理。
2. 电影列表、电影搜索、电影详情、演职人员和剧照展示。
3. 影院列表、按电影选择影院、放映场次查询。
4. 在线选座、订单确认、订单取消和个人订单查询。
5. 支付宝沙箱支付、支付状态查询和支付结果展示。
6. 电影评论与 AI 电影助手。

### 后台管理端

1. 管理员登录、个人中心和首页数据概览。
2. 电影信息管理，包括电影新增、编辑、查询和状态维护。
3. 影院、放映厅和放映场次管理。
4. 用户信息及账号状态管理。
5. 订单信息查询与管理。
6. 用户评论查询与管理。

### 后端通用能力

- 基于 Gateway 的统一路由与鉴权。
- 基于 Nacos 的服务注册、发现与可选配置导入。
- 基于 JWT 的用户身份认证。
- 基于 Redis 的数据缓存和订单状态辅助管理。
- 订单过期处理与支付回调处理。
- 集成 Coze 智能体和支付宝沙箱能力。

## 主要页面展示

以下截图展示了从浏览影片、筛选影院、选择场次到在线选座、支付和订单管理的完整购票流程。

### 1. 平台首页浏览

![平台首页浏览页面](docs/images/platform-home.png)

### 2. 影院查询

![影院查询页面](docs/images/cinema-search.png)

### 3. 选择场次

![选择场次页面](docs/images/session-selection.png)

### 4. 在线选座

![在线选座页面](docs/images/seat-selection.png)

### 5. 在线支付

![支付宝沙箱在线支付页面](docs/images/online-payment.png)

### 6. 订单管理

![订单管理页面](docs/images/order-management.png)

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 开发语言 | Java 17、JavaScript |
| 后端框架 | Spring Boot 3.2.12、Spring Cloud 2023.0.3 |
| 微服务组件 | Spring Cloud Alibaba 2023.0.1.2、Nacos、Spring Cloud Gateway |
| 数据访问 | MyBatis Plus 3.5.8、MySQL 8 |
| 缓存 | Redis |
| 身份认证 | JWT、Bearer Token |
| 用户端 | Vue 3、Vite 4、Vue Router、Pinia、Element Plus、Axios |
| 管理端 | Vue 3、Vite 4、Vue Router、Element Plus、Axios、ECharts |
| 第三方能力 | Coze API、支付宝沙箱 |
| 构建工具 | Maven、npm |

## 项目结构

```text
Film
├── film-gateway          # 统一网关：路由转发、跨域和鉴权
├── film-user             # 用户服务：登录注册、个人中心、愿望单
├── film-movie            # 电影服务：电影、评论、日历和 AI 助手
├── film-cinema           # 影院服务：影院、放映厅和放映场次
├── film-order            # 订单服务：选座下单、订单和支付
├── film-common           # 公共模块：通用返回对象、JWT 和公共工具
├── film-front            # Vue 3 用户端
├── film-admin            # Vue 3 后台管理端
└── pom.xml               # Maven 多模块聚合配置
```

## 服务端口

| 服务 | 默认端口 | 说明 |
| --- | ---: | --- |
| film-user | 8081 | 用户服务 |
| film-movie | 8082 | 电影、评论和 AI 服务 |
| film-cinema | 8083 | 影院、放映厅和场次服务 |
| film-order | 8084 | 订单和支付服务 |
| film-gateway | 8888 | 统一网关入口 |
| film-front | 3000 | 用户端开发服务器 |
| film-admin | 5174 | 管理端开发服务器 |
| Nacos | 8848 | 服务注册与配置中心 |

## 快速开始

### 1. 环境要求

开始之前，请确保本地已安装并运行：

- JDK 17
- Maven 3.8+
- Node.js 16+ 和 npm
- MySQL 8
- Redis
- Nacos

Nacos 默认连接 `localhost:8848`，Redis 默认连接 `localhost:6379`。

### 2. 克隆项目

```bash
git clone https://github.com/HWFYQ/Film.git
cd Film
```

### 3. 初始化数据库

创建 MySQL 数据库：

```sql
CREATE DATABASE maoyan_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

项目默认连接 `maoyan_db`。当前仓库提供了用户状态字段的增量脚本：

```text
film-user/src/main/resources/db/migration/V1__add_user_status.sql
```

首次部署时还需要准备项目各业务模块所需的数据表及基础数据。

### 4. 配置环境变量

为避免密码和私钥进入代码仓库，敏感配置通过环境变量注入。可在 PowerShell 中设置：

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的数据库密码"
$env:JWT_SECRET="请替换为至少32字节的随机密钥"
```

使用 AI 助手和支付宝沙箱时，再配置以下变量：

```powershell
$env:COZE_API_KEY="你的 Coze API Key"
$env:ALIPAY_APP_ID="你的支付宝沙箱应用 ID"
$env:ALIPAY_APP_PRIVATE_KEY="你的支付宝应用私钥"
$env:ALIPAY_PUBLIC_KEY="你的支付宝公钥"
```

使用 IDE 启动时，也可以将上述变量配置到对应服务的运行环境中。

### 5. 构建后端

在项目根目录执行：

```bash
mvn clean install -DskipTests
```

### 6. 启动后端服务

先启动 MySQL、Redis 和 Nacos，然后在独立终端中分别启动以下服务：

```bash
mvn spring-boot:run -pl film-user
```

```bash
mvn spring-boot:run -pl film-movie
```

```bash
mvn spring-boot:run -pl film-cinema
```

```bash
mvn spring-boot:run -pl film-order
```

```bash
mvn spring-boot:run -pl film-gateway
```

`film-common` 是公共依赖模块，不需要单独启动。

### 7. 启动用户端

```bash
cd film-front
npm install
npm run dev
```

访问：<http://localhost:3000>

### 8. 启动后台管理端

另开一个终端，在项目根目录执行：

```bash
cd film-admin
npm install
npm run dev
```

访问：<http://localhost:5174>

两个前端均会将接口请求代理到 `http://localhost:8888`，请确保网关及后端服务已启动。

## 构建验证

后端编译：

```bash
mvn -DskipTests compile
```

用户端生产构建：

```bash
cd film-front
npm run build
```

管理端生产构建：

```bash
cd film-admin
npm run build
```

## 配置与安全说明

- 不要将真实数据库密码、JWT 密钥、API Key 或支付私钥提交到仓库。
- `.env` 文件、IDE 配置、`node_modules`、`target` 和 `dist` 已通过 `.gitignore` 排除。
- 支付宝回调地址默认指向本地订单服务，部署到服务器后需要同步修改。
- 本项目适合用于微服务与前后端分离项目学习，生产部署前仍需完善数据库初始化、密钥管理和安全加固。
