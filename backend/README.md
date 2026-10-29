# right3-backend

Right3 情绪陪伴小程序后端服务（Spring Boot 3 + JDK 21 + Maven）。

## 环境要求

- JDK 21
- Maven 3.9+

## 本地运行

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

## 统一响应格式

所有接口都返回 `{ code, message, data }` 三段结构，HTTP 状态码与 `code` 保持一致：

| code | 含义 |
| --- | --- |
| 200 | 成功 |
| 400 | 请求参数有误 |
| 401 | 未登录或登录已过期（Token 鉴权阶段启用） |
| 403 | 没有权限执行该操作 |
| 404 | 请求的资源不存在 |
| 405 | 请求方法不支持 |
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

覆盖统一响应结构和上面列出的异常分支。

## 打包

```bash
mvn clean package
java -jar target/right3-backend-0.0.1-SNAPSHOT.jar
```

## 目录结构

```
backend
└── src
    ├── main
    │   ├── java/com/right3
    │   │   ├── Right3Application.java
    │   │   ├── common/                统一响应与业务异常
    │   │   │   ├── Result.java
    │   │   │   ├── ResultCode.java
    │   │   │   └── BusinessException.java
    │   │   ├── controller/HealthController.java
    │   │   └── exception/GlobalExceptionHandler.java
    │   └── resources/application.yml
    └── test/java/com/right3/exception/GlobalExceptionHandlerTest.java
```
