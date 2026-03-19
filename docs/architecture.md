# 婚纱商城系统架构设计

## 1. 系统概述

独立电商婚纱商城，面向全球用户，支持多语言多货币，主打高端婚纱礼服销售，未来集成AI能力实现智能推荐和客服。

## 2. 技术栈

### 2.1 前端技术栈

| 类别 | 技术选型 | 说明 |
|------|---------|------|
| 框架 | React 18 + TypeScript | 类型安全 |
| 构建 | Vite 5 | 快速开发 |
| 路由 | React Router v6 | 客户端路由 |
| 状态 | Zustand | 轻量状态管理 |
| 数据 | TanStack Query + Axios | 数据获取与缓存 |
| UI库 | Ant Design 5 | 企业级UI |
| 国际化 | i18next | 多语言支持 |
| 动画 | Framer Motion | 交互动画 |
| 样式 | CSS Variables + SCSS | 主题支持 |

### 2.2 后端技术栈

| 类别 | 技术选型 | 说明 |
|------|---------|------|
| 核心语言 | Java 17 | LTS版本 |
| 框架 | Spring Boot 3.2 | 主流框架 |
| 微服务 | Spring Cloud 2023 | 服务治理 |
| 服务注册 | Nacos | 配置与服务发现 |
| ORM | MyBatis Plus 3.5 | 简化数据库操作 |
| 数据库 | MySQL 8.0 | 主数据库 |
| 缓存 | Redis | 高性能缓存 |
| 消息 | Kafka | 异步消息 |
| 网关 | Spring Cloud Gateway | 统一入口 |
| 限流 | Sentinel | 流量控制 |
| 事务 | Seata | 分布式事务 |
| AI | LangChain4j + Azure OpenAI | AI能力 |

## 3. 系统架构图

```
                            ┌─────────────────────────────────────────┐
                            │                  CDN                    │
                            │         (静态资源加速分发)               │
                            └─────────────────┬─────────────────────┘
                                              │
                                              ▼
┌──────────┐    ┌──────────────────────────────────────────────────────┐
│  用户端   │    │                   Load Balancer                     │
│  (H5/App) │───▶│                    (Nginx)                          │
└──────────┘    └──────────────────────┬───────────────────────────────┘
                                       │
                                       ▼
                    ┌──────────────────────────────────────────────────┐
                    │              Spring Cloud Gateway                 │
                    │         (认证、限流、路由、日志)                    │
                    └──────────────────────┬───────────────────────────┘
                                           │
           ┌───────────┬───────────────────┼───────────────────┬───────────┐
           │           │                   │                   │           │
           ▼           ▼                   ▼                   ▼           ▼
    ┌──────────┐ ┌──────────┐       ┌──────────┐       ┌──────────┐ ┌──────────┐
    │User Svc  │ │Product   │       │Order     │       │Payment   │ │AI        │
    │ :8081    │ │Service   │       │Service   │       │Service   │ │Service   │
    │          │ │ :8082    │       │ :8083    │       │ :8084    │ │ :8085    │
    └─────┬────┘ └────┬─────┘       └────┬─────┘       └────┬─────┘ └────┬────┘
          │          │                   │                   │          │
          └──────────┴───────────────────┴───────────────────┴──────────┘
                                   │          │
                    ┌──────────────┴──┐      │
                    │                 │      │
                    ▼                 ▼      ▼
             ┌──────────┐      ┌──────────┐ ┌──────────┐
             │   Redis  │      │  MySQL   │ │  Kafka   │
             │ (缓存)   │      │ (主库)   │ │  (消息)   │
             └──────────┘      └──────────┘ └──────────┘
```

## 4. 微服务设计

### 4.1 用户服务 (User Service)

**端口**: 8081

**职责**:
- 用户注册/登录/JWT认证
- 用户信息管理
- 收货地址管理
- 会员等级与积分
- AI客服用户识别

**核心API**:
```
POST   /api/v1/auth/register     # 用户注册
POST   /api/v1/auth/login        # 用户登录
POST   /api/v1/auth/refresh      # 刷新Token
GET    /api/v1/users/{id}        # 获取用户信息
PUT    /api/v1/users/profile     # 更新个人信息
GET    /api/v1/addresses         # 获取地址列表
POST   /api/v1/addresses         # 新增地址
PUT    /api/v1/addresses/{id}   # 更新地址
DELETE /api/v1/addresses/{id}   # 删除地址
PUT    /api/v1/addresses/{id}/default  # 设置默认地址
```

**数据模型**:
```sql
users (id, username, email, phone, password_hash, nickname, avatar,
       gender, birthday, points, level, status, last_login_at, created_at, updated_at)

user_addresses (id, user_id, receiver_name, phone, province, city,
                district, detail_address, postal_code, is_default, created_at, updated_at)
```

### 4.2 商品服务 (Product Service)

**端口**: 8082

**职责**:
- 商品管理 (CRUD)
- 分类管理
- 品牌管理
- SKU管理
- 库存管理
- AI智能推荐
- 以图搜图

**核心API**:
```
GET    /api/v1/products                    # 商品列表
GET    /api/v1/products/{id}               # 商品详情
GET    /api/v1/products/search            # 搜索商品
GET    /api/v1/categories                  # 分类列表
GET    /api/v1/brands                      # 品牌列表
POST   /api/v1/products/recommend          # AI推荐商品
```

### 4.3 订单服务 (Order Service)

**端口**: 8083

**职责**:
- 订单创建/查询/取消
- 订单状态流转
- 购物车管理
- 优惠券使用
- 订单履约

**核心API**:
```
POST   /api/v1/cart/items                  # 添加购物车
GET    /api/v1/cart                        # 获取购物车
PUT    /api/v1/cart/items/{id}             # 更新购物车
DELETE /api/v1/cart/items/{id}             # 删除购物车
POST   /api/v1/orders                      # 创建订单
GET    /api/v1/orders                      # 订单列表
GET    /api/v1/orders/{id}                 # 订单详情
PUT    /api/v1/orders/{id}/cancel         # 取消订单
POST   /api/v1/orders/{id}/confirm        # 确认收货
```

### 4.4 支付服务 (Payment Service)

**端口**: 8084

**职责**:
- 支付渠道管理
- 支付下单
- 支付回调
- 退款处理

**核心API**:
```
POST   /api/v1/payments/create              # 创建支付
GET    /api/v1/payments/{id}              # 支付状态
POST   /api/v1/payments/callback          # 支付回调
POST   /api/v1/payments/refund            # 申请退款
```

### 4.5 AI服务 (AI Service)

**端口**: 8085

**职责**:
- 智能客服
- 商品推荐
- 搜索优化
- 图像识别

## 5. 数据库设计

### 5.1 分库分表策略

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   ecommerce     │    │  ecommerce_user │    │ ecommerce_order │
│   (商品主库)    │    │    (用户库)      │    │   (订单库)      │
└────────┬────────┘    └────────┬────────┘    └────────┬────────┘
         │                      │                      │
    ┌────┴────┐            ┌────┴────┐            ┌────┴────┐
    │products │            │  users  │            │ orders  │
    │  _0~3   │            │  _0~3   │            │  _0~3   │
    └─────────┘            └─────────┘            └─────────┘
```

### 5.2 读写分离

```
Master ──▶ Slave0
     ──▶ Slave1
     ──▶ Slave2
```

## 6. 缓存架构

### 6.1 多级缓存

```
┌──────────────────────────────────────────────────────────┐
│                     CDN (静态资源)                        │
├──────────────────────────────────────────────────────────┤
│                  Nginx Local Cache                       │
├──────────────────────────────────────────────────────────┤
│                     Redis Cluster                         │
│   (热点数据、Session、分布式锁、Token、库存锁)             │
├──────────────────────────────────────────────────────────┤
│                   JVM Local Cache                         │
│              (Caffeine - 本地热点缓存)                     │
└──────────────────────────────────────────────────────────┘
```

### 6.2 缓存Key设计

```
# 用户Token
ecommerce:access:{token}           # TTL: 2小时
ecommerce:refresh:{token}          # TTL: 7天

# 用户信息
ecommerce:user:{userId}           # TTL: 30分钟

# 商品缓存
ecommerce:product:{productId}     # TTL: 10分钟
ecommerce:product:list:{hashKey}   # TTL: 5分钟

# 库存锁
ecommerce:stock:lock:{skuId}      # TTL: 30秒

# 限流
ecommerce:rate:{api}:{userId}     # TTL: 1分钟
```

## 7. 消息队列设计

### 7.1 Kafka Topic设计

| Topic | 分区 | 用途 |
|-------|-----|------|
| user-register-topic | 6 | 用户注册事件 |
| user-login-topic | 6 | 用户登录事件 |
| points-change-topic | 6 | 积分变动事件 |
| order-create-topic | 12 | 订单创建事件 |
| order-pay-success-topic | 12 | 支付成功事件 |
| order-cancel-topic | 12 | 订单取消事件 |
| stock-change-topic | 12 | 库存变动事件 |
| notification-topic | 6 | 通知发送事件 |

### 7.2 消息消费

```java
// 消费者组设计
user-service-group     # 用户服务组
product-service-group   # 商品服务组
order-service-group     # 订单服务组
payment-service-group   # 支付服务组
notification-service-group  # 通知服务组
```

## 8. API网关设计

### 8.1 路由配置

```yaml
routes:
  - id: user-service
    uri: lb://user-service
    predicates:
      - Path=/api/v1/auth/**
      - Path=/api/v1/users/**
      - Path=/api/v1/addresses/**
    filters:
      - StripPrefix=0

  - id: product-service
    uri: lb://product-service
    predicates:
      - Path=/api/v1/products/**
      - Path=/api/v1/categories/**
    filters:
      - StripPrefix=0

  - id: order-service
    uri: lb://order-service
    predicates:
      - Path=/api/v1/orders/**
      - Path=/api/v1/cart/**
    filters:
      - StripPrefix=0

  - id: payment-service
    uri: lb://payment-service
    predicates:
      - Path=/api/v1/payments/**
    filters:
      - StripPrefix=0
```

### 8.2 全局过滤器

1. **AuthenticationFilter**: JWT验证
2. **RateLimitFilter**: 限流
3. **LoggingFilter**: 请求日志
4. **CorsFilter**: 跨域处理

## 9. 安全设计

### 9.1 JWT认证流程

```
1. 用户登录 → 验证密码 → 生成AccessToken(2h) + RefreshToken(7d)
2. 访问API → 携带AccessToken → 网关验证Token → 解析UserId → 传递Header
3. Token过期 → 携带RefreshToken → 刷新Token → 获取新的AccessToken
4. RefreshToken过期 → 重新登录
```

### 9.2 敏感数据处理

- 密码: BCrypt加密
- 手机号: 部分脱敏 (138****1234)
- 银行卡: 不可存储，仅存储支付渠道Token
- JWT Secret: Nacos配置中心管理

## 10. AI集成架构

### 10.1 AI服务架构

```
┌─────────────────────────────────────────────────────────────┐
│                      AI Service (8085)                      │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │  智能客服   │  │  智能推荐   │  │  图像识别   │         │
│  │  (GPT-4)   │  │  (LangChain)│  │  (CV Model) │         │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘         │
│         │                │                │                 │
│         └────────────────┴────────────────┘                 │
│                          │                                   │
│                          ▼                                   │
│               ┌─────────────────────┐                        │
│               │   Vector Store      │                        │
│               │  (Milvus/Chroma)   │                        │
│               └─────────────────────┘                        │
└─────────────────────────────────────────────────────────────┘
```

### 10.2 AI应用场景

1. **智能客服**: 7x24自动回复，解答售前咨询
2. **智能推荐**: 基于用户行为和偏好推荐婚纱
3. **以图搜图**: 用户上传参考图片，搜索相似款式
4. **搭配推荐**: 根据用户身形推荐适合的婚纱款式
5. **尺码建议**: 根据身高体重推荐尺码

## 11. 部署架构

### 11.1 Kubernetes部署

```yaml
# 微服务Deployment示例
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    spec:
      containers:
      - name: user-service
        image: registry.example.com/user-service:1.0.0
        ports:
        - containerPort: 8081
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
```

### 11.2 环境规划

| 环境 | 用途 | 集群 |
|------|------|------|
| dev | 开发测试 | Dev K8s |
| test | QA测试 | Test K8s |
| staging | 预发布 | Staging K8s |
| prod | 生产 | Production K8s |

## 12. 监控与运维

### 12.1 监控体系

```
┌─────────────────────────────────────────────────────────────┐
│                      Prometheus + Grafana                   │
├─────────────────────────────────────────────────────────────┤
│  指标监控              │  日志监控         │  链路追踪       │
│  - CPU/Memory          │  - ELK Stack      │  - SkyWalking  │
│  - QPS/Latency         │  - Loki           │  - TraceID     │
│  - Error Rate          │  - Fluentd        │  - 依赖拓扑     │
│  - JVM Metrics         │                   │                │
└─────────────────────────────────────────────────────────────┘
```

### 12.2 告警策略

| 指标 | 阈值 | 动作 |
|------|------|------|
| CPU使用率 | >80% 持续5分钟 | 告警+自动扩容 |
| 内存使用率 | >85% | 告警 |
| QPS | <100 (正常时) | 告警 |
| 错误率 | >1% | 告警 |
| P99延迟 | >500ms | 告警 |
