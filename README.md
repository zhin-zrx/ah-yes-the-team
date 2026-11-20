# 啊对对队小组项目

情绪陪伴应用：情绪打卡、漂流音瓶、情绪周报、打卡足迹、个人资料与我的回复。

## 小组成员与分工

| 成员 | 学号 | 负责模块 |
| --- | --- | --- |
| 郑睿昕 | — | 成员 1：后端基础、用户实体与注册 / 登录 / JWT 鉴权 |
| 任芮莹 | 202531116020053 | 成员 2：前端基础、登录注册页、全局 Axios 请求拦截器 |
| 温馨 | 202531116020315 | 成员 3：后端打卡 / 音瓶实体与接口、随机匹配与回复算法 |
| 孙靓遥 | — | 成员 4：前端音瓶投递 / 接收页面与预制回复 |
| 宋微 | 202531116020030 | 成员 5：前端情绪打卡、周报、足迹、分享海报与首页 |
| 熊慧茹 | 202531120011097 | 成员 6：公共组件、主题变量、CI/CD 与自动化测试 |

> 郑睿昕、孙靓遥的学号请按实际情况补充。

## 功能

- **账号**：注册、登录、JWT 鉴权、个人资料、修改密码
- **情绪打卡**：日历拼贴、情绪贴纸、当天防重、打卡列表
- **漂流音瓶**：投递、随机捞取、预制回复、查看收到的回复
- **情绪复盘**：ECharts 周报、打卡足迹、分享海报
- **首页**：今日心情、本周概览、全部功能入口

## 技术栈

- 前端：Vue 3 + Vite + Vue Router + Pinia + ECharts
- 后端：Spring Boot 3 + MyBatis-Plus + JWT + H2 / MySQL
- 测试：Vitest + @vue/test-utils；JUnit 5 + MockMvc
- CI/CD：Gitee Go（`.workflow/ci.yml`）、GitHub Actions（`.github/workflows/ci.yml`）

## 本地运行

环境要求：Node.js 20+、JDK 21、Maven 3.9+。

### 后端

默认使用 `local` profile：内嵌 H2 内存库，启动时自动建表，**应用重启后数据清空**。

```bash
cd backend
mvn spring-boot:run
```

健康检查：<http://localhost:8080/api/health>  
接口文档：<http://localhost:8080/swagger-ui.html>

### 前端

```bash
npm install
npm run dev
```

打开 <http://localhost:5173>。`vite.config.js` 已把 `/api` 代理到 `http://localhost:8080`；如果后端不在本机，修改 `server.proxy['/api'].target`。

首次使用先注册账号；H2 重启后需要重新注册。

## 测试与构建

```bash
# 前端：26 个用例（路由、打卡数据、公共组件、接口契约）
npm run test

# 后端：51 个用例（注册登录、JWT、资料、打卡、音瓶归属校验等）
cd backend && mvn test

# 生产构建
npm run build
cd backend && mvn clean package
```

## 接口与后端说明

后端接口契约、统一响应格式、鉴权规则和数据库脚本见 [`backend/README.md`](backend/README.md)。

## 部署提示

前端 `npm run build` 后需要把 `/api` 反向代理到后端，示例配置见 [`deploy/nginx.conf.example`](deploy/nginx.conf.example)。

后端生产环境启动示例：

```bash
export RIGHT3_JWT_SECRET='至少32字节的随机密钥'
export DB_HOST=localhost DB_PORT=3306 DB_NAME=right3 \
       DB_USERNAME=root DB_PASSWORD=your-password
java -jar target/right3-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

`prod` profile 会：

- 自动叠加 `mysql` 数据源（先执行 `backend/sql/schema-mysql.sql`）
- 关闭 H2 控制台和 Swagger
- 强制要求 `RIGHT3_JWT_SECRET`，没有配置会直接启动失败

## 已知限制

- 本地 H2 重启后数据清空，正式演示请使用 MySQL。
- JWT 是无状态的，修改密码后旧 token 在有效期内仍可用；如需强制下线，需要额外实现吊销机制。
- 音瓶回复已校验「只有捞到瓶子的人能回复」，但同一个瓶子目前允许被重复回复。
