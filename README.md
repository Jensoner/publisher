## 购物商城后端（Spring Boot）使用文档

### 项目简介
基于 Spring Boot 3 的电商后端，包含用户认证（JWT）、微信小程序登录、商品与分类、订单、文件上传（阿里云 OSS）、WebSocket 消息、Redis 缓存、MyBatis-Plus 持久化与 Swagger 文档。

### 技术栈
- Spring Boot 3.5.x、Java 21
- MyBatis-Plus、MySQL 8
- Redis（lettuce）、JWT（jjwt）
- WebFlux WebClient（调用微信接口）
- 阿里云 OSS SDK
- Spring WebSocket（STOMP）
- springdoc-openapi（Swagger UI）

### 目录结构（关键）
- `src/main/resources/application.yml`：核心配置（DB/Redis/JWT/Swagger/CORS/OSS/微信）
- `com.end.config`：安全、Web、Redis、WebSocket 配置
- `com.end.controller`：接口层（如 `AuthController`、`UploadController`）
- `com.end.interceptor.AuthInterceptor`：`@RequireAuth` 鉴权拦截
- `com.end.service.impl.OssServiceImpl`：OSS 上传与删除
- `com.end.service.impl.WechatServiceImpl`：微信登录 `code2session`
- `com.end.util.JwtUtil`：JWT 生成与校验

### 运行条件
- JDK 21+
- Maven 3.8+
- MySQL 8（已创建库且可连接）
- Redis 服务可用

### 快速开始
1) 克隆项目并进入目录
2) 配置数据库与缓存
   - 创建数据库（默认名 `mall`，可在 `application.yml` 中修改）
   - 确保 Redis 可用，修改 `spring.data.redis` 连接信息
3) 配置密钥与外部服务
   - 在 `application.yml` 中填充以下配置：
     - `jwt.secret`、`jwt.expiration`
     - `wechat.app.id`、`wechat.app.secret`
     - `aliyun.oss.bucket-name`、`aliyun.oss.endpoint`、`aliyun.oss.access-key-id`、`aliyun.oss.access-key-secret`
4) 启动
```bash
mvn spring-boot:run
```
或打包运行：
```bash
mvn -DskipTests package && java -jar target/end-0.0.1-SNAPSHOT.jar
```

### 访问地址
- 接口前缀：`/api`（由 `server.servlet.context-path=/api` 决定）
- Swagger UI：`/swagger-ui.html`（如本地 `http://localhost:8080/api/swagger-ui.html`）
- OpenAPI 文档：`/api-docs`（`http://localhost:8080/api/api-docs`）
- WebSocket 端点：`/ws`

### 配置说明（application.yml）
```yaml
spring:
  server:
    port: 8080
    servlet:
      context-path: /api
  datasource: # MySQL 连接
  data:
    redis:   # Redis 连接

jwt:
  secret: <必填，长度足够的 HMAC 密钥>
  expiration: 86400000 # 毫秒，示例为 1 天

springdoc:  # Swagger

cors:       # CORS 放行来源/方法

wechat:
  app:
    id: <必填-微信小程序AppID>
    secret: <必填-微信小程序AppSecret>

aliyun:
  oss:
    bucket-name: <必填>
    endpoint: <必填，例如 oss-cn-hangzhou.aliyuncs.com>
    access-key-id: <必填>
    access-key-secret: <必填>
```

### 鉴权机制与用法
- 基于注解 `@RequireAuth` 控制接口是否需要登录。类或方法上标注即生效。
- 鉴权通过 `AuthInterceptor` 读取 `Authorization: Bearer <token>` 请求头，使用 `JwtUtil` 验证。
- 登录成功后服务返回 `token`，前端在后续请求中携带该头。

### 微信小程序登录
- 接口：`POST /api/auth/wechatLogin`
- 请求体：
```json
{ "code": "wx.login 返回的临时 code" }
```
- 返回示例：
```json
{ "code":200, "message":"登录成功", "data": {"token":"...","userId":1,"username":"...","avatar":"..."} }
```
- 实现说明：
  - `WechatServiceImpl#getOpenidByCode` 调用微信 `jscode2session` 接口获取 `openid`
  - 首登自动建用户，生成 JWT 返回

### 文件上传（阿里云 OSS）
- 所有接口需登录（`UploadController` 标注了 `@RequireAuth`）
- 单图上传：`POST /api/upload/image`，`form-data` 字段名 `file`
- 多图上传：`POST /api/upload/images`，`form-data` 数组字段名 `files`
- 返回为公网可访问 URL（形如 `https://<bucket>.<endpoint>/<key>`）

示例（curl）：
```bash
curl -H "Authorization: Bearer <token>" \
     -F file=@/path/to/1.png \
     http://localhost:8080/api/upload/image
```

### WebSocket（STOMP）
- 端点：`/ws`
- 代理前缀：`/topic`、`/queue`
- 发送前缀：`/app`
- 用户目的地：`/user`

### 申请与配置阿里云 OSS 密钥
1) 注册/登录阿里云控制台
2) 开通对象存储 OSS，创建 Bucket
   - 记录并设置：`Bucket Name`、`Region`（用于确定 `endpoint`）
   - `endpoint` 示例：华东1（杭州）`oss-cn-hangzhou.aliyuncs.com`
3) 访问“访问控制 RAM”，创建并启用 `AccessKey`（`AccessKeyId`/`AccessKeySecret`）
   - 建议：为应用创建最小权限的 RAM 用户，绑定策略如 `AliyunOSSFullAccess` 或更细粒度自定义策略
4) 在 `application.yml` 中配置：
   - `aliyun.oss.bucket-name`
   - `aliyun.oss.endpoint`
   - `aliyun.oss.access-key-id`
   - `aliyun.oss.access-key-secret`
5) 若需自定义域名或 CDN，请在 OSS 控制台完成绑定与回源设置

注意：生产环境请勿将密钥明文提交仓库，推荐使用环境变量或配置中心（例如 Spring Profile + 容器环境变量挂载）。

### 申请与配置微信小程序密钥
1) 登录“微信公众平台-小程序”并创建小程序，获取 `AppID` 与 `AppSecret`
2) 在“开发-开发管理-开发设置”配置：
   - `request` 合法域名：`https://api.weixin.qq.com`（必需）以及你的后端域名（HTTPS）
   - `socket`/`uploadFile`/`downloadFile` 合法域名按需添加
3) 在 `application.yml` 配置：
   - `wechat.app.id`、`wechat.app.secret`
4) 小程序端调用：
   - 使用 `wx.login()` 获取 `code`
   - 将 `code` 传给后端 `POST /api/auth/wechatLogin`

参考（后端调用微信接口）：
```
GET https://api.weixin.qq.com/sns/jscode2session?appid=${appId}&secret=${appSecret}&js_code=${code}&grant_type=authorization_code
```

### 常见问题（FAQ）
- 401 未授权：检查是否在需要的接口携带 `Authorization: Bearer <token>`，或 JWT 是否过期
- 上传失败：检查 OSS 配置、`bucket` 权限、`endpoint` 与所处 Region 是否匹配
- 微信登录失败：核对 `appId/appSecret` 是否正确，确认小程序合法域名配置
- 数据库表：项目启用了 JPA 的 `ddl-auto:update` 与 MyBatis-Plus，建议在测试环境使用自动建表，生产使用脚本

### 生产部署建议
- 使用不同 profile（如 `application-prod.yml`）隔离生产配置
- 通过环境变量注入敏感配置：`-Dspring.datasource.url=... -Djwt.secret=...`
- 前置网关或 Nginx 配置 HTTPS 与限流；开放 `Swagger` 仅限内网
- 日志级别调整，避免过量日志：`logging.level.com.end=INFO`

### 关键端点速览
- 认证：`POST /api/auth/wechatLogin`
- 上传：`POST /api/upload/image`、`POST /api/upload/images`
- Swagger：`GET /api/swagger-ui.html`
- WebSocket：`/ws`

如需补充业务接口（商品/分类/订单等），可参考对应 `controller/service/mapper` 实现。


