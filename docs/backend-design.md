# 婚纱商城后端详细设计

## 1. 技术栈

| 类别 | 技术选型 | 版本 |
|------|---------|------|
| 语言 | Java | 17 (LTS) |
| 框架 | Spring Boot | 3.2.0 |
| 微服务 | Spring Cloud | 2023.0.0 |
| 服务注册 | Nacos | 2.2.3 |
| ORM | MyBatis Plus | 3.5.5 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7.x |
| 消息队列 | Kafka | 3.6.0 |
| 分布式事务 | Seata | 1.7.1 |
| 限流熔断 | Sentinel | 1.8.8 |
| AI集成 | LangChain4j | 0.30.0 |

## 2. 项目结构

```
backend/
├── pom.xml                      # 父 POM
│
├── common/                       # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/ecommerce/common/
│       ├── exception/           # 异常定义
│       │   ├── BusinessException.java
│       │   └── GlobalExceptionHandler.java
│       ├── response/            # 统一响应
│       │   └── ApiResponse.java
│       ├── constants/           # 常量定义
│       │   └── RedisKeys.java
│       ├── feign/              # Feign客户端
│       │   └── UserFeignClient.java
│       └── util/               # 工具类
│
├── user-service/                # 用户服务
│   ├── pom.xml
│   └── src/main/java/com/ecommerce/user/
│       ├── UserServiceApplication.java
│       ├── controller/
│       │   └── UserController.java
│       ├── service/
│       │   ├── UserService.java
│       │   └── impl/UserServiceImpl.java
│       ├── mapper/
│       │   ├── UserMapper.java
│       │   └── AddressMapper.java
│       ├── entity/
│       │   ├── User.java
│       │   └── UserAddress.java
│       ├── dto/
│       │   ├── LoginRequest.java
│       │   └── RegisterRequest.java
│       └── vo/
│           └── UserVO.java
│
├── product-service/             # 商品服务
├── order-service/              # 订单服务
├── payment-service/            # 支付服务
└── gateway-service/            # 网关服务
```

## 3. 服务设计

### 3.1 用户服务 (User Service)

**服务端口**: 8081

**模块依赖**:
```xml
<dependencies>
    <dependency>
        <groupId>com.ecommerce</groupId>
        <artifactId>common</artifactId>
    </dependency>
</dependencies>
```

**核心功能**:

| 功能 | 说明 |
|------|------|
| 用户注册 | 手机号+验证码 / 邮箱注册 |
| 用户登录 | 账号密码登录，返回JWT |
| Token刷新 | refreshToken换accessToken |
| 个人信息 | 增删改查用户信息 |
| 地址管理 | CRUD收货地址 |
| 会员积分 | 积分查询、增减 |

**数据库表**:

```sql
-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(500),
    gender TINYINT DEFAULT 0,
    birthday DATE,
    points INT DEFAULT 0 COMMENT '用户积分',
    level TINYINT DEFAULT 1 COMMENT '会员等级',
    status TINYINT DEFAULT 1 COMMENT '1正常 0禁用',
    last_login_at DATETIME,
    last_login_ip VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收货地址表
CREATE TABLE user_addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    province VARCHAR(50) NOT NULL,
    city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    detail_address VARCHAR(255) NOT NULL,
    postal_code VARCHAR(10),
    is_default TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**API 接口**:

```yaml
POST /api/v1/auth/register:
  request:
    username: string
    password: string
    phone: string
    verifyCode: string
  response:
    userId: long
    accessToken: string
    refreshToken: string
    expiresIn: int

POST /api/v1/auth/login:
  request:
    account: string  # 用户名/手机/邮箱
    password: string
  response:
    userId: long
    username: string
    avatar: string
    accessToken: string
    refreshToken: string

POST /api/v1/auth/refresh:
  request:
    refresh_token: string
  response:
    accessToken: string
    refreshToken: string

GET /api/v1/users/{id}:
  response:
    userId: long
    username: string
    nickname: string
    avatar: string
    phone: string
    email: string
    points: int
    level: int

PUT /api/v1/users/profile:
  headers:
    X-User-Id: long
  request:
    nickname: string
    avatar: string
    email: string
```

### 3.2 商品服务 (Product Service)

**服务端口**: 8082

**核心功能**:

| 功能 | 说明 |
|------|------|
| 商品管理 | CRUD商品、SKU |
| 分类管理 | 多级分类 |
| 品牌管理 | 品牌维护 |
| 库存管理 | 库存查询与扣减 |
| 智能推荐 | AI推荐商品 |
| 以图搜图 | 图片相似度搜索 |

**数据库表**:

```sql
-- 商品表
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    subtitle VARCHAR(500),
    category_id BIGINT NOT NULL,
    brand_id BIGINT,
    price DECIMAL(10,2) NOT NULL,
    cost DECIMAL(10,2),
    main_image VARCHAR(500),
    images TEXT COMMENT 'JSON数组',
    description TEXT,
    detail TEXT COMMENT '富文本详情',
    status TINYINT DEFAULT 1 COMMENT '1上架 0下架',
    sales INT DEFAULT 0,
    rating DECIMAL(2,1) DEFAULT 5.0,
    views INT DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME,
    deleted_at DATETIME,
    INDEX idx_category (category_id),
    INDEX idx_brand (brand_id),
    INDEX idx_status (status),
    INDEX idx_sales (sales)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品SKU表
CREATE TABLE product_skus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    sku_code VARCHAR(50) UNIQUE,
    attributes VARCHAR(500) COMMENT 'JSON: 颜色/尺码',
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    lock_stock INT DEFAULT 0 COMMENT '锁定库存',
    image VARCHAR(500),
    created_at DATETIME,
    updated_at DATETIME,
    INDEX idx_product (product_id),
    INDEX idx_sku_code (sku_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品分类表
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    level TINYINT DEFAULT 1,
    sort INT DEFAULT 0,
    icon VARCHAR(255),
    created_at DATETIME,
    updated_at DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品评价表
CREATE TABLE product_reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    rating INT NOT NULL COMMENT '1-5星',
    content VARCHAR(1000),
    images TEXT COMMENT 'JSON数组',
    reply_content VARCHAR(500),
    reply_at DATETIME,
    created_at DATETIME,
    INDEX idx_product (product_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 3.3 订单服务 (Order Service)

**服务端口**: 8083

**核心功能**:

| 功能 | 说明 |
|------|------|
| 购物车 | 增删改查购物车 |
| 订单创建 | 创建订单，扣减库存 |
| 订单查询 | 订单列表和详情 |
| 订单取消 | 取消订单，释放库存 |
| 优惠券 | 优惠券领取和使用 |

**数据库表**:

```sql
-- 购物车表
CREATE TABLE cart_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    quantity INT DEFAULT 1,
    selected TINYINT DEFAULT 1,
    created_at DATETIME,
    updated_at DATETIME,
    INDEX idx_user (user_id),
    UNIQUE INDEX idx_user_sku (user_id, sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL COMMENT 'PENDING/PAID/SHIPPED/COMPLETED/CANCELLED',
    total_amount DECIMAL(10,2) NOT NULL,
    freight_amount DECIMAL(10,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    pay_amount DECIMAL(10,2) NOT NULL,
    pay_type VARCHAR(20),
    pay_time DATETIME,
    address_id BIGINT,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    receiver_province VARCHAR(50),
    receiver_city VARCHAR(50),
    receiver_district VARCHAR(50),
    receiver_address VARCHAR(255),
    remark VARCHAR(500),
    created_at DATETIME,
    updated_at DATETIME,
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单商品表
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    product_name VARCHAR(200),
    sku_attributes VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    created_at DATETIME,
    INDEX idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 优惠券表
CREATE TABLE coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) COMMENT 'DISCOUNT/COUPON',
    rule VARCHAR(500) COMMENT '满减规则',
    discount_amount DECIMAL(10,2),
    discount_percent INT COMMENT '折扣百分比',
    min_amount DECIMAL(10,2) DEFAULT 0,
    max_discount DECIMAL(10,2),
    total_count INT NOT NULL,
    remain_count INT NOT NULL,
    per_limit INT DEFAULT 1,
    start_time DATETIME,
    end_time DATETIME,
    status TINYINT DEFAULT 1,
    created_at DATETIME,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户优惠券表
CREATE TABLE user_coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    order_id BIGINT,
    status VARCHAR(20) COMMENT 'UNUSED/USED/EXPIRED',
    used_at DATETIME,
    created_at DATETIME,
    INDEX idx_user (user_id),
    INDEX idx_coupon (coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 3.4 支付服务 (Payment Service)

**服务端口**: 8084

**核心功能**:

| 功能 | 说明 |
|------|------|
| 支付下单 | 创建支付单 |
| 支付回调 | 第三方支付回调 |
| 退款 | 退款申请与处理 |
| 交易记录 | 支付流水查询 |

**数据库表**:

```sql
-- 支付记录表
CREATE TABLE payment_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_no VARCHAR(64) UNIQUE NOT NULL,
    order_no VARCHAR(32) NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL COMMENT 'PENDING/SUCCESS/FAILED/REFUNDED',
    pay_type VARCHAR(20) COMMENT 'ALIPAY/WECHAT/STRIPE',
    channel_no VARCHAR(64) COMMENT '第三方支付流水号',
    pay_time DATETIME,
    callback_time DATETIME,
    callback_content TEXT,
    created_at DATETIME,
    updated_at DATETIME,
    INDEX idx_order (order_no),
    INDEX idx_user (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 3.5 AI 服务 (AI Service)

**服务端口**: 8085

**核心功能**:

| 功能 | 说明 |
|------|------|
| 智能客服 | GPT-4 多轮对话 |
| 商品推荐 | 基于用户画像推荐 |
| 以图搜图 | 图像特征向量检索 |
| 智能搜索 | 语义理解搜索 |

## 4. 服务间通信

### 4.1 同步通信 (Feign)

```java
// 用户服务调用商品服务
@FeignClient(name = "product-service", path = "/api/v1")
public interface ProductFeignClient {

    @GetMapping("/products/{id}")
    ApiResponse<ProductVO> getProduct(@PathVariable Long id);

    @GetMapping("/products/recommend")
    ApiResponse<List<ProductVO>> getRecommend(@RequestParam Long userId);
}

// 订单服务调用用户服务
@FeignClient(name = "user-service", path = "/api/v1")
public interface UserFeignClient {

    @GetMapping("/users/{id}/validate")
    ApiResponse<Boolean> validateUser(@PathVariable Long id);

    @PostMapping("/users/points/deduct")
    ApiResponse<Void> deductPoints(@RequestBody Map<String, Object> params);
}
```

### 4.2 异步通信 (Kafka)

```java
// 事件定义
public class UserEvent {
    private Long userId;
    private String eventType;
    private Map<String, Object> data;
    private Long timestamp;
}

// Kafka Topic
public interface KafkaTopics {
    String USER_REGISTER = "user-register-topic";
    String USER_LOGIN = "user-login-topic";
    String ORDER_CREATE = "order-create-topic";
    String ORDER_PAY_SUCCESS = "order-pay-success-topic";
    String ORDER_CANCEL = "order-cancel-topic";
    String STOCK_CHANGE = "stock-change-topic";
    String POINTS_CHANGE = "points-change-topic";
    String NOTIFICATION = "notification-topic";
}

// 事件发送
@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishUserRegister(Long userId) {
        kafkaTemplate.send(KafkaTopics.USER_REGISTER, userId,
            Map.of("userId", userId, "timestamp", System.currentTimeMillis()));
    }
}

// 事件消费
@KafkaListener(topics = KafkaTopics.ORDER_PAY_SUCCESS)
public void handleOrderPaySuccess(OrderPaySuccessEvent event) {
    // 1. 给用户增加积分
    // 2. 发送支付成功通知
    // 3. 更新推荐系统用户画像
}
```

## 5. 配置管理

### 5.1 Nacos 配置

```
Data ID: user-service.yaml
Group: DEFAULT_GROUP

spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:3306/ecommerce_user
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

jwt:
  secret: ${JWT_SECRET}
  access-token-expire-hours: 2

redis:
  host: ${REDIS_HOST}
  port: 6379
```

### 5.2 多环境配置

| 环境 | Nacos Namespace |
|------|-----------------|
| dev | dev |
| test | test |
| staging | staging |
| prod | prod |

## 6. 安全设计

### 6.1 JWT 实现

```java
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    public String generateAccessToken(User user) {
        Map<String, Object> claims = Map.of(
            "userId", user.getId(),
            "username", user.getUsername(),
            "type", "access"
        );

        return Jwts.builder()
            .claims(claims)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 2 * 3600 * 1000))
            .signWith(secretKey)
            .compact();
    }

    public boolean validateToken(String token) {
        try {
            String key = RedisKeys.accessToken(token);
            return redisTemplate.hasKey(key);
        } catch {
            return false;
        }
    }
}
```

### 6.2 网关鉴权

```java
@Component
public class AuthGatewayFilter implements GatewayFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 公开路径跳过鉴权
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String token = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (token == null || !token.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String tokenValue = token.substring(7);

        // 验证Token
        if (!jwtUtil.validateToken(tokenValue)) {
            return unauthorized(exchange);
        }

        // 解析用户信息
        Claims claims = jwtUtil.parseToken(tokenValue);
        Long userId = claims.get("userId", Long.class);

        // 传递用户信息到Header
        ServerHttpRequest newRequest = exchange.getRequest().mutate()
            .header("X-User-Id", String.valueOf(userId))
            .build();

        return chain.filter(exchange.mutate().request(newRequest).build());
    }
}
```

## 7. 分布式事务

### 7.1 Seata AT 模式

```java
@GlobalTransactional(rollbackFor = Exception.class)
public void createOrder(CreateOrderRequest request) {
    // 1. 创建订单
    Order order = orderService.createOrder(request);

    // 2. 扣减库存 (AT模式自动回滚)
    stockService.deductStock(order.getItems());

    // 3. 扣减优惠券
    couponService.useCoupon(request.getCouponId());

    // 4. 扣减用户积分
    userFeignClient.deductPoints(userId, points);

    // 5. 发送消息
    kafkaTemplate.send("order-create-topic", order.getOrderNo(), order);
}
```

## 8. 限流熔断

### 8.1 Sentinel 配置

```java
// 定义资源
@SentinelResource(value = "createOrder",
    blockHandler = "createOrderBlockHandler",
    fallback = "createOrderFallback")
public Order createOrder(CreateOrderRequest request) {
    // 业务逻辑
}

// 限流处理
public Order createOrderBlockHandler(CreateOrderRequest request,
    BlockException e) {
    throw new BusinessException("系统繁忙，请稍后重试");
}

// 熔断处理
public Order createOrderFallback(CreateOrderRequest request,
    Throwable e) {
    throw new BusinessException("服务暂时不可用，请稍后重试");
}
```

### 8.2 网关限流

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
      default-filters:
        - name: RequestRateLimiter
          args:
            redis-rate-limiter.replenishRate: 100
            redis-rate-limiter.burstCapacity: 200
```

## 9. AI 集成

### 9.1 LangChain4j 配置

```java
@Configuration
public class AiConfig {

    @Bean
    public ChatLanguageModel chatModel() {
        return AzureOpenAiChatModel.builder()
            .endpoint(System.getenv("AZURE_OPENAI_ENDPOINT"))
            .apiKey(System.getenv("AZURE_OPENAI_KEY"))
            .deploymentName("gpt-4")
            .temperature(0.7)
            .build();
    }

    @Bean
    public AiServices aiServices(ChatLanguageModel chatModel) {
        return AiServices.builder(Assistant.class)
            .chatLanguageModel(chatModel)
            .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
            .build();
    }
}
```

### 9.2 客服实现

```java
public interface Assistant {
    @SystemMessage("你是一个专业的婚纱顾问，帮助用户解答关于婚纱的问题。")
    String chat(String userMessage);
}

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final Assistant assistant;

    public String chat(Long userId, String message) {
        // 获取用户历史上下文
        String context = getUserContext(userId);
        String fullMessage = context + "\n用户: " + message;
        return assistant.chat(fullMessage);
    }
}
```

## 10. 数据库规范

### 10.1 索引设计

- 主键: BIGINT AUTO_INCREMENT
- 唯一索引: 用于业务唯一字段
- 普通索引: 用于查询条件字段
- 联合索引: 用于复合查询

### 10.2 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 表名 | 小写下划线 | user_addresses |
| 字段名 | 小写下划线 | created_at |
| 索引名 | idx_表名_字段 | idx_users_phone |
| 唯一索引 | uk_表名_字段 | uk_users_username |

### 10.3 SQL 规范

- 使用参数化查询
- 避免 SELECT *
- 合理使用分页
- 批量操作使用 batch
- 避免嵌套子查询
