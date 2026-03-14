帮忙# 电商网站项目计划

## 一、项目概述

**项目名称**: shop-demo
**开发语言**: Java
**项目类型**: B2C电商网站

## 二、功能需求

### 2.1 用户模块
- 用户注册（用户名/邮箱/手机号）
- 用户登录（支持记住密码）
- 用户信息管理（修改个人资料、头像上传）
- 密码找回
- 用户地址管理（新增、编辑、删除、设置默认）

### 2.2 商品模块
- 商品分类管理（多级分类）
- 商品列表展示（分页、排序、筛选）
- 商品详情展示
- 商品搜索（关键词、分类）
- 商品收藏/取消收藏
- 商品评论/评分

### 2.3 购物车模块
- 添加商品到购物车
- 修改购物车商品数量
- 删除购物车商品
- 购物车商品选择/全选
- 购物车价格计算

### 2.4 订单模块
- 订单确认（选择收货地址、支付方式）
- 订单创建
- 订单列表展示（全部订单、待付款、待发货、待收货、已完成）
- 订单详情查看
- 订单状态流转（待付款→已付款→待发货→已发货→待收货→已完成）
- 订单取消
- 订单评价

### 2.5 支付模块
- 支付方式选择（支付宝、微信支付、银行卡）
- 支付处理（模拟支付流程）
- 支付状态查询
- 退款处理

### 2.6 后台管理模块
- 管理员登录
- 商品管理（新增、编辑、删除、上架/下架）
- 分类管理
- 订单管理（查看、发货）
- 用户管理（查看、禁用）
- 数据统计（销量统计、用户统计）

## 三、技术方案

### 3.1 技术栈

#### 后端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| JDK | 17 | Java开发环境 |
| Spring Boot | 3.2.x | 核心框架 |
| Spring Security | 6.x | 安全框架 |
| MyBatis-Plus | 3.5.x | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| Redis | 7.x | 缓存 |
| Maven | 3.8+ | 项目构建 |
| Lombok | Latest | 简化代码 |
| Hutool | Latest | 工具类库 |
| Swagger/Knife4j | 4.x | API文档 |

#### 前端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue 3 | 3.4+ | 前端框架 |
| Element Plus | Latest | UI组件库 |
| Axios | Latest | HTTP客户端 |
| Vue Router | 4.x | 路由管理 |
| Pinia | Latest | 状态管理 |
| Vite | Latest | 构建工具 |

### 3.2 项目结构

```
shop-demo/
├── shop-demo-backend/          # 后端项目
│   ├── src/main/java/com/shop/
│   │   ├── common/            # 公共模块
│   │   │   ├── constant/      # 常量
│   │   │   ├── enums/         # 枚举
│   │   │   ├── exception/     # 异常处理
│   │   │   └── utils/         # 工具类
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── service/           # 业务层
│   │   │   ├── impl/         # 业务实现
│   │   ├── mapper/            # 数据访问层
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   ├── vo/                # 视图对象
│   │   ├── model/             # 模型
│   │   └── ShopApplication.java
│   ├── src/main/resources/
│   │   ├── mapper/            # MyBatis映射文件
│   │   ├── application.yml    # 配置文件
│   │   └── logback-spring.xml # 日志配置
│   └── pom.xml
│
└── shop-demo-frontend/         # 前端项目
    ├── src/
    │   ├── api/               # API接口
    │   ├── assets/            # 静态资源
    │   ├── components/        # 公共组件
    │   ├── views/             # 页面视图
    │   ├── router/            # 路由配置
    │   ├── store/             # 状态管理
    │   ├── utils/             # 工具函数
    │   ├── App.vue
    │   └── main.ts
    ├── package.json
    └── vite.config.ts
```

### 3.3 数据库设计

#### 用户表 (user)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(128) | 密码(加密) |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| avatar | VARCHAR(255) | 头像 |
| status | TINYINT | 状态(1:正常,0:禁用) |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 商品分类表 (category)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 分类名称 |
| parent_id | BIGINT | 父分类ID |
| level | INT | 分类层级 |
| icon | VARCHAR(255) | 图标 |
| sort | INT | 排序 |
| create_time | DATETIME | 创建时间 |

#### 商品表 (product)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(200) | 商品名称 |
| category_id | BIGINT | 分类ID |
| price | DECIMAL(10,2) | 价格 |
| original_price | DECIMAL(10,2) | 原价 |
| stock | INT | 库存 |
| sales | INT | 销量 |
| images | TEXT | 商品图片(JSON) |
| description | TEXT | 商品描述 |
| status | TINYINT | 状态(1:上架,0:下架) |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 购物车表 (cart)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 订单表 (order)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| order_no | VARCHAR(32) | 订单号 |
| user_id | BIGINT | 用户ID |
| total_amount | DECIMAL(10,2) | 订单总额 |
| pay_amount | DECIMAL(10,2) | 实付金额 |
| status | TINYINT | 状态(0:待付款,1:待发货,2:待收货,3:已完成,4:已取消) |
| pay_type | TINYINT | 支付方式(1:支付宝,2:微信,3:银行卡) |
| pay_time | DATETIME | 支付时间 |
| ship_time | DATETIME | 发货时间 |
| receive_time | DATETIME | 收货时间 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 订单详情表 (order_item)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| order_id | BIGINT | 订单ID |
| product_id | BIGINT | 商品ID |
| product_name | VARCHAR(200) | 商品名称 |
| product_image | VARCHAR(255) | 商品图片 |
| price | DECIMAL(10,2) | 商品价格 |
| quantity | INT | 购买数量 |

#### 收货地址表 (address)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| receiver_name | VARCHAR(50) | 收货人姓名 |
| receiver_phone | VARCHAR(20) | 收货人电话 |
| province | VARCHAR(50) | 省份 |
| city | VARCHAR(50) | 城市 |
| district | VARCHAR(50) | 区县 |
| detail_address | VARCHAR(255) | 详细地址 |
| is_default | TINYINT | 是否默认(1:是,0:否) |
| create_time | DATETIME | 创建时间 |

### 3.4 API设计规范

#### RESTful API设计
```
GET    /api/users          # 获取用户列表
GET    /api/users/{id}     # 获取单个用户
POST   /api/users          # 创建用户
PUT    /api/users/{id}     # 更新用户
DELETE /api/users/{id}     # 删除用户
```

#### 统一响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

#### 错误码规范
| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 四、开发计划

### Phase 1: 项目初始化（1-2天）
- [ ] 创建后端Spring Boot项目
- [ ] 配置Maven依赖
- [ ] 配置数据库连接
- [ ] 创建前端Vue项目
- [ ] 配置前端开发环境

### Phase 2: 用户模块（2-3天）
- [ ] 用户注册/登录接口
- [ ] JWT认证集成
- [ ] 用户信息管理
- [ ] 用户地址管理

### Phase 3: 商品模块（2-3天）
- [ ] 商品分类接口
- [ ] 商品列表/详情接口
- [ ] 商品搜索接口
- [ ] 商品收藏功能

### Phase 4: 购物车模块（1-2天）
- [ ] 购物车增删改查接口
- [ ] 购物车价格计算

### Phase 5: 订单模块（3-4天）
- [ ] 订单创建流程
- [ ] 订单状态管理
- [ ] 订单查询接口
- [ ] 订单取消功能

### Phase 6: 支付模块（1-2天）
- [ ] 支付接口设计
- [ ] 支付回调处理
- [ ] 退款接口

### Phase 7: 后台管理（3-4天）
- [ ] 管理员登录
- [ ] 商品管理
- [ ] 订单管理
- [ ] 用户管理

### Phase 8: 测试与优化（2-3天）
- [ ] 单元测试
- [ ] 接口测试
- [ ] 性能优化
- [ ] 前后端联调

## 五、开发规范参考

具体代码开发规范请参考项目根目录下的 `CLAUDE.md` 文件。
