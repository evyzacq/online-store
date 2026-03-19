# 婚纱商城后端详细设计文档

> 本文档为婚纱商城后端服务提供详细的架构设计和实现指南。

---

## 1. 技术栈概述

### 1.1 核心框架

| 服务 | 语言 | 框架 | 数据库 | 缓存 |
|------|------|------|--------|------|
| **API Gateway** | Go | Gin / Kratos | - | Redis |
| **用户服务** | Go | Gin / Kratos | MySQL | Redis |
| **商品服务** | Go | Gin / Kratos | MySQL | Redis |
| **订单服务** | Go | Gin / Kratos | MySQL | Redis |
| **支付服务** | Go | Gin | MySQL | Redis |
| **通知服务** | Go | Gin | MySQL | Redis |
| **文件服务** | Go | Gin | - | - |

### 1.2 中间件

| 组件 | 技术 | 用途 |
|------|------|------|
| **消息队列** | Kafka | 异步事件通知 |
| **注册中心** | Consul | 服务发现 |
| **配置中心** | Apollo | 动态配置 |
| **搜索服务** | Elasticsearch | 商品搜索 |
| **对象存储** | MinIO | 图片存储 |

---

## 2. 项目结构

### 2.1 整体目录结构

```
wedding-dress-ecommerce/
├── api/                          # API 定义 (protobuf)
│   ├── user/
│   │   └── user.proto
│   ├── product/
│   │   └── product.proto
│   ├── order/
│   │   └── order.proto
│   └── gateway/
│       └── gateway.proto
├── cmd/                          # 入口文件
│   ├── gateway/
│   ├── user-service/
│   ├── product-service/
│   ├── order-service/
│   └── payment-service/
├── configs/                      # 配置文件
│   ├── gateway.yaml
│   ├── user-service.yaml
│   └── ...
├── internal/                     # 内部包
│   ├── handler/                 # HTTP/gRPC Handler
│   ├── service/                 # 业务逻辑
│   ├── repository/              # 数据访问层
│   ├── model/                  # 数据模型
│   ├── middleware/              # 中间件
│   └── client/                 # 外部服务客户端
├── pkg/                         # 公共包
│   ├── utils/
│   ├── errors/
│   └── logger/
├── scripts/                     # 脚本
│   ├── proto-gen.sh
│   └── db-migrate.sh
├── go.mod
└── go.sum
```

### 2.2 各服务内部结构

```
user-service/
├── cmd/
│   └── main.go
├── internal/
│   ├── config/
│   │   └── config.go
│   ├── handler/
│   │   ├── user_handler.go
│   │   └── address_handler.go
│   ├── service/
│   │   └── user_service.go
│   ├── repository/
│   │   ├── user_repo.go
│   │   └── address_repo.go
│   ├── model/
│   │   ├── user.go
│   │   └── address.go
│   └── middleware/
│       ├── auth.go
│       └── logging.go
├── api/
│   └── user/v1/
│       └── user.proto
├── generated/                   # 生成的代码
│   └── user/v1/
├── go.mod
└── Dockerfile
```

---

## 3. 数据模型

### 3.1 用户服务 (User Service)

#### 用户表 (users)

```sql
CREATE TABLE `users` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
  `phone` VARCHAR(20) UNIQUE COMMENT '手机号',
  `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(500) COMMENT '头像URL',
  `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
  `birthday` DATE COMMENT '生日',
  `points` INT DEFAULT 0 COMMENT '积分',
  `level` TINYINT DEFAULT 1 COMMENT '会员等级',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  `last_login_at` DATETIME COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` DATETIME DEFAULT NULL,
  INDEX `idx_phone` (`phone`),
  INDEX `idx_email` (`email`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

#### 地址表 (user_addresses)

```sql
CREATE TABLE `user_addresses` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `province` VARCHAR(50) NOT NULL COMMENT '省份',
  `city` VARCHAR(50) NOT NULL COMMENT '城市',
  `district` VARCHAR(50) NOT NULL COMMENT '区县',
  `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `postal_code` VARCHAR(10) COMMENT '邮政编码',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认: 0-否, 1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_default` (`user_id`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';
```

### 3.2 商品服务 (Product Service)

#### 商品分类表 (categories)

```sql
CREATE TABLE `categories` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT UNSIGNED DEFAULT 0 COMMENT '父分类ID',
  `level` TINYINT DEFAULT 1 COMMENT '层级',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `icon` VARCHAR(255) COMMENT '图标',
  `image` VARCHAR(500) COMMENT '分类图片',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_parent` (`parent_id`),
  INDEX `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';
```

#### 商品表 (products)

```sql
CREATE TABLE `products` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `category_id` BIGINT UNSIGNED NOT NULL COMMENT '分类ID',
  `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `subtitle` VARCHAR(500) COMMENT '副标题',
  `description` TEXT COMMENT '商品描述',
  `price` DECIMAL(10,2) NOT NULL COMMENT '售价',
  `original_price` DECIMAL(10,2) COMMENT '原价',
  `cost_price` DECIMAL(10,2) COMMENT '成本价',
  `stock` INT DEFAULT 0 COMMENT '库存',
  `reserved_stock` INT DEFAULT 0 COMMENT '预扣库存',
  `sales_count` INT DEFAULT 0 COMMENT '销量',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `images` JSON COMMENT '图片列表',
  `skus` JSON COMMENT 'SKU列表',
  `specs` JSON COMMENT '规格参数',
  `story` TEXT COMMENT '品牌故事',
  `status` TINYINT DEFAULT 0 COMMENT '状态: 0-下架, 1-上架, 2-售罄',
  `is_recommended` TINYINT DEFAULT 0 COMMENT '是否推荐',
  `weight` DECIMAL(8,2) COMMENT '重量(kg)',
  `freight_template_id` BIGINT UNSIGNED COMMENT '运费模板ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` DATETIME DEFAULT NULL,
  INDEX `idx_category` (`category_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_price` (`price`),
  INDEX `idx_sales` (`sales_count` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';
```

#### 商品评价表 (product_reviews)

```sql
CREATE TABLE `product_reviews` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
  `order_item_id` BIGINT UNSIGNED NOT NULL COMMENT '订单项ID',
  `rating` TINYINT NOT NULL COMMENT '评分 1-5',
  `content` TEXT COMMENT '评价内容',
  `images` JSON COMMENT '评价图片',
  `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名',
  `reply_content` TEXT COMMENT '商家回复',
  `reply_at` DATETIME COMMENT '商家回复时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-隐藏, 1-显示',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_product` (`product_id`),
  INDEX `idx_user` (`user_id`),
  INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';
```

### 3.3 订单服务 (Order Service)

#### 购物车表 (shopping_cart)

```sql
CREATE TABLE `shopping_cart` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  `sku_id` BIGINT UNSIGNED COMMENT 'SKU ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `selected` TINYINT DEFAULT 1 COMMENT '是否选中: 0-否, 1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_user_product_sku` (`user_id`, `product_id`, `sku_id`),
  INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';
```

#### 订单主表 (orders)

```sql
CREATE TABLE `orders` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `order_type` TINYINT DEFAULT 1 COMMENT '订单类型: 1-普通订单',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '商品总金额',
  `freight_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
  `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  `coupon_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠券抵扣',
  `points_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '积分抵扣',
  `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `pay_method` VARCHAR(20) COMMENT '支付方式: wechat/alipay/card',
  `pay_time` DATETIME COMMENT '支付时间',
  `pay_transaction_id` VARCHAR(64) COMMENT '支付流水号',
  `status` TINYINT DEFAULT 1 COMMENT '订单状态',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `receiver_province` VARCHAR(50) NOT NULL COMMENT '省份',
  `receiver_city` VARCHAR(50) NOT NULL COMMENT '城市',
  `receiver_district` VARCHAR(50) NOT NULL COMMENT '区县',
  `receiver_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `receiver_postal_code` VARCHAR(10) COMMENT '邮政编码',
  `buyer_message` VARCHAR(500) COMMENT '买家留言',
  `ship_time` DATETIME COMMENT '发货时间',
  `receive_time` DATETIME COMMENT '收货时间',
  `cancel_time` DATETIME COMMENT '取消时间',
  `cancel_reason` VARCHAR(255) COMMENT '取消原因',
  `finish_time` DATETIME COMMENT '完成时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted_at` DATETIME DEFAULT NULL,
  INDEX `idx_user` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_pay_time` (`pay_time`),
  INDEX `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
```

#### 订单项表 (order_items)

```sql
CREATE TABLE `order_items` (
  `id` BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单ID',
  `product_id` BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  `sku_id` BIGINT UNSIGNED COMMENT 'SKU ID',
  `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `product_image` VARCHAR(500) NOT NULL COMMENT '商品图片',
  `sku_desc` VARCHAR(255) COMMENT 'SKU描述',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
  `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  `is_commented` TINYINT DEFAULT 0 COMMENT '是否已评价',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_order` (`order_id`),
  INDEX `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';
```

#### 订单状态流转

```
1. 待付款 (pending)        → 2. 已取消 (cancelled) / 2. 已付款 (paid)
3. 已付款 (paid)           → 3. 已退款 (refunded)
4. 已发货 (shipped)        → 4. 已收货 (received) / 4. 退货中 (returning)
5. 已收货 (received)       → 5. 已完成 (completed)
6. 已完成 (completed)      → 6. 售后中 (after_sale)
```

---

## 4. API 设计

### 4.1 用户服务 API

#### 认证模块

```protobuf
// 用户注册
rpc Register(RegisterRequest) returns (RegisterResponse);

message RegisterRequest {
  string username = 1;
  string password = 2;
  string phone = 3;
  string email = 4;
  string verify_code = 5;
}

message RegisterResponse {
  int64 user_id = 1;
  string access_token = 2;
  string refresh_token = 3;
}

// 用户登录
rpc Login(LoginRequest) returns (LoginResponse);

message LoginRequest {
  string account = 1;      // 手机号/邮箱/用户名
  string password = 2;
}

message LoginResponse {
  int64 user_id = 1;
  string username = 2;
  string avatar = 3;
  string access_token = 4;
  string refresh_token = 5;
  int32 expires_in = 6;    // token有效期(秒)
}

// 刷新Token
rpc RefreshToken(RefreshTokenRequest) returns (RefreshTokenResponse);

message RefreshTokenRequest {
  string refresh_token = 1;
}

// 获取用户信息
rpc GetUserInfo(GetUserInfoRequest) returns (GetUserInfoResponse);

message GetUserInfoRequest {
  int64 user_id = 1;
}

message GetUserInfoResponse {
  User user = 1;
}

message User {
  int64 user_id = 1;
  string username = 2;
  string nickname = 3;
  string avatar = 4;
  string phone = 5;
  string email = 6;
  int32 points = 7;
  int32 level = 8;
}
```

#### 地址管理

```protobuf
// 获取地址列表
rpc GetAddresses(GetAddressesRequest) returns (GetAddressesResponse);

message GetAddressesRequest {
  int64 user_id = 1;
}

message GetAddressesResponse {
  repeated Address addresses = 1;
}

message Address {
  int64 id = 1;
  string receiver_name = 2;
  string phone = 3;
  string province = 4;
  string city = 5;
  string district = 6;
  string detail_address = 7;
  string postal_code = 8;
  bool is_default = 9;
}

// 添加地址
rpc AddAddress(AddAddressRequest) returns (AddAddressResponse);

// 更新地址
rpc UpdateAddress(UpdateAddressRequest) returns (UpdateAddressResponse);

// 删除地址
rpc DeleteAddress(DeleteAddressRequest) returns (DeleteAddressResponse);

// 设置默认地址
rpc SetDefaultAddress(SetDefaultAddressRequest) returns (SetDefaultAddressResponse);
```

### 4.2 商品服务 API

```protobuf
// 获取商品列表
rpc GetProducts(GetProductsRequest) returns (GetProductsResponse);

message GetProductsRequest {
  int32 page = 1;
  int32 page_size = 2;
  int64 category_id = 3;
  string sort_by = 4;           // sales_count / price / created_at
  string sort_order = 5;         // asc / desc
  int32 min_price = 6;
  int32 max_price = 7;
  string keyword = 8;
  bool is_recommended = 9;
}

message GetProductsResponse {
  repeated Product list = 1;
  int32 total = 2;
  int32 page = 3;
  int32 page_size = 4;
}

message Product {
  int64 id = 1;
  string name = 2;
  string subtitle = 3;
  int64 category_id = 4;
  string category_name = 5;
  double price = 6;
  double original_price = 7;
  int32 stock = 8;
  int32 sales_count = 9;
  string main_image = 10;
  repeated string images = 11;
  bool is_recommended = 12;
}

// 获取商品详情
rpc GetProduct(GetProductRequest) returns (GetProductResponse);

message GetProductRequest {
  int64 product_id = 1;
}

message GetProductResponse {
  ProductDetail product = 1;
}

message ProductDetail {
  int64 id = 1;
  string name = 2;
  string subtitle = 3;
  string description = 4;
  int64 category_id = 5;
  string category_name = 6;
  double price = 7;
  double original_price = 8;
  int32 stock = 9;
  int32 sales_count = 10;
  repeated string images = 11;
  repeated SKU skus = 12;
  map<string, string> specs = 13;
  string story = 14;
  repeated Review reviews = 15;
  repeated Product related_products = 16;
}

message SKU {
  int64 id = 1;
  string desc = 2;
  int32 stock = 3;
  double price = 4;
}

message Review {
  int64 id = 1;
  int64 user_id = 2;
  string user_name = 3;
  string user_avatar = 4;
  int32 rating = 5;
  string content = 6;
  repeated string images = 7;
  string created_at = 8;
  string reply = 9;
}

// 获取分类列表
rpc GetCategories(GetCategoriesRequest) returns (GetCategoriesResponse);

message GetCategoriesRequest {
  int64 parent_id = 1;
}

message GetCategoriesResponse {
  repeated Category list = 1;
}

message Category {
  int64 id = 1;
  string name = 2;
  int64 parent_id = 3;
  string image = 4;
  repeated Category children = 5;
}

// 搜索商品
rpc SearchProducts(SearchProductsRequest) returns (SearchProductsResponse);

message SearchProductsRequest {
  string keyword = 1;
  int32 page = 2;
  int32 page_size = 3;
}
```

### 4.3 订单服务 API

```protobuf
// 获取购物车
rpc GetCart(GetCartRequest) returns (GetCartResponse);

message GetCartRequest {
  int64 user_id = 1;
}

message GetCartResponse {
  repeated CartItem items = 1;
  double total_amount = 2;
}

message CartItem {
  int64 id = 1;
  int64 product_id = 2;
  string product_name = 3;
  string product_image = 4;
  int64 sku_id = 5;
  string sku_desc = 6;
  double price = 7;
  int32 quantity = 8;
  int32 stock = 9;
  bool selected = 10;
}

// 添加到购物车
rpc AddToCart(AddToCartRequest) returns (AddToCartResponse);

message AddToCartRequest {
  int64 user_id = 1;
  int64 product_id = 2;
  int64 sku_id = 3;
  int32 quantity = 4;
}

// 更新购物车数量
rpc UpdateCartItem(UpdateCartItemRequest) returns (UpdateCartItemResponse);

message UpdateCartItemRequest {
  int64 cart_id = 1;
  int64 user_id = 2;
  int32 quantity = 3;
}

// 删除购物车项
rpc RemoveFromCart(RemoveFromCartRequest) returns (RemoveFromCartResponse);

message RemoveFromCartRequest {
  int64 user_id = 1;
  repeated int64 cart_ids = 2;
}

// 创建订单
rpc CreateOrder(CreateOrderRequest) returns (CreateOrderResponse);

message CreateOrderRequest {
  int64 user_id = 1;
  repeated OrderItem items = 2;
  int64 address_id = 3;
  string pay_method = 4;
  string buyer_message = 5;
  string coupon_code = 6;
}

message OrderItem {
  int64 product_id = 1;
  int64 sku_id = 2;
  int32 quantity = 3;
}

message CreateOrderResponse {
  int64 order_id = 1;
  string order_no = 2;
  double pay_amount = 3;
  string pay_url = 4;           // 支付链接
}

// 获取订单列表
rpc GetOrders(GetOrdersRequest) returns (GetOrdersResponse);

message GetOrdersRequest {
  int64 user_id = 1;
  int32 page = 2;
  int32 page_size = 3;
  int32 status = 4;             // 订单状态筛选
}

message GetOrdersResponse {
  repeated OrderSummary list = 1;
  int32 total = 2;
}

message OrderSummary {
  int64 order_id = 1;
  string order_no = 2;
  int32 status = 3;
  string status_name = 4;
  double pay_amount = 5;
  int32 item_count = 6;
  string created_at = 7;
  repeated OrderItemSimple items = 8;
}

message OrderItemSimple {
  int64 product_id = 1;
  string product_name = 2;
  string product_image = 3;
}

// 获取订单详情
rpc GetOrderDetail(GetOrderDetailRequest) returns (GetOrderDetailResponse);

message GetOrderDetailRequest {
  int64 user_id = 1;
  int64 order_id = 2;
}

message GetOrderDetailResponse {
  OrderDetail order = 1;
}

message OrderDetail {
  int64 order_id = 1;
  string order_no = 2;
  int32 status = 3;
  string status_name = 4;
  double total_amount = 5;
  double freight_amount = 6;
  double discount_amount = 7;
  double pay_amount = 8;
  string pay_method = 9;
  string pay_time = 10;
  Address address = 11;
  repeated OrderItemDetail items = 12;
  string ship_time = 13;
  string express_company = 14;
  string express_no = 15;
}

message OrderItemDetail {
  int64 product_id = 1;
  int64 sku_id = 2;
  string product_name = 3;
  string product_image = 4;
  string sku_desc = 5;
  double price = 6;
  int32 quantity = 7;
  double subtotal = 8;
  bool is_commented = 9;
}

// 取消订单
rpc CancelOrder(CancelOrderRequest) returns (CancelOrderResponse);

message CancelOrderRequest {
  int64 user_id = 1;
  int64 order_id = 2;
  string reason = 3;
}

// 确认收货
rpc ConfirmReceive(ConfirmReceiveRequest) returns (ConfirmReceiveResponse);

message ConfirmReceiveRequest {
  int64 user_id = 1;
  int64 order_id = 2;
}
```

### 4.4 支付服务 API

```protobuf
// 获取支付信息
rpc GetPaymentInfo(GetPaymentInfoRequest) returns (GetPaymentInfoResponse);

message GetPaymentInfoRequest {
  int64 order_id = 1;
  string pay_method = 2;
}

message GetPaymentInfoResponse {
  string pay_url = 1;           // 第三方支付链接
  string qr_code = 2;           // 二维码(用于扫码支付)
  int64 expire_time = 3;        // 过期时间
}

// 支付回调
rpc PaymentCallback(PaymentCallbackRequest) returns (PaymentCallbackResponse);

message PaymentCallbackRequest {
  string pay_method = 1;
  string transaction_id = 2;
  string order_no = 3;
  double amount = 4;
  string status = 5;
  string raw_data = 6;          // 原始回调数据
}

message PaymentCallbackResponse {
  bool success = 1;
  string message = 2;
}

// 查询支付状态
rpc QueryPaymentStatus(QueryPaymentStatusRequest) returns (QueryPaymentStatusResponse);

message QueryPaymentStatusRequest {
  string order_no = 1;
}

message QueryPaymentStatusResponse {
  string status = 1;            // pending / success / failed
  double amount = 2;
  string transaction_id = 3;
  string pay_time = 4;
}

// 申请退款
rpc ApplyRefund(ApplyRefundRequest) returns (ApplyRefundResponse);

message ApplyRefundRequest {
  int64 user_id = 1;
  int64 order_id = 2;
  string reason = 3;
  double refund_amount = 4;
}

message ApplyRefundResponse {
  bool success = 1;
  string refund_no = 2;
}
```

---

## 5. 服务间通信

### 5.1 gRPC 服务定义

#### 用户服务 (内部接口)

```protobuf
service UserInternalService {
  rpc GetUser(GetUserRequest) returns (GetUserResponse);
  rpc ValidateUser(ValidateUserRequest) returns (ValidateUserResponse);
  rpc DeductPoints(DeductPointsRequest) returns (DeductPointsResponse);
  rpc AddPoints(AddPointsRequest) returns (AddPointsResponse);
}

message GetUserRequest {
  int64 user_id = 1;
}

message GetUserResponse {
  int64 user_id = 1;
  string username = 2;
  int32 points = 3;
  int32 level = 4;
  bool status = 5;
}

message ValidateUserRequest {
  int64 user_id = 1;
}

message ValidateUserResponse {
  bool valid = 1;
  string message = 2;
}

message DeductPointsRequest {
  int64 user_id = 1;
  int32 points = 2;
  string order_no = 3;
}

message DeductPointsResponse {
  bool success = 1;
  int32 remaining_points = 2;
}
```

#### 商品服务 (内部接口)

```protobuf
service ProductInternalService {
  rpc GetProducts(GetProductsInternalRequest) returns (GetProductsInternalResponse);
  rpc CheckStock(CheckStockRequest) returns (CheckStockResponse);
  rpc ReserveStock(ReserveStockRequest) returns (ReserveStockResponse);
  rpc ConfirmStockDeduct(ConfirmStockDeductRequest) returns (ConfirmStockDeductResponse);
  rpc RestoreStock(RestoreStockRequest) returns (RestoreStockResponse);
}

message GetProductsInternalRequest {
  repeated int64 product_ids = 1;
}

message GetProductsInternalResponse {
  repeated ProductInfo products = 1;
}

message ProductInfo {
  int64 product_id = 1;
  string name = 2;
  double price = 3;
  int32 stock = 4;
  string image = 5;
}

message CheckStockRequest {
  int64 product_id = 1;
  int32 quantity = 2;
}

message CheckStockResponse {
  bool sufficient = 1;
  int32 available_stock = 2;
}

message ReserveStockRequest {
  string order_no = 1;
  repeated StockItem items = 2;
}

message StockItem {
  int64 product_id = 1;
  int32 quantity = 2;
}

message ReserveStockResponse {
  bool success = 1;
  string message = 2;
}

message ConfirmStockDeductRequest {
  string order_no = 1;
}

message ConfirmStockDeductResponse {
  bool success = 1;
}

message RestoreStockRequest {
  string order_no = 1;
  repeated StockItem items = 2;
}
```

### 5.2 消息队列 Topic

| Topic | 消息格式 | 生产者 | 消费者 |
|-------|----------|--------|--------|
| `order.created` | OrderCreatedEvent | order-service | product-service, notification-service |
| `order.paid` | OrderPaidEvent | order-service | product-service, user-service, notification-service |
| `order.cancelled` | OrderCancelledEvent | order-service | product-service, notification-service |
| `order.completed` | OrderCompletedEvent | order-service | user-service, notification-service |
| `stock.reserved` | StockReservedEvent | order-service | stock-service |
| `stock.deducted` | StockDeductedEvent | stock-service | - |
| `points.changed` | PointsChangedEvent | user-service | order-service |
| `notification.email` | EmailNotificationEvent | * | notification-service |
| `notification.sms` | SmsNotificationEvent | * | notification-service |

### 5.3 消息格式定义

```json
// OrderCreatedEvent
{
  "event_id": "uuid-xxx",
  "event_type": "order.created",
  "timestamp": "2026-03-18T10:30:00Z",
  "data": {
    "order_id": 10001,
    "order_no": "ORD20260318001",
    "user_id": 1001,
    "items": [
      {"product_id": 2001, "quantity": 1, "price": 18800}
    ],
    "total_amount": 18800
  }
}

// OrderPaidEvent
{
  "event_id": "uuid-yyy",
  "event_type": "order.paid",
  "timestamp": "2026-03-18T10:35:00Z",
  "data": {
    "order_id": 10001,
    "order_no": "ORD20260318001",
    "user_id": 1001,
    "pay_method": "wechat",
    "pay_amount": 17800
  }
}
```

---

## 6. 核心业务流程

### 6.1 订单创建流程

```
1. 用户端请求 POST /api/v1/orders
         │
         ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. 订单服务: 验证请求参数                                    │
├─────────────────────────────────────────────────────────────┤
│ 3. gRPC → 用户服务: 验证用户有效性                          │
│    rpc ValidateUser(user_id)                                │
├─────────────────────────────────────────────────────────────┤
│ 4. gRPC → 商品服务: 并行查询商品和库存                       │
│    rpc GetProductsInternal([product_ids])                   │
│    rpc CheckStock(product_id, quantity)                     │
│    ← 返回: 商品详情列表、库存是否充足                         │
├─────────────────────────────────────────────────────────────┤
│ 5. 验证库存: 如果库存不足 → 返回错误                          │
├─────────────────────────────────────────────────────────────┤
│ 6. 计算价格: 商品总价 + 运费 - 优惠 - 积分抵扣               │
├─────────────────────────────────────────────────────────────┤
│ 7. 创建订单: 本地事务                                        │
│    INSERT orders (...)                                      │
│    INSERT order_items (...)                                  │
├─────────────────────────────────────────────────────────────┤
│ 8. MQ → 商品服务: 预扣库存                                  │
│    topic: stock.reserved                                    │
│    { order_no, items }                                     │
├─────────────────────────────────────────────────────────────┤
│ 9. 返回: order_id, order_no, pay_url                        │
└─────────────────────────────────────────────────────────────┘
```

### 6.2 支付成功流程

```
支付网关回调 POST /api/v1/payment/callback
         │
         ▼
┌─────────────────────────────────────────────────────────────┐
│ 1. 验证签名: 验证回调数据的真实性                            │
├─────────────────────────────────────────────────────────────┤
│ 2. 查询订单: 根据 order_no 查询订单                          │
├─────────────────────────────────────────────────────────────┤
│ 3. 验证金额: 验证回调金额与订单金额一致                      │
├─────────────────────────────────────────────────────────────┤
│ 4. 更新订单状态: 本地事务                                   │
│    UPDATE orders SET status='paid', pay_time=NOW()         │
├─────────────────────────────────────────────────────────────┤
│ 5. MQ → 各服务: 发布支付成功事件                            │
│    topic: order.paid                                       │
├─────────────────────────────────────────────────────────────┤
│    各消费者并发处理:                                        │
│    ├── 商品服务: 确认扣减库存                               │
│    ├── 用户服务: 增加用户积分                               │
│    ├── 通知服务: 发送支付成功通知                           │
│    └── 物流服务: 创建物流订单                               │
├─────────────────────────────────────────────────────────────┤
│ 6. 返回: success                                            │
└─────────────────────────────────────────────────────────────┘
```

### 6.3 库存扣减流程 (乐观锁方案)

```sql
-- 预扣库存
UPDATE products
SET reserved_stock = reserved_stock + ?,
    stock = stock - ?
WHERE id = ? AND stock >= ?;

-- 确认扣减 (支付成功后)
UPDATE products
SET reserved_stock = reserved_stock - ?,
    sales_count = sales_count + ?
WHERE id = ?;

-- 释放库存 (订单取消或退款)
UPDATE products
SET reserved_stock = reserved_stock - ?,
    stock = stock + ?
WHERE id = ?;
```

---

## 7. 安全设计

### 7.1 JWT 认证

```go
// Token 结构
type TokenClaims struct {
  UserID   int64  `json:"user_id"`
  Username string `json:"username"`
  Role     string `json:"role"`
  jwt.RegisteredClaims
}

// 签发 Token
func GenerateToken(userID int64, username string) (string, error) {
  expiresAt := time.Now().Add(2 * time.Hour)
  claims := TokenClaims{
    UserID:   userID,
    Username: username,
    Role:     "user",
    RegisteredClaims: jwt.RegisteredClaims{
      ExpiresAt: jwt.NewNumericDate(expiresAt),
      IssuedAt:  jwt.NewNumericDate(time.Now()),
      NotBefore: jwt.NewNumericDate(time.Now()),
      Issuer:    "wedding-dress-ecommerce",
    },
  }

  token := jwt.NewWithClaims(jwt.SigningMethodHS256, claims)
  return token.SignedString([]byte(os.Getenv("JWT_SECRET")))
}
```

### 7.2 签名验证

```go
// 支付回调签名验证
func VerifyPaymentSignature(data string, signature string, secret string) bool {
  mac := hmac.New(sha256.New, []byte(secret))
  mac.Write([]byte(data))
  expected := hex.EncodeToString(mac.Sum(nil))
  return hmac.Equal([]byte(signature), []byte(expected))
}
```

### 7.3 限流

```go
// 基于 Token Bucket 的限流
func RateLimitMiddleware(limit int, window time.Duration) gin.HandlerFunc {
  bucket := make(map[string]*rate.Limiter)
  mu := sync.Mutex{}

  return func(c *gin.Context) {
    key := c.ClientIP()

    mu.Lock()
    if bucket[key] == nil {
      bucket[key] = rate.NewLimiter(rate.Every(window), limit)
    }
    limiter := bucket[key]
    mu.Unlock()

    if !limiter.Allow() {
      c.JSON(429, gin.H{"error": "请求过于频繁"})
      c.Abort()
      return
    }

    c.Next()
  }
}
```

---

## 8. 错误处理

### 8.1 错误码定义

| 错误码 | 名称 | 说明 |
|--------|------|------|
| 10001 | INVALID_PARAMETER | 参数错误 |
| 10002 | MISSING_PARAMETER | 缺少参数 |
| 20001 | USER_NOT_FOUND | 用户不存在 |
| 20002 | USER_DISABLED | 用户已被禁用 |
| 20003 | INVALID_PASSWORD | 密码错误 |
| 20004 | TOKEN_EXPIRED | Token 已过期 |
| 20005 | TOKEN_INVALID | Token 无效 |
| 30001 | PRODUCT_NOT_FOUND | 商品不存在 |
| 30002 | PRODUCT_OFFLINE | 商品已下架 |
| 30003 | STOCK_NOT_ENOUGH | 库存不足 |
| 40001 | ORDER_NOT_FOUND | 订单不存在 |
| 40002 | ORDER_CANNOT_CANCEL | 订单无法取消 |
| 40003 | ORDER_ALREADY_PAID | 订单已支付 |
| 50001 | PAYMENT_FAILED | 支付失败 |
| 50002 | PAYMENT_TIMEOUT | 支付超时 |
| 50003 | REFUND_FAILED | 退款失败 |

### 8.2 错误响应格式

```json
{
  "code": 30003,
  "message": "库存不足",
  "data": null,
  "request_id": "req-uuid-xxx"
}
```

---

## 9. 配置示例

### 9.1 用户服务配置

```yaml
# configs/user-service.yaml
server:
  port: 8081
  mode: release                    # gin 模式

database:
  host: 127.0.0.1
  port: 3306
  username: root
  password: password
  name: wedding_user
  max_open_conns: 100
  max_idle_conns: 10
  conn_max_lifetime: 3600

redis:
  host: 127.0.0.1
  port: 6379
  password: ""
  db: 0
  pool_size: 100

jwt:
  secret: your-jwt-secret-key
  expire_hours: 2
  refresh_expire_days: 7

consul:
  address: 127.0.0.1:8500
  service_name: user-service
  service_port: 8081

log:
  level: info
  format: json
  output: stdout
```

---

## 10. 数据库迁移

### 10.1 迁移脚本命名

```
migrations/
├── 20260318_001_create_users_table.up.sql
├── 20260318_001_create_users_table.down.sql
├── 20260318_002_create_addresses_table.up.sql
├── 20260318_002_create_addresses_table.down.sql
├── 20260318_003_create_products_table.up.sql
└── 20260318_003_create_products_table.down.sql
```

### 10.2 迁移工具

使用 `golang-migrate` 或 `goose` 进行数据库迁移。

---

*文档版本: v1.0*
*最后更新: 2026-03-18*
