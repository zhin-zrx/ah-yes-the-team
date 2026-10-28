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
{"status":"UP","service":"right3-backend","time":"..."}
```

## 打包

```bash
mvn clean package
java -jar target/right3-backend-0.0.1-SNAPSHOT.jar
```

## 目录结构

```
backend
└── src/main
    ├── java/com/right3
    │   ├── Right3Application.java
    │   └── controller/HealthController.java
    └── resources/application.yml
```
