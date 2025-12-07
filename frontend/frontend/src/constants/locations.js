// 武汉大学地点列表（按学部区域分类）
// 两级分类结构：第一级为学部，第二级为具体地点
export const LOCATION_CATEGORIES = [
  {
    value: '文理学部',
    label: '文理学部',
    children: [
      { value: '图书馆总馆', label: '图书馆总馆' },
      { value: '教五楼', label: '教五楼' },
      { value: '教四楼', label: '教四楼' },
      { value: '教三楼', label: '教三楼' },
      { value: '理学院', label: '理学院' },
      { value: '梅园食堂', label: '梅园食堂' },
      { value: '桂园食堂', label: '桂园食堂' },
      { value: '樱园食堂', label: '樱园食堂' },
      { value: '枫园食堂', label: '枫园食堂' },
      { value: '老斋舍', label: '老斋舍' },
      { value: '宋卿体育馆', label: '宋卿体育馆' },
      { value: '奥场', label: '奥场' },
      { value: '万林艺术博物馆', label: '万林艺术博物馆' }
    ]
  },
  {
    value: '信息学部',
    label: '信息学部',
    children: [
      { value: '图书馆', label: '图书馆' },
      { value: '主教楼', label: '主教楼' },
      { value: '一食堂', label: '一食堂' },
      { value: '二食堂', label: '二食堂' },
      { value: '星湖园食堂', label: '星湖园食堂' },
      { value: '计算机学院', label: '计算机学院' },
      { value: '遥感学院', label: '遥感学院' }
    ]
  },
  {
    value: '工学部',
    label: '工学部',
    children: [
      { value: '图书馆', label: '图书馆' },
      { value: '主教楼', label: '主教楼' },
      { value: '五教', label: '五教' },
      { value: '一食堂', label: '一食堂' },
      { value: '二食堂', label: '二食堂' },
      { value: '水利水电学院', label: '水利水电学院' },
      { value: '电气工程学院', label: '电气工程学院' },
      { value: '体育馆', label: '体育馆' },
      { value: '游泳馆', label: '游泳馆' }
    ]
  },
  {
    value: '医学部',
    label: '医学部',
    children: [
      { value: '图书馆', label: '图书馆' },
      { value: '一号楼', label: '一号楼' },
      { value: '二号楼', label: '二号楼' },
      { value: '食堂', label: '食堂' },
      { value: '体育馆', label: '体育馆' }
    ]
  },
  {
    value: '公共区域',
    label: '公共区域',
    children: [
      { value: '校医院', label: '校医院' },
      { value: '校大门', label: '校大门' },
      { value: '珞珈山', label: '珞珈山' },
      { value: '东湖沿线', label: '东湖沿线' },
      { value: '校园巴士站', label: '校园巴士站' },
      { value: '自强超市', label: '自强超市' },
      { value: '快递点', label: '快递点' },
      { value: '银行ATM', label: '银行ATM' },
      { value: '其他', label: '其他' }
    ]
  }
];

// 扁平化的地点列表，用于向后兼容
export const LOCATIONS = LOCATION_CATEGORIES.flatMap(category => 
  category.children.map(child => ({
    value: `${category.value}-${child.value}`,
    label: `${category.label}-${child.label}`
  }))
);

// 物品分类列表（按常见丢失物品优化）
// 两级分类结构：第一级为大类，第二级为具体物品
export const CATEGORY_CATEGORIES = [
  {
    value: '重要证件类',
    label: '重要证件类',
    children: [
      { value: '校园卡', label: '校园卡' },
      { value: '身份证', label: '身份证' },
      { value: '学生证', label: '学生证' },
      { value: '银行卡', label: '银行卡' },
      { value: '驾驶证', label: '驾驶证' },
      { value: '护照', label: '护照' },
      { value: '其他证件', label: '其他证件' }
    ]
  },
  {
    value: '电子产品类',
    label: '电子产品类',
    children: [
      { value: '手机', label: '手机' },
      { value: '笔记本电脑', label: '笔记本电脑' },
      { value: '平板电脑', label: '平板电脑' },
      { value: '耳机', label: '耳机' },
      { value: '充电宝', label: '充电宝' },
      { value: 'U盘/硬盘', label: 'U盘/硬盘' },
      { value: '手表', label: '手表' },
      { value: '相机', label: '相机' },
      { value: '其他电子产品', label: '其他电子产品' }
    ]
  },
  {
    value: '学习用品类',
    label: '学习用品类',
    children: [
      { value: '教材', label: '教材' },
      { value: '笔记本', label: '笔记本' },
      { value: '文具', label: '文具' },
      { value: '书包', label: '书包' },
      { value: '水杯', label: '水杯' },
      { value: '眼镜', label: '眼镜' }
    ]
  },
  {
    value: '个人物品类',
    label: '个人物品类',
    children: [
      { value: '钥匙', label: '钥匙' },
      { value: '钱包', label: '钱包' },
      { value: '雨伞', label: '雨伞' },
      { value: '衣物', label: '衣物' },
      { value: '帽子', label: '帽子' },
      { value: '围巾手套', label: '围巾手套' },
      { value: '化妆品', label: '化妆品' }
    ]
  },
  {
    value: '运动器材类',
    label: '运动器材类',
    children: [
      { value: '篮球', label: '篮球' },
      { value: '足球', label: '足球' },
      { value: '羽毛球拍', label: '羽毛球拍' },
      { value: '乒乓球拍', label: '乒乓球拍' },
      { value: '运动鞋', label: '运动鞋' }
    ]
  },
  {
    value: '其他',
    label: '其他',
    children: [
      { value: '其他', label: '其他' }
    ]
  }
];

// 扁平化的物品分类列表，用于向后兼容
export const CATEGORIES = CATEGORY_CATEGORIES.flatMap(category => 
  category.children.map(child => ({
    value: child.value,
    label: child.label
  }))
);