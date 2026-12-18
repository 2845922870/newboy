// 服务图片映射（共享常量，Services.vue 和 ServiceDetail.vue 都用）
// ============================================================================
// 三层降级策略：
//   1. 用户自定义图片：/images/packages/{id}.jpg  （用户上传，优先使用）
//   2. 默认服务图片：/images/services/xxx.png       （6 张内置图，作为回退）
//   3. 纯图标展示                                   （兜底）
//
// 用户上传图片到 frontend/public/images/packages/ 后，
// 刷新页面即自动替换对应套餐的图片
// ============================================================================

// 用户自定义图片文件夹 —— 请将 12 张图放在这里，文件名按 service.id 命名
// 1.jpg~12.jpg 对应数据库 service_item 表的 1~12 号服务
export const PACKAGE_IMAGE_MAP = {
  1:  '/images/packages/1.jpg',
  2:  '/images/packages/2.jpg',
  3:  '/images/packages/3.jpg',
  4:  '/images/packages/4.jpg',
  5:  '/images/packages/5.jpg',
  6:  '/images/packages/6.jpg',
  7:  '/images/packages/7.jpg',
  8:  '/images/packages/8.jpg',
  9:  '/images/packages/9.jpg',
  10: '/images/packages/10.jpg',
  11: '/images/packages/11.jpg',
  12: '/images/packages/12.jpg',
}

// 默认内置服务图片（6 张已存在 /images/services/ 目录）
export const SERVICE_IMAGE_MAP = {
  1:  '/images/services/pet-transfer-van.png',           // 基础火化
  2:  '/images/services/crematorium-machine.png',         // 独立火化
  4:  '/images/services/pet-grave-memorial.png',          // 宠物墓地
  6:  '/images/services/pet-cleaning-grooming.png',       // 纪念馆创建
  8:  '/images/services/farewell-flowers-dog.png',        // 豪华告别仪式
  11: '/images/services/pet-urn-black-gold.png',           // 骨灰盒定制
}

// 获取套餐图片（用户自定义优先）
export function getPackageImage(serviceId) {
  return PACKAGE_IMAGE_MAP[serviceId] || null
}

// 获取默认内置图片（回退用）
export function getServiceImage(serviceId) {
  return SERVICE_IMAGE_MAP[serviceId] || null
}
