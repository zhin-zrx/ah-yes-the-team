# 单容器部署：前端 dist 打进 Spring Boot，一个端口同时提供页面和 /api
# 适用于 Render / Koyeb / ClawCloud 等支持 Dockerfile 的平台

# 1. 构建前端
FROM node:22-alpine AS web
WORKDIR /web
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# 2. 构建后端，并把前端产物放进 static
FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /build
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=web /web/dist ./src/main/resources/static
RUN mvn -B -q -DskipTests package

# 3. 运行
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=api /build/target/right3-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# 适配平台注入的 PORT 环境变量；容器内存较小时让 JVM 按比例设置堆
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:MaxMetaspaceSize=128m -Xss512k -XX:+UseSerialGC"
CMD ["java", "-jar", "app.jar"]
