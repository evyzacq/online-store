# 婚纱商城前端详细设计

## 1. 技术栈

| 类别 | 技术选型 | 版本 |
|------|---------|------|
| 框架 | React | 18.2+ |
| 语言 | TypeScript | 5.3+ |
| 构建 | Vite | 5.0+ |
| 路由 | React Router | 6.20+ |
| 状态管理 | Zustand | 4.4+ |
| 数据获取 | TanStack Query + Axios | 5.12+ |
| UI库 | Ant Design | 5.12+ |
| 国际化 | i18next | 23.7+ |
| 动画 | Framer Motion | 10.16+ |
| 样式 | SCSS + CSS Variables | - |

## 2. 项目结构

```
frontend/
├── src/
│   ├── api/                    # API 请求封装
│   │   ├── client.ts          # Axios 实例
│   │   ├── auth.ts            # 认证相关 API
│   │   ├── product.ts         # 商品相关 API
│   │   ├── order.ts           # 订单相关 API
│   │   └── payment.ts         # 支付相关 API
│   │
│   ├── components/             # 通用组件
│   │   ├── common/            # 通用组件
│   │   │   ├── Header.tsx
│   │   │   ├── Footer.tsx
│   │   │   ├── Loading.tsx
│   │   │   └── ErrorBoundary.tsx
│   │   │
│   │   ├── product/           # 商品相关组件
│   │   │   ├── ProductCard.tsx
│   │   │   ├── ProductGallery.tsx
│   │   │   ├── SizeSelector.tsx
│   │   │   └── ColorSelector.tsx
│   │   │
│   │   ├── cart/              # 购物车组件
│   │   │   ├── CartItem.tsx
│   │   │   └── CartSummary.tsx
│   │   │
│   │   └── checkout/         # 结账组件
│   │       ├── AddressForm.tsx
│   │       └── PaymentForm.tsx
│   │
│   ├── pages/                 # 页面组件
│   │   ├── Home.tsx
│   │   ├── ProductList.tsx
│   │   ├── ProductDetail.tsx
│   │   ├── Cart.tsx
│   │   ├── Checkout.tsx
│   │   ├── OrderConfirm.tsx
│   │   ├── Login.tsx
│   │   ├── Register.tsx
│   │   ├── UserCenter.tsx
│   │   ├── OrderList.tsx
│   │   └── OrderDetail.tsx
│   │
│   ├── hooks/                 # 自定义 Hooks
│   │   ├── useAuth.ts
│   │   ├── useCart.ts
│   │   ├── useProduct.ts
│   │   └── useOrder.ts
│   │
│   ├── store/                # Zustand 状态管理
│   │   ├── authStore.ts       # 认证状态
│   │   ├── cartStore.ts       # 购物车状态
│   │   └── appStore.ts        # 应用状态
│   │
│   ├── utils/                 # 工具函数
│   │   ├── format.ts          # 格式化工具
│   │   ├── storage.ts         # 本地存储
│   │   └── validation.ts      # 表单验证
│   │
│   ├── types/                 # TypeScript 类型定义
│   │   ├── user.ts
│   │   ├── product.ts
│   │   ├── order.ts
│   │   └── api.ts
│   │
│   ├── locales/               # 国际化语言包
│   │   ├── en.json
│   │   ├── zh-CN.json
│   │   └── zh-TW.json
│   │
│   ├── styles/                # 样式文件
│   │   ├── _variables.scss    # 变量定义
│   │   ├── _mixins.scss       # 混合宏
│   │   └── global.scss        # 全局样式
│   │
│   ├── App.tsx               # 应用入口
│   ├── main.tsx               # 入口文件
│   └── index.css              # 全局 CSS
│
├── public/
│   └── images/                # 静态图片
│
├── package.json
├── tsconfig.json
├── vite.config.ts
└── .env
```

## 3. 主题设计

### 3.1 色彩系统 (香槟金主题)

```scss
// 主色调 - 香槟金
$primary-color: #C9A96E;
$primary-light: #E8D5B5;
$primary-dark: #A68B5B;

// 辅助色
$secondary-color: #8B7355;
$accent-color: #D4AF37;

// 中性色
$text-primary: #2C2C2C;
$text-secondary: #666666;
$text-light: #999999;
$border-color: #E5E5E5;
$bg-light: #FAFAFA;
$bg-white: #FFFFFF;

// 状态色
$success: #52C41A;
$warning: #FAAD14;
$error: #FF4D4F;
$info: #1890FF;
```

### 3.2 字体系统

```scss
// 字体
$font-family: 'Playfair Display', 'Noto Serif SC', serif;
$font-family-body: 'Inter', 'Noto Sans SC', sans-serif;

// 字号
$font-size-xs: 12px;
$font-size-sm: 14px;
$font-size-base: 16px;
$font-size-lg: 18px;
$font-size-xl: 20px;
$font-size-2xl: 24px;
$font-size-3xl: 30px;
$font-size-4xl: 36px;
```

## 4. 页面设计

### 4.1 首页 (Home)

```
┌─────────────────────────────────────────────────────────────────┐
│                        Header (Logo + Nav + Auth)               │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐  │
│   │                    Hero Banner Carousel                   │  │
│   │            (全屏婚纱大片 + 品牌标语)                     │  │
│   └─────────────────────────────────────────────────────────┘  │
│                                                                 │
│   ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐ │
│   │  精选推荐   │ │   品牌专区  │ │   风格分类  │ │   配饰搭配  │ │
│   └────────────┘ └────────────┘ └────────────┘ └────────────┘ │
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐  │
│   │                     热门商品 Grid                         │  │
│   │   ┌─────┐  ┌─────┐  ┌─────┐  ┌─────┐                   │  │
│   │   │     │  │     │  │     │  │     │                   │  │
│   │   │ IMG │  │ IMG │  │ IMG │  │ IMG │                   │  │
│   │   │     │  │     │  │     │  │     │                   │  │
│   │   └─────┘  └─────┘  └─────┘  └─────┘                   │  │
│   └─────────────────────────────────────────────────────────┘  │
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐  │
│   │                    AI 智能推荐区                         │  │
│   │              "告诉 AI 你想要的婚纱样式"                   │  │
│   └─────────────────────────────────────────────────────────┘  │
│                                                                 │
├─────────────────────────────────────────────────────────────────┤
│                          Footer                                 │
└─────────────────────────────────────────────────────────────────┘
```

### 4.2 商品详情页 (ProductDetail)

```
┌─────────────────────────────────────────────────────────────────┐
│                           Header                                 │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│   ┌───────────────────────────┐  ┌───────────────────────────┐  │
│   │                           │  │  婚纱名称                 │  │
│   │                           │  │  ¥ 12,800                 │  │
│   │     Product Gallery       │  │                           │  │
│   │     (主图 + 缩略图)        │  │  颜色: [香槟金] [纯白]    │  │
│   │                           │  │                           │  │
│   │                           │  │  尺码: [S] [M] [L] [XL]   │  │
│   │                           │  │                           │  │
│   │                           │  │  数量: [-] [1] [+]        │  │
│   │                           │  │                           │  │
│   │                           │  │  [加入购物车] [立即购买]   │  │
│   └───────────────────────────┘  └───────────────────────────┘  │
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐  │
│   │  [商品详情] [尺码指南] [评价 (128)] [推荐搭配]          │  │
│   ├─────────────────────────────────────────────────────────┤  │
│   │                                                          │  │
│   │                   商品详细描述图文                        │  │
│   │                                                          │  │
│   └─────────────────────────────────────────────────────────┘  │
│                                                                 │
├─────────────────────────────────────────────────────────────────┤
│                           Footer                                 │
└─────────────────────────────────────────────────────────────────┘
```

## 5. 组件规范

### 5.1 ProductCard 组件

```tsx
interface ProductCardProps {
  id: number;
  name: string;
  price: number;
  image: string;
  images?: string[];
  category?: string;
  onAddToCart?: (id: number) => void;
  onClick?: (id: number) => void;
}

// 设计要点:
// - 图片比例 3:4 (婚纱展示最佳比例)
// - Hover 显示第二张图片
// - 右下角收藏按钮
// - 底部渐变遮罩显示价格
```

### 5.2 ProductGallery 组件

```tsx
interface ProductGalleryProps {
  images: string[];
  thumbnails: string[];
  onImageClick?: (index: number) => void;
}

// 设计要点:
// - 主图 60% 宽度
// - 缩略图横向排列
// - 点击缩略图切换主图
// - 支持手势滑动
// - 图片放大镜效果
```

### 5.3 CartItem 组件

```tsx
interface CartItemProps {
  id: number;
  productId: number;
  name: string;
  price: number;
  image: string;
  sku: string;
  quantity: number;
  onQuantityChange: (id: number, quantity: number) => void;
  onRemove: (id: number) => void;
  onSelect: (id: number, selected: boolean) => void;
}
```

## 6. API 规范

### 6.1 API Client

```typescript
// client.ts
import axios from 'axios';
import { useAuthStore } from '@/store/authStore';

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 30000,
});

client.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

client.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    if (error.response?.status === 401) {
      const refreshToken = useAuthStore.getState().refreshToken;
      if (refreshToken) {
        try {
          const res = await authApi.refresh(refreshToken);
          useAuthStore.getState().setTokens(res.data);
          error.config.headers.Authorization = `Bearer ${res.data.accessToken}`;
          return client.request(error.config);
        } catch {
          useAuthStore.getState().logout();
        }
      }
    }
    return Promise.reject(error);
  }
);
```

### 6.2 API 响应格式

```typescript
interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

interface PaginatedResponse<T> {
  list: T[];
  total: number;
  page: number;
  pageSize: number;
}
```

## 7. 状态管理

### 7.1 Auth Store

```typescript
interface AuthState {
  userId: number | null;
  username: string | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;

  login: (credentials: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => void;
  setTokens: (tokens: Tokens) => void;
  refreshToken: () => Promise<void>;
}
```

### 7.2 Cart Store

```typescript
interface CartState {
  items: CartItem[];
  selectedIds: number[];

  addItem: (item: CartItem) => void;
  removeItem: (id: number) => void;
  updateQuantity: (id: number, quantity: number) => void;
  clearCart: () => void;
  selectItem: (id: number, selected: boolean) => void;
  selectAll: (selected: boolean) => void;
  getTotal: () => number;
}
```

## 8. 国际化

### 8.1 i18n 配置

```typescript
// i18n.ts
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import LanguageDetector from 'i18next-browser-languagedetector';

import en from './locales/en.json';
import zhCN from './locales/zh-CN.json';
import zhTW from './locales/zh-TW.json';

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: {
      en: { translation: en },
      'zh-CN': { translation: zhCN },
      'zh-TW': { translation: zhTW },
    },
    fallbackLng: 'en',
    interpolation: {
      escapeValue: false,
    },
  });
```

### 8.2 语言切换

```typescript
// 使用
function LanguageSwitcher() {
  const { t, i18n } = useTranslation();

  return (
    <Select
      value={i18n.language}
      onChange={(lang) => i18n.changeLanguage(lang)}
    >
      <Option value="en">English</Option>
      <Option value="zh-CN">简体中文</Option>
      <Option value="zh-TW">繁體中文</Option>
    </Select>
  );
}
```

## 9. 性能优化

### 9.1 图片优化

- 懒加载: Intersection Observer
- WebP 格式: 支持自动切换
- 响应式图片: srcset
- CDN 加速: 图片域名分离

### 9.2 代码分割

```typescript
// React.lazy 路由级代码分割
const ProductDetail = lazy(() => import('./pages/ProductDetail'));
const Checkout = lazy(() => import('./pages/Checkout'));

// vite.config.ts 配置
build: {
  rollupOptions: {
    output: {
      manualChunks: {
        vendor: ['react', 'react-dom'],
        antd: ['antd', '@ant-design/icons'],
      },
    },
  },
}
```

### 9.3 缓存策略

- API 缓存: TanStack Query (staleTime: 5 * 60 * 1000)
- 路由缓存: React Router lazy
- 本地存储: 购物车、用户偏好

## 10. 可访问性 (A11y)

- 语义化 HTML
- ARIA 标签
- 键盘导航支持
- 焦点管理
- 颜色对比度合规
- 屏幕阅读器友好
