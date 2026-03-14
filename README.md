# 电商网站 - shop-demo

基于 Java (Spring Boot + Vue 3) 开发的B2C电商网站项目。

## 项目结构

```
shop-demo/
├── shop-demo-backend/          # 后端项目
│   ├── src/main/java/com/shop/
│   │   ├── common/            # 公共模块
│   │   │   ├── constant/      # 常量
│   │   │   ├── enums/         # 枚举
│   │   │   ├── exception/     # 异常处理
│   │   │   ├── model/         # 统一响应模型
│   │   │   └── utils/         # 工具类
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── service/           # 业务层
│   │   ├── mapper/            # 数据访问层
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   └── vo/                # 视图对象
│   └── src/main/resources/
│       ├── mapper/            # MyBatis映射文件
│       └── application.yml    # 配置文件
│
└── shop-demo-frontend/         # 前端项目（待实现）
```

## 技术栈

### 后端
- JDK 17
- Spring Boot 3.2.x
- Spring Security 6.x
- MyBatis-Plus 3.5.x
- MySQL 8.0+
- Redis 7.x
- Lombok
- Hutool
- Swagger/Knife4j

### 前端
- Vue 3
- Element Plus
- Axios
- Vue Router
- Pinia
- Vite

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.x
- Node.js 16+

## 快速开始

### 1. 数据库初始化

```bash
# 创建数据库
CREATE DATABASE shop_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入SQL脚本
mysql -u root -p shop_demo < shop-demo-backend/src/main/resources/schema.sql
```

### 2. 配置数据库连接

修改 `shop-demo-backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shop_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password

  data:
    redis:
      host: localhost
      port: 6379
```

### 3. 启动后端项目

```bash
cd shop-demo-backend
mvn clean install
mvn spring-boot:run
```

访问 Swagger 文档: http://localhost:8080/api/doc.html

### 4. 启动前端项目（待实现）

```bash
cd shop-demo-frontend
npm install
npm run dev
```

## 功能模块

### 用户模块
- 用户注册/登录
- 用户信息管理
- 收货地址管理

### 商品模块
- 商品分类管理
- 商品列表/详情
- 商品搜索
- 商品收藏

### 购物车模块
- 添加/删除购物车商品
- 修改商品数量
- 购物车价格计算

### 订单模块
- 订单创建
- 订单查询
- 订单状态管理
- 订单取消/确认收货

### 支付模块
- 支付下单（模拟）
- 支付回调（模拟）
- 退款（模拟）

### 后台管理模块
- 管理员登录
- 商品管理
- 订单管理
- 用户管理

## API接口文档

启动后端项目后，访问 http://localhost:8080/api/doc.html 查看完整的API文档。

### 主要接口

| 模块 | 接口 | 说明 |
|------|------|------|
| 用户 | POST /api/users/register | 用户注册 |
| 用户 | POST /api/users/login | 用户登录 |
| 用户 | GET /api/users/info | 获取用户信息 |
| 商品 | GET /api/products | 分页查询商品 |
| 商品 | GET /api/products/{id} | 商品详情 |
| 分类 | GET /api/categories/tree | 分类树 |
| 购物车 | GET /api/cart | 购物车列表 |
| 购物车 | POST /api/cart | 添加购物车 |
| 订单 | POST /api/orders | 创建订单 |
| 订单 | GET /api/orders | 订单列表 |
| 支付 | POST /api/pay | 创建支付 |
| 后台 | POST /api/admin/login | 管理员登录 |

## 默认账号

### 管理员账号
- 用户名: `admin`
- 密码: `admin123`

### 测试用户
请在系统中自行注册

## 开发规范

项目遵循 [CLAUDE.md](./CLAUDE.md) 中定义的开发规范，包括：
- 命名规范
- 代码结构规范
- 注解使用规范
- 异常处理规范
- 日志规范
- Git提交规范

## 待完善功能

1. **前端项目** - Vue 3前端项目开发
2. **JWT认证** - 完善Spring Security JWT认证
3. **库存扣减** - 订单支付后扣减商品库存
4. **商品评价** - 商品评价功能
5. **支付集成** - 集成支付宝/微信支付
6. **文件上传** - 头像/商品图片上传
7. **数据统计** - 完善后台数据统计
8. **单元测试** - 添加单元测试

## 许可证

MIT License
