# 电商网站 - Java代码开发规范

## 项目信息

**项目名称**: shop-demo
**开发语言**: Java (JDK 17)
**框架**: Spring Boot 3.2.x + MyBatis-Plus

---

## 代码开发规范

### 一、命名规范

#### 1.1 包名规范
```
com.shop.{模块名}.{层名}
```
示例：
- `com.shop.user.controller` - 用户控制层
- `com.shop.product.service.impl` - 商品服务实现层
- `com.shop.common.constant` - 公共常量

#### 1.2 类名规范
- **Controller**: `XxxController` (如 `UserController`)
- **Service接口**: `XxxService` (如 `UserService`)
- **Service实现**: `XxxServiceImpl` (如 `UserServiceImpl`)
- **Mapper**: `XxxMapper` (如 `UserMapper`)
- **Entity**: 与数据库表同名（如 `User`, `Product`）
- **DTO**: `XxxDTO` (如 `UserDTO`, `LoginDTO`)
- **VO**: `XxxVO` (如 `UserVO`, `ProductVO`)
- **枚举**: `XxxEnum` (如 `OrderStatusEnum`)
- **常量类**: `XxxConstant` (如 `RedisConstant`)
- **工具类**: `XxxUtil` (如 `DateUtil`, `StringUtil`)

#### 1.3 方法命名规范
```
动词 + 名词 (驼峰命名)
```
| 方法类型 | 前缀 | 示例 |
|---------|------|------|
| 查询单个 | get/find | `getUserById`, `findOrder` |
| 查询列表 | list/listBy | `listUsers`, `listByStatus` |
| 查询分页 | page/pageBy | `pageUsers`, `pageByCategory` |
| 新增 | add/save/create | `addUser`, `saveOrder`, `createProduct` |
| 修改 | update/modify | `updateUser`, `modifyStatus` |
| 删除 | delete/remove | `deleteUser`, `removeById` |
| 校验 | check/validate | `checkLogin`, `validateEmail` |
| 判断 | is/has/can | `isAdmin`, `hasPermission`, `canAccess` |

#### 1.4 变量命名规范
```java
// 实体对象
User user;
Product product;

// 集合
List<User> userList;
Map<Long, Product> productMap;
Set<String> tagSet;

// 布尔值
boolean isSuccess;
boolean hasPermission;
boolean isAdmin;

// 临时变量（单字符可接受，循环中使用）
for (int i = 0; i < size; i++) {}

// 避免使用
// ❌ List list;
// ✅ List<User> userList;
```

### 二、代码结构规范

#### 2.1 Controller层
```java
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }
}
```

**Controller层规范**：
- 使用 `@RestController` 注解
- 统一使用 `Result` 包装返回结果
- 方法添加清晰的注释
- 参数使用 `@Valid` 进行校验

#### 2.2 Service层
```java
public interface UserService {
    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long id);
}
```

```java
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserConvert userConvert;

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return userConvert.toVO(user);
    }
}
```

**Service层规范**：
- 接口和实现分离
- 使用 `@Service` 注解
- 使用构造器注入（`@RequiredArgsConstructor`）
- 包含业务逻辑处理
- 异常抛出到上层处理

#### 2.3 Mapper层
```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User selectByUsername(String username);
}
```

**Mapper层规范**：
- 继承 `BaseMapper<Entity>` 获得基础CRUD
- 复杂查询写在XML映射文件中
- 使用注解定义简单SQL

#### 2.4 Entity层
```java
@Data
@TableName("user")
public class User {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码(加密)
     */
    private String password;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

**Entity层规范**：
- 使用 `@Data` 注解（Lombok）
- 使用 `@TableName` 指定表名
- 字段添加注释
- 时间字段使用 `LocalDateTime`
- 公共字段（createTime, updateTime）使用自动填充

#### 2.5 DTO层
```java
@Data
public class UserDTO {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Length(min = 3, max = 20, message = "用户名长度为3-20个字符")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 20, message = "密码长度为6-20个字符")
    private String password;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;
}
```

**DTO层规范**：
- 使用 `@Valid` 注解校验参数
- 校验失败信息使用中文
- 敏感信息不返回给前端

#### 2.6 VO层
```java
@Data
public class UserVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
```

**VO层规范**：
- 只包含需要展示给前端的数据
- 不包含敏感信息（如密码）
- 使用驼峰命名

### 三、注解使用规范

#### 3.1 Lombok注解
```java
@Data                    // getter/setter/toString/equals/hashCode
@NoArgsConstructor       // 无参构造
@AllArgsConstructor      // 全参构造
@Builder                // 建造者模式
@RequiredArgsConstructor // 必需参数构造器（配合final字段）
@Slf4j                   // 日志
```

#### 3.2 Validation注解
```java
@NotNull          // 不能为null
@NotBlank         // 不能为空且长度>0
@NotEmpty         // 集合不能为空
@Min/Max          // 数值范围
@Size             // 集合/字符串大小
@Length           // 字符串长度
@Email            // 邮箱格式
@Pattern          // 正则表达式
@Positive         // 正数
```

#### 3.3 Swagger/Knife4j注解
```java
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/users")
public class UserController {

    @ApiOperation("根据ID查询用户")
    @ApiImplicitParam(name = "id", value = "用户ID", required = true)
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        // ...
    }
}
```

### 四、异常处理规范

#### 4.1 自定义异常
```java
@Data
public class BusinessException extends RuntimeException {
    private Integer code;
    private String message;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }
}
```

#### 4.2 全局异常处理
```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常处理
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return Result.error(ErrorCode.PARAM_ERROR.getCode(), message);
    }
}
```

### 五、日志规范

```java
@Slf4j
@Service
public class UserServiceImpl {

    public void createUser(UserDTO userDTO) {
        log.info("开始创建用户, 用户名: {}", userDTO.getUsername());
        try {
            // 业务逻辑
            log.info("用户创建成功, 用户ID: {}", userId);
        } catch (Exception e) {
            log.error("用户创建失败, 用户名: {}, 错误信息: {}",
                userDTO.getUsername(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CREATE_USER_FAILED);
        }
    }
}
```

**日志级别使用**：
- `trace`: 最详细的调试信息
- `debug`: 调试信息
- `info`: 关键业务流程
- `warn`: 警告信息
- `error`: 错误信息（必须包含异常堆栈）

### 六、常量与枚举规范

#### 6.1 常量类
```java
public class RedisConstant {
    private RedisConstant() {}

    /** 用户Token前缀 */
    public static final String TOKEN_PREFIX = "token:";

    /** Token过期时间（秒） */
    public static final long TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60;
}
```

#### 6.2 枚举类
```java
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    /** 待付款 */
    PENDING_PAYMENT(0, "待付款"),

    /** 待发货 */
    PENDING_SHIPMENT(1, "待发货"),

    /** 待收货 */
    PENDING_RECEIPT(2, "待收货"),

    /** 已完成 */
    COMPLETED(3, "已完成"),

    /** 已取消 */
    CANCELLED(4, "已取消");

    private final Integer code;
    private final String message;
}
```

### 七、注释规范

#### 7.1 类注释
```java
/**
 * 用户服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface UserService {
    // ...
}
```

#### 7.2 方法注释
```java
/**
 * 根据用户ID查询用户信息
 *
 * @param userId 用户ID，不能为空
 * @return 用户信息VO，如果用户不存在返回null
 * @throws BusinessException 当用户不存在时抛出
 */
UserVO getUserById(Long userId);
```

#### 7.3 复杂逻辑注释
```java
// 计算订单折扣
// 1. 判断是否为VIP用户，VIP用户享受9折优惠
// 2. 判断订单金额是否满500，满500减50
if (user.isVip()) {
    discountAmount = totalAmount.multiply(new BigDecimal("0.1"));
}
if (totalAmount.compareTo(new BigDecimal("500")) >= 0) {
    discountAmount = discountAmount.add(new BigDecimal("50"));
}
```

### 八、MySQL命名规范

```
- 表名: 小写，单词间用下划线分隔，如 user_order
- 字段名: 小写，单词间用下划线分隔，如 user_name
- 主键: id
- 时间字段: create_time, update_time
- 状态字段: status, type
- 逻辑删除: deleted (0:未删除, 1:已删除)
```

### 九、Vue前端规范

#### 9.1 组件命名
```
- 单文件组件: PascalCase，如 UserList.vue
- 在模板中使用: kebab-case，如 <user-list />
```

#### 9.2 API接口规范
```typescript
// api/user.ts
import request from '@/utils/request'

/**
 * 根据ID查询用户
 */
export function getUserById(id: number) {
  return request({
    url: `/api/users/${id}`,
    method: 'get'
  })
}
```

#### 9.3 状态管理规范
```typescript
// store/user.ts
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as User | null
  }),
  actions: {
    async getUserInfo() {
      // ...
    }
  }
})
```

### 十、Git提交规范

```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式调整
refactor: 重构
test: 测试相关
chore: 构建/工具相关

示例:
feat: 添加用户注册功能
fix: 修复购物车数量计算错误
docs: 更新API文档
```

---

**重要提示**:
1. 所有代码生成必须遵循以上规范
2. 优先使用MyBatis-Plus提供的便利方法
3. Service层负责业务逻辑，Controller层只负责请求处理
4. 所有外部API调用必须有超时控制
5. 敏感信息必须加密存储
6. 所有涉及金额的计算使用BigDecimal
