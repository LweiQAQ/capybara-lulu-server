# 水豚噜噜点菜 · 后端服务

两个人的专属点菜小程序的 REST 后端服务，基于 Spring Boot + MyBatis-Plus + MySQL 8 构建，
与小程序端 [`capybara-lulu-miniapp`](https://github.com/LweiQAQ/capybara-lulu-miniapp) 配合使用。

- 技术栈：Spring Boot 2.7 + MyBatis-Plus 3.5 + MySQL 8 + JWT（HS256）
- 接口契约与小程序端 `src/api` 完全一致
- 统一响应体 `{ code, message, data }`，鉴权基于 JWT

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 1.8 |
| Spring Boot | 2.7.18 |
| MyBatis-Plus | 3.5.5 |
| MySQL 驱动 | `com.mysql:mysql-connector-j` 8.0.33 |
| JWT | jjwt 0.11.5 |
| Lombok | 随 Spring Boot 管理 |

## 快速开始

环境要求：JDK 8、Maven 3.6+、MySQL 8。

```bash
# 1. 建库（只需执行一次）
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS lulu DEFAULT CHARSET utf8mb4;"

# 2. 修改数据库账号：src/main/resources/application.yml 的 spring.datasource

# 3. 启动（启动时自动执行 db/schema.sql + db/data.sql，脚本可重复执行）
mvn spring-boot:run
```

打包运行：

```bash
mvn clean package
java -jar target/shuiba-lulu-server-1.0.0.jar
```

启动后服务地址为 `http://localhost:8080/api`。

## 配置项

`src/main/resources/application.yml`：

```yaml
server:
  port: 8080
  servlet:
    context-path: /api         # 所有接口都挂载在 /api 之下
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lulu?...
    username: root
    password: root             # 生产环境请改用环境变量注入
lulu:
  jwt:
    secret: 至少32位字符         # HS256 要求 >= 256 bit，生产务必更换
    ttl-seconds: 2592000       # 令牌有效期，默认 30 天
  admin-openid: lulu-admin     # 该 openid 自动成为管理员
  wechat:
    app-id: ''                 # 微信小程序 AppID
    app-secret: ''             # 微信小程序 AppSecret
```

- `spring.sql.init` 开机自动执行 `classpath:db/schema.sql`（`IF NOT EXISTS`）与 `db/data.sql`（`INSERT IGNORE`），可安全重复执行。
- `lulu.wechat.app-id` / `app-secret` 未配置时，微信登录不可用，本地联调请使用 `POST /auth/dev-login`。

## 统一响应体

```json
{ "code": 200, "message": "ok", "data": {} }
```

- 成功：HTTP 200，`code: 200`，`data` 为业务数据
- 失败：HTTP 状态码与 `code` 一致（400 / 401 / 403 / 404 / 500），`message` 为提示文案，`data` 为 `null`
- 参数校验失败返回 400，未捕获异常返回 500（由 `GlobalExceptionHandler` 统一处理）

## 鉴权

- 令牌：JWT（HS256），请求头 `Authorization: Bearer <token>`（兼容 `token` 头）
- 未携带令牌 → 游客（`role: user`），只读接口可用；写操作 / 订单流转需要 `admin`，否则返回 403
- 本地联调：`POST /api/auth/dev-login {"role":"admin"}`
- 正式登录：`POST /api/auth/wechat {"code":"..."}`，由 `wx.login` 的 `code` 换取 openid

## 接口一览

> 以下路径均含 `context-path` 前缀 `/api`。

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/health` | 健康检查 | 公开 |
| GET | `/api/categories` | 分类列表 | 公开 |
| POST | `/api/auth/wechat` | 微信登录，返回 `{token,user}` | 公开 |
| POST | `/api/auth/dev-login` | 本地联调登录 | 公开 |
| GET | `/api/users/me` | 当前用户 `{id,nickname,role}` | 公开 |
| GET | `/api/dishes` | 菜品列表，可带 `?enable=true` | 公开 |
| POST | `/api/dishes` | 新增菜品 | 管理员 |
| PUT | `/api/dishes/{id}` | 更新菜品（仅更新传入字段） | 管理员 |
| PUT | `/api/dishes/{id}/enable` | 上下架 `{enable}` | 管理员 |
| DELETE | `/api/dishes/{id}` | 删除菜品（订单历史保留快照） | 管理员 |
| GET | `/api/orders` | 订单列表，可带 `?status=wait` | 公开 |
| POST | `/api/orders` | 下单 `{items:[{dishId,quantity}],message}` | 公开 |
| GET | `/api/orders/{id}` | 订单详情 | 公开 |
| PUT | `/api/orders/{id}/confirm` | 待确认 → 已确认 | 管理员 |
| PUT | `/api/orders/{id}/finish` | 已确认 → 已完成 | 管理员 |
| GET | `/api/orders/history` | 历史订单，可带 `?month=2026-12` | 公开 |
| GET | `/api/stats/summary` | 统计概览 | 管理员 |

## 数据模型

| 表 | 说明 |
| --- | --- |
| `dish` | 菜品：`id`(雪花) `name` `category` `minutes` `note` `image` `enable` `icon` |
| `order_info` | 订单：`id`(雪花) `nickname` `user_id` `status` `message` `created_at` |
| `order_item` | 明细：`order_id` `dish_id` `name`(快照) `minutes`(快照) `quantity` |
| `app_user` | 用户：`id` `nickname` `role` `openid`(唯一) |

- 订单 / 菜品主键使用 MyBatis-Plus 雪花 ID（`IdType.ASSIGN_ID`），JSON 中序列化为**字符串**，与小程序端 `id: string` 对齐。
- `order_info.created_at` 为 `DATETIME`，对外输出为**毫秒时间戳**，与小程序端 `createdAt: number` 对齐。

## 目录结构

```
src/main/java/com/lulu/
  LuluApplication.java          入口（@MapperScan、@ConfigurationPropertiesScan）
  common/                       ApiResponse / BizException / GlobalExceptionHandler
  config/                       MybatisPlusConfig / WebConfig / *Properties
  security/                     JwtUtil / AuthInterceptor / UserContext / CurrentUser
  entity/                       Dish / OrderInfo / OrderItem / AppUser
  mapper/                       MyBatis-Plus BaseMapper
  dto/                          请求与视图对象
  service/                      DishService / OrderService / UserService / AuthService / WechatService
  controller/                   Auth / User / Dish / Order / Meta
src/main/resources/
  application.yml
  db/schema.sql                 建表（IF NOT EXISTS，可重复执行）
  db/data.sql                   种子菜品（INSERT IGNORE，可重复执行）
```

## 自测

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/dishes

# 取管理员令牌
curl -X POST http://localhost:8080/api/auth/dev-login \
  -H "Content-Type: application/json" -d '{"role":"admin"}'

# 下单
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"items":[{"dishId":"1","quantity":2}],"message":"少辣"}'
```

## 相关仓库

- 小程序端：[`capybara-lulu-miniapp`](https://github.com/LweiQAQ/capybara-lulu-miniapp)
- 后端服务：[`capybara-lulu-server`](https://github.com/LweiQAQ/capybara-lulu-server)

## 待办

- 图片上传接口（替换小程序端 `uni.saveFile` 本地保存）
- 把 `lulu.jwt.secret`、数据库密码改为环境变量注入
- 生产环境启用 HTTPS 并配置合法域名