import type { CartItem } from '@/types/cart';
import type { Category, Product } from '@/types/product';
import type { Address, User } from '@/types/user';

export const mockUser: User = {
  id: 1001,
  username: 'luna.wedding',
  nickname: 'Luna',
  email: 'luna@example.com',
  phone: '138****1234',
  avatar: '',
  points: 1280,
  level: 3,
};

export const mockAddresses: Address[] = [
  {
    id: 1,
    receiverName: 'Luna',
    phone: '138****1234',
    province: 'Shanghai',
    city: 'Shanghai',
    district: 'Jingan',
    detailAddress: '128 West Nanjing Road',
    postalCode: '200040',
    isDefault: true,
  },
  {
    id: 2,
    receiverName: 'Luna',
    phone: '138****5678',
    province: 'Zhejiang',
    city: 'Hangzhou',
    district: 'Xihu',
    detailAddress: '18 Lingyin Road',
    postalCode: '310000',
    isDefault: false,
  },
];

export const mockCategories: Category[] = [
  { id: 1, name: 'Minimal', description: 'Clean silhouettes with a soft couture finish.' },
  { id: 2, name: 'Romantic Lace', description: 'Layered lace, light tulle, and a dreamy glow.' },
  { id: 3, name: 'Statement Gown', description: 'Ceremony-first pieces with volume and presence.' },
];

const createSvgDataUri = (title: string, colors: [string, string], subtitle: string) => {
  const svg = `
    <svg xmlns="http://www.w3.org/2000/svg" width="1200" height="1600" viewBox="0 0 1200 1600">
      <defs>
        <linearGradient id="g" x1="0%" x2="100%" y1="0%" y2="100%">
          <stop offset="0%" stop-color="${colors[0]}" />
          <stop offset="100%" stop-color="${colors[1]}" />
        </linearGradient>
      </defs>
      <rect width="1200" height="1600" fill="url(#g)" />
      <ellipse cx="900" cy="280" rx="240" ry="240" fill="rgba(255,255,255,0.18)" />
      <ellipse cx="300" cy="1260" rx="300" ry="180" fill="rgba(255,255,255,0.12)" />
      <text x="88" y="1210" font-size="92" font-family="Georgia, serif" fill="white" opacity="0.92">${title}</text>
      <text x="88" y="1300" font-size="42" font-family="Arial, sans-serif" fill="white" opacity="0.78">${subtitle}</text>
    </svg>
  `;
  return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
};

export const mockProducts: Product[] = [
  {
    id: 101,
    name: 'Aurora Silk',
    subtitle: 'Minimal bridal tailoring with a quiet glow.',
    categoryId: 1,
    categoryName: 'Minimal',
    price: 16800,
    originalPrice: 18800,
    rating: 4.9,
    sales: 128,
    mainImage: createSvgDataUri('Aurora Silk', ['#d6b07a', '#8e6d34'], 'Minimal bridal silhouette'),
    images: [
      createSvgDataUri('Aurora I', ['#d6b07a', '#8e6d34'], 'front view'),
      createSvgDataUri('Aurora II', ['#e8d8b8', '#c9a96e'], 'detail view'),
      createSvgDataUri('Aurora III', ['#f0e2c6', '#b78b52'], 'back view'),
    ],
    sizes: ['XS', 'S', 'M', 'L'],
    colors: ['Ivory', 'Champagne'],
    stock: 16,
    story: 'A quiet, elegant line built for brides who want confidence without excess.',
    description: 'Soft silk texture, clean seams, and a graceful drape for ceremony and after-party alike.',
    tags: ['editor pick', 'minimal', 'ceremony'],
    recommended: true,
  },
  {
    id: 102,
    name: 'Roseline Lace',
    subtitle: 'Romantic lace and layered softness.',
    categoryId: 2,
    categoryName: 'Romantic Lace',
    price: 21800,
    originalPrice: 24800,
    rating: 4.8,
    sales: 96,
    mainImage: createSvgDataUri('Roseline Lace', ['#f2c6d5', '#c9a96e'], 'Romantic lace detail'),
    images: [
      createSvgDataUri('Roseline I', ['#f2c6d5', '#c9a96e'], 'front view'),
      createSvgDataUri('Roseline II', ['#efd9e2', '#d9b7c0'], 'detail view'),
      createSvgDataUri('Roseline III', ['#faedf1', '#d6a7b2'], 'back view'),
    ],
    sizes: ['S', 'M', 'L', 'XL'],
    colors: ['Pure White', 'Blush White'],
    stock: 12,
    story: 'Built around softness, movement, and a romantic sense of volume.',
    description: 'Works beautifully for outdoor weddings, bridal portraits, and reception transitions.',
    tags: ['lace', 'romantic', 'best seller'],
    recommended: true,
  },
  {
    id: 103,
    name: 'Maison Royale',
    subtitle: 'A ceremony-first gown with regal presence.',
    categoryId: 3,
    categoryName: 'Statement Gown',
    price: 32800,
    originalPrice: 36800,
    rating: 5,
    sales: 45,
    mainImage: createSvgDataUri('Maison Royale', ['#d8c6a3', '#5e4b66'], 'Regal bridal statement'),
    images: [
      createSvgDataUri('Maison I', ['#d8c6a3', '#5e4b66'], 'front view'),
      createSvgDataUri('Maison II', ['#e7dbca', '#927d8b'], 'detail view'),
      createSvgDataUri('Maison III', ['#f2eadc', '#6f5b73'], 'back view'),
    ],
    sizes: ['M', 'L', 'XL'],
    colors: ['Pearl', 'Champagne'],
    stock: 6,
    story: 'For high-drama entrances, cathedral aisles, and large-format bridal imagery.',
    description: 'Extended train, couture volume, and a silhouette designed to read beautifully on camera.',
    tags: ['couture', 'statement', 'cathedral'],
    recommended: true,
  },
  {
    id: 104,
    name: 'Misty Veil',
    subtitle: 'Light ceremony styling for intimate weddings.',
    categoryId: 1,
    categoryName: 'Minimal',
    price: 12800,
    originalPrice: 14500,
    rating: 4.7,
    sales: 74,
    mainImage: createSvgDataUri('Misty Veil', ['#e6e2d4', '#c9a96e'], 'Soft ceremony look'),
    images: [
      createSvgDataUri('Misty I', ['#e6e2d4', '#c9a96e'], 'front view'),
      createSvgDataUri('Misty II', ['#ede8dc', '#d9c7a7'], 'detail view'),
      createSvgDataUri('Misty III', ['#f7f2e9', '#cfb184'], 'back view'),
    ],
    sizes: ['XS', 'S', 'M'],
    colors: ['Cream'],
    stock: 20,
    story: 'A lighter option that feels polished, flexible, and easy to wear all day.',
    description: 'Ideal for city hall weddings, rehearsal dinners, and intimate celebrations.',
    tags: ['entry', 'easy wear', 'city wedding'],
    recommended: false,
  },
  {
    id: 105,
    name: 'Starlight Tulle',
    subtitle: 'Soft shimmer for evening ceremony moments.',
    categoryId: 2,
    categoryName: 'Romantic Lace',
    price: 19600,
    originalPrice: 22400,
    rating: 4.85,
    sales: 88,
    mainImage: createSvgDataUri('Starlight Tulle', ['#e9d4e2', '#9b7c94'], 'Shimmering tulle layers'),
    images: [
      createSvgDataUri('Starlight I', ['#e9d4e2', '#9b7c94'], 'front view'),
      createSvgDataUri('Starlight II', ['#f2e4ec', '#af96a8'], 'detail view'),
      createSvgDataUri('Starlight III', ['#faf0f5', '#bfa7b7'], 'back view'),
    ],
    sizes: ['S', 'M', 'L'],
    colors: ['Snow White', 'Soft Rose'],
    stock: 14,
    story: 'Layers of tulle catch light softly and create movement from every angle.',
    description: 'Great for receptions, evening portraits, and brides wanting shimmer without heaviness.',
    tags: ['tulle', 'evening', 'soft shimmer'],
    recommended: false,
  },
  {
    id: 106,
    name: 'Opal Crown',
    subtitle: 'Structured elegance with couture detail.',
    categoryId: 3,
    categoryName: 'Statement Gown',
    price: 27600,
    originalPrice: 29800,
    rating: 4.95,
    sales: 53,
    mainImage: createSvgDataUri('Opal Crown', ['#b79e83', '#453548'], 'Elegant couture line'),
    images: [
      createSvgDataUri('Opal I', ['#b79e83', '#453548'], 'front view'),
      createSvgDataUri('Opal II', ['#cdb9a2', '#635064'], 'detail view'),
      createSvgDataUri('Opal III', ['#ead9c3', '#4b3a56'], 'back view'),
    ],
    sizes: ['M', 'L', 'XL'],
    colors: ['Pearl White', 'Warm Ivory'],
    stock: 9,
    story: 'Structured lines and couture proportion for brides who want presence and precision.',
    description: 'A high-finish option that holds its shape beautifully throughout the day.',
    tags: ['couture', 'structured', 'main dress'],
    recommended: true,
  },
];

export const mockCart: CartItem[] = [
  {
    id: 1,
    productId: 101,
    productName: 'Aurora Silk',
    productImage: mockProducts[0].mainImage,
    sku: 'Ivory / M',
    price: 16800,
    quantity: 1,
    selected: true,
  },
  {
    id: 2,
    productId: 102,
    productName: 'Roseline Lace',
    productImage: mockProducts[1].mainImage,
    sku: 'Pure White / S',
    price: 21800,
    quantity: 1,
    selected: true,
  },
];

export const delay = async <T,>(value: T, ms = 220) =>
  new Promise<T>((resolve) => {
    window.setTimeout(() => resolve(value), ms);
  });
