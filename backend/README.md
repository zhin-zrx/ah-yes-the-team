# right3-backend

Right3 情绪陪伴小程序后端服务（Spring Boot 3 + JDK 21 + Maven）。

## 环境要求

- JDK 21
- Maven 3.9+

## 本地运行

默认使用 `local` profile：内嵌 H2 内存库，启动时自动执行 `src/main/resources/db/schema-h2.sql` 建表，不需要本机安装 MySQL；应用重启后数据清空。

```bash
cd backend
mvn spring-boot:run
```

启动后访问健康检查接口：

```bash
curl http://localhost:8080/api/health
```

预期返回：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "status": "UP",
    "service": "right3-backend",
    "time": "..."
  }
}
```

本地 H2 控制台：<http://localhost:8080/h2-console>，JDBC URL 填 `jdbc:h2:mem:right3`，用户名 `sa`，密码留空。

## 接口文档

启动服务后打开 Swagger UI：<http://localhost:8080/swagger-ui.html>，原始 OpenAPI JSON 在 <http://localhost:8080/v3/api-docs>。

- 文档由 springdoc-openapi 根据控制器上的注解生成，新增接口不用手写文档。
- 注册、登录、健康检查可以直接在页面上调试；其余接口先调用登录接口拿到 `token`，点右上角 **Authorize** 填入 token 本身（不需要加 `Bearer ` 前缀）再调试。
- 生产环境如果不想公开文档，把 `springdoc.api-docs.enabled` 和 `springdoc.swagger-ui.enabled` 设为 `false` 即可关闭。

## 连接 MySQL

1. 在 MySQL 8 中创建数据库（如 `right3`，字符集 `utf8mb4`）。
2. 执行建表脚本 `backend/sql/schema-mysql.sql`。
3. 用 `mysql` profile 启动，连接信息通过环境变量传入：

```bash
DB_HOST=localhost DB_PORT=3306 DB_NAME=right3 DB_USERNAME=root DB_PASSWORD=your-password \
  mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

MySQL 表结构不自动初始化，需要先手动执行上面的建表脚本。

## 生产配置

用 `prod` profile 启动时会自动叠加 `mysql` 数据源，并：

- 关闭 H2 控制台和 Swagger
- 强制要求环境变量 `RIGHT3_JWT_SECRET`（未配置时启动失败）

```bash
export RIGHT3_JWT_SECRET='至少32字节的随机密钥'
export DB_HOST=localhost DB_PORT=3306 DB_NAME=right3 DB_USERNAME=root DB_PASSWORD=your-password
java -jar target/right3-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## 数据访问

- `entity/User` 对应 `t_user` 表；表名不用 `user`，因为它是 SQL 保留字。
- `mapper/UserMapper` 继承 MyBatis-Plus 的 `BaseMapper<User>`，单表增删改查无需手写 SQL；启动类上的 `@MapperScan("com.right3.mapper")` 负责扫描。
- 字段使用下划线命名（如 `password_hash`），由 MyBatis-Plus 自动映射到驼峰属性（`passwordHash`）。
- 密码字段只存 BCrypt 哈希：注册时由 `PasswordConfig` 里的 `BCryptPasswordEncoder` 加密，接口统一返回 `UserVO`，不会带出 `passwordHash`。

## 统一响应格式

所有接口都返回 `{ code, message, data }` 三段结构，HTTP 状态码与 `code` 保持一致：

| code | 含义 |
| --- | --- |
| 200 | 成功 |
| 400 | 请求参数有误 |
| 401 | 未登录、登录失败或 Token 已过期 |
| 403 | 没有权限执行该操作 |
| 404 | 请求的资源不存在 |
| 405 | 请求方法不支持 |
| 409 | 资源已存在（如用户名重复） |
| 500 | 服务器内部错误 |

控制器直接返回 `Result<T>`：

```java
return Result.ok(data);                       // 成功
return Result.fail(ResultCode.NOT_FOUND);     // 失败，用枚举文案
```

业务上可预期的错误直接抛 `BusinessException`，例如：

```java
throw new BusinessException("手机号已注册");
throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
```

## 用户注册

`POST /api/auth/register`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `username` | string | 是 | 3-20 位，字母开头，只能包含字母、数字和下划线 |
| `password` | string | 是 | 8-32 个字符，服务端只存 BCrypt 哈希 |
| `nickname` | string | 否 | 最长 20 个字符，不传时默认等于用户名 |

请求示例：

```json
{"username": "alice", "password": "secret123", "nickname": "爱丽丝"}
```

成功响应（200）：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "alice",
    "nickname": "爱丽丝",
    "avatarUrl": null,
    "status": 1,
    "createdAt": "2026-11-03T21:07:41.359603"
  }
}
```

返回数据里没有密码字段；数据库 `password_hash` 列存的是 BCrypt 哈希，不保存明文。

失败场景：

| 场景 | HTTP / code | message |
| --- | --- | --- |
| 用户名或密码不合法 | 400 | 具体字段提示，如「密码长度需为 8-32 个字符」 |
| 用户名已存在（含并发注册） | 409 | 用户名已被注册 |

## 用户登录与 JWT

`POST /api/auth/login`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `username` | string | 是 | 登录账号 |
| `password` | string | 是 | 明文密码，服务端用 BCrypt 校验，不落库 |

请求示例：

```json
{"username": "alice", "password": "secret123"}
```

成功响应（200）：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "user": {
      "id": 1,
      "username": "alice",
      "nickname": "爱丽丝",
      "avatarUrl": null,
      "status": 1,
      "createdAt": "2026-11-03T21:07:41.359603"
    }
  }
}
```

- Token 用 HS256 签发，`sub` 是用户 id，另带 `username` 声明便于排查；前端后续请求放在 `Authorization: Bearer <token>` 请求头里，由下文「Token 鉴权」的拦截器校验。
- 账号不存在和密码错误都返回同样的 401「用户名或密码错误」，避免被用来枚举账号；登录也不复用注册的用户名格式校验，格式不对同样是 401 而不是 400。
- 凭据正确但账号被禁用时返回 403。
- 登录成功后不更新数据库，也不返回 `passwordHash`。

JWT 配置在 `application.yml`，生产环境用环境变量覆盖密钥：

```yaml
right3:
  jwt:
    secret: ${RIGHT3_JWT_SECRET:right3-dev-only-secret-change-me-please-2026}
    expire: 2h
```

`secret` 至少要 32 字节，否则启动时 `Keys.hmacShaKeyFor` 会直接抛 `WeakKeyException`，避免带着弱密钥上线。

## Token 鉴权

除 `POST /api/auth/register`、`POST /api/auth/login` 和 `GET /api/health` 外，所有 `/api/**` 接口都要求请求头带 Token：

```bash
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/auth/me
```

`AuthInterceptor` 在 `WebConfig` 里注册，处理流程：

1. 取 `Authorization` 头，要求 `Bearer ` 前缀（大小写不敏感）；
2. 用 `JwtService.parse` 校验签名与有效期；
3. 把用户 id、用户名写入 request attribute，Controller 用 `@RequestAttribute` 取用。

没带 Token、格式不对、签名错误、已过期一律返回 401「未登录或登录已过期」，不区分具体原因；token 有效但用户已删除返回 401，账号被禁用返回 403。

### 获取当前用户

`GET /api/auth/me`

请求头：`Authorization: Bearer <token>`

成功响应（200）与注册接口的 `data` 结构一致，不包含密码字段：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "alice",
    "nickname": "爱丽丝",
    "avatarUrl": null,
    "status": 1,
    "createdAt": "2026-11-03T21:07:41.359603"
  }
}
```

每次请求都会回库确认用户状态，所以 token 签发后被删除或禁用的账号会立即失效。

## 个人资料

`PUT /api/users/me`

请求头：`Authorization: Bearer <token>`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `nickname` | string | 否 | 最长 20 个字符，不传表示不修改 |
| `avatarUrl` | string | 否 | 最长 255 个字符，不传表示不修改，传空字符串表示清空 |

请求示例：

```json
{"nickname": "爱丽丝", "avatarUrl": "https://example.com/avatar.png"}
```

成功响应（200）返回更新后的完整用户信息，结构与「获取当前用户」一致。只会更新请求里出现的字段；用户名、账号状态等字段不对外开放修改。

失败场景：

| 场景 | HTTP / code | message |
| --- | --- | --- |
| 两个字段都没传 | 400 | 没有需要更新的内容 |
| 昵称为空白 | 400 | 昵称不能为空 |
| 字段超长 | 400 | 具体字段提示 |
| 未登录 / token 失效 | 401 | 未登录或登录已过期 |
| 账号被禁用 | 403 | 账号已被禁用，请联系管理员 |

## 修改密码

`PUT /api/users/me/password`

请求头：`Authorization: Bearer <token>`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `oldPassword` | string | 是 | 当前密码，服务端用 BCrypt 校验 |
| `newPassword` | string | 是 | 新密码，8-32 个字符，入库前重新做 BCrypt 哈希 |

请求示例：

```json
{"oldPassword": "secret123", "newPassword": "newSecret456"}
```

成功响应（200）：`{"code":200,"message":"操作成功","data":null}`。

失败场景：

| 场景 | HTTP / code | message |
| --- | --- | --- |
| 原密码错误 | 400 | 原密码不正确 |
| 新旧密码相同 | 400 | 新密码不能与原密码相同 |
| 新密码长度不合法 | 400 | 密码长度需为 8-32 个字符 |
| 未登录 / token 失效 | 401 | 未登录或登录已过期 |
| 账号被禁用 | 403 | 账号已被禁用，请联系管理员 |

JWT 是无状态的，已签发的 token 在有效期内仍然可用，修改密码不会让旧 token 立即失效；如需强制下线，需要在 JWT 之外增加吊销机制。

## 打卡接口

所有接口都需要 `Authorization: Bearer <token>`。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/checkin/submit` | 提交当天打卡，body `{"emotion":"happy","content":"..."}` |
| GET | `/api/checkin/list` | 当前用户的打卡记录，按日期倒序 |

一天只能打卡一次，重复提交返回 400「今天已经打过卡啦，明天再来吧～」。

## 音瓶接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/bottles/drop` | 投递音瓶，body `{"emotion":"calm","content":"..."}` |
| GET | `/api/bottles/draw` | 随机捞一个别人的未捞音瓶 |
| POST | `/api/bottles/reply` | 回复自己捞到的音瓶，body `{"bottleId":1,"content":"..."}` |
| GET | `/api/bottles/replies` | 查看自己投递的音瓶收到的回复 |

- 捞瓶使用「随机查询 + 条件原子更新」，并发下不会重复捞到同一瓶。
- 回复会校验归属：未捞取的瓶子返回 400，非本人捞取的瓶子返回 403。

## 全局异常处理

`GlobalExceptionHandler` 统一收敛以下异常，前端不会看到 Whitelabel 页面或堆栈：

- `BusinessException` — 业务异常，按自带的 code 与文案返回
- `MethodArgumentNotValidException` — `@RequestBody` 上的 `@Valid` 校验失败
- `HandlerMethodValidationException` / `ConstraintViolationException` — 查询参数、路径参数校验失败
- `HttpMessageNotReadableException` — 请求体缺失或不是合法 JSON
- `MissingServletRequestParameterException` — 缺少必填查询参数
- `NoResourceFoundException` — 路径不存在，返回 404
- `HttpRequestMethodNotSupportedException` — 请求方法不支持，返回 405
- 其它异常 — 记完整堆栈，前端只收到 500 的通用提示

## 测试

```bash
mvn test
```

覆盖统一响应结构、上面列出的异常分支、基于 H2 的 `UserMapper` 增删改查与用户名唯一约束，以及注册接口的成功、重复用户名、参数校验和密码哈希入库；登录接口的成功签发、token 可解析、密码错误 / 用户不存在统一 401、禁用账号 403 和参数校验；鉴权拦截器的有效 token、缺 token、非 Bearer 方案、乱码、过期、他签 token、禁用 / 删除用户和公开路径放行；个人资料接口的完整更新、部分更新、清空头像、用户名不可修改、参数校验、未登录与禁用账号；修改密码的成功换密、旧密码失效、原密码错误、新旧相同和长度校验；OpenAPI JSON 的接口收录、Bearer 鉴权方案和 Swagger UI 可访问性。

## 打包

```bash
mvn clean package
java -jar target/right3-backend-0.0.1-SNAPSHOT.jar
```

## 目录结构

```
backend
├── sql/schema-mysql.sql              MySQL 建表脚本
└── src
    ├── main
    │   ├── java/com/right3
    │   │   ├── Right3Application.java
    │   │   ├── common/                统一响应与业务异常
    │   │   │   ├── Result.java
    │   │   │   ├── ResultCode.java
    │   │   │   └── BusinessException.java
    │   │   ├── config/
    │   │   │   ├── PasswordConfig.java      BCrypt 密码加密 Bean
    │   │   │   ├── JwtConfig.java           启用 JWT 配置绑定
    │   │   │   ├── JwtProperties.java       密钥与有效期
    │   │   │   ├── OpenApiConfig.java       Swagger 文档与 Bearer 鉴权方案
    │   │   │   └── WebConfig.java           注册鉴权拦截器
    │   │   ├── controller/
    │   │   │   ├── AuthController.java      注册 / 登录 / 当前用户接口
    │   │   │   ├── UserController.java      个人资料与修改密码接口
    │   │   │   └── HealthController.java
    │   │   ├── dto/
    │   │   │   ├── RegisterRequest.java     注册请求体与校验规则
    │   │   │   ├── LoginRequest.java        登录请求体
    │   │   │   ├── UpdateProfileRequest.java 更新资料请求体
    │   │   │   └── ChangePasswordRequest.java 修改密码请求体
    │   │   ├── entity/User.java
    │   │   ├── exception/GlobalExceptionHandler.java
    │   │   ├── mapper/UserMapper.java
    │   │   ├── security/
    │   │   │   ├── JwtService.java          JWT 签发与解析
    │   │   │   └── AuthInterceptor.java     Bearer Token 鉴权拦截器
    │   │   ├── service/UserService.java     注册 / 登录 / 资料 / 密码业务逻辑
    │   │   └── vo/
    │   │       ├── UserVO.java              返回给前端的用户信息（不含密码）
    │   │       └── LoginVO.java             登录返回的 token 与用户信息
    │   └── resources
    │       ├── application.yml
    │       ├── application-local.yml  H2 本地配置
    │       ├── application-mysql.yml  MySQL 配置
    │       └── db/schema-h2.sql       H2 建表脚本
    └── test/java/com/right3
        ├── config/OpenApiDocsTest.java          文档接口与鉴权方案
        ├── controller/AuthControllerTest.java
        ├── controller/AuthInterceptorTest.java
        ├── controller/UserControllerTest.java
        ├── exception/GlobalExceptionHandlerTest.java
        └── mapper/UserMapperTest.java
```
