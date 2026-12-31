# 水豚噜噜点菜 · 后端服务

支持「家庭组」的点菜小程序 REST 后端，基于 Spring Boot + MyBatis-Plus + MySQL 8 构建，
与小程序端 [`capybara-lulu-miniapp`](https://github.com/LweiQAQ/capybara-lulu-miniapp) 配合使用。

- 微信一键登录 → 创建 / 加入家庭组 → 组内点菜
- 组长（创建组的人）管理菜品、审核与移除成员、流转订单；成员只能点菜下单
- 菜品与订单**按家庭组隔离**，组与组之间互不可见
- 成员下单后，可向组长推送微信订阅消息（需配置模板，可选）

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

# 3. 启动（启动时自动执行 db/schema.sql，可重复执行）
mvn spring-boot:run
```

打包运行：

```bash
mvn clean package
java -jar target/shuiba-lulu-server-1.0.0.jar
```

启动后服务地址为 `http://localhost:8080/api`。

> **破坏性升级提示**：v2 起 `dish` / `order_info` 增加 `group_id`，`app_user` 移除 `role`；
> 随后 `app_user.nickname` 允许为空并新增 `app_user.avatar`（头像以本地文件保存）。
> 已经存在旧表结构的数据库，请先执行一次 `src/main/resources/db/migration-v2.sql`；
> 若不需要保留旧数据（历史均为测试数据），直接删库重建即可。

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
  wechat:
    app-id: '${WECHAT_APP_ID:}'          # 微信小程序 AppID（建议用环境变量注入）
    app-secret: '${WECHAT_APP_SECRET:}'  # 微信小程序 AppSecret（建议用环境变量注入）
    order-template-id: ''      # 订单通知订阅消息模板 ID，留空则不发送
    miniprogram-state: developer  # 订阅消息跳转版本：developer / trial / formal
```

- `spring.sql.init` 开机自动执行 `classpath:db/schema.sql`（`IF NOT EXISTS`，可重复执行）。
- `lulu.wechat.app-id` / `app-secret` 未配置时，微信登录不可用；本地联调请使用 `POST /auth/dev-login`。

## 统一响应体

```json
{ "code": 200, "message": "ok", "data": {} }
```

- 成功：HTTP 200，`code: 200`，`data` 为业务数据
- 失败：HTTP 状态码与 `code` 一致（400 / 401 / 403 / 404 / 500），`message` 为提示文案，`data` 为 `null`

## 鉴权

- 令牌：JWT（HS256），请求头 `Authorization: Bearer <token>`（兼容 `token` 头）
- JWT 只保存用户 ID；**所属组与组内角色**由 `SessionService` 在每次请求时实时从数据库解析，
  因此「审核通过 / 被移除 / 组被解散」会立即生效，无需等待令牌过期
- 权限分级
  - 未登录 → 401（`请先登录`）
  - 已登录但未归入任何组 → 403（`请先创建或加入家庭组`）
  - 非组长执行写操作 → 403（`需要组长权限`）
- 本地联调：`POST /api/auth/dev-login {"role":"admin"}`

## 接口一览

> 以下路径均含 `context-path` 前缀 `/api`。
> 「组长」= 该家庭成员拓扑中的 owner；「成员」= 已通过审核的普通成员。

### 登录 / 用户
| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/auth/wechat` | 微信登录，返回 `{token,user}` | 公开 |
| POST | `/api/auth/dev-login` | 本地联调登录 | 公开 |
| GET | `/api/users/me` | 当前用户 + 所属组 + 待审核组信息 | 公开 |
| PUT | `/api/users/me/nickname` | 设置昵称 `{nickname}`（1–16 字），返回最新用户 | 登录 |
| POST | `/api/users/me/avatar` | 上传头像（multipart 字段 `file`），返回 `{url}` | 登录 |

### 家庭组
| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/groups` | 创建家庭组，创建者成为组长 | 登录 |
| GET | `/api/groups/current` | 当前已加入的家庭组 | 登录 |
| PUT | `/api/groups/current` | 修改组名 | 组长 |
| DELETE | `/api/groups/current` | 解散组（成员回到未组状态，组数据归档） | 组长 |
| POST | `/api/groups/join` | `{code}` 凭 6 位邀请码申请加入 | 登录 |
| DELETE | `/api/groups/join` | 撤销自己的加入申请 | 登录 |
| GET | `/api/groups/members` | 成员 + 待审核列表 | 组长 |
| PUT | `/api/groups/members/{userId}/approve` | 通过申请 | 组长 |
| PUT | `/api/groups/members/{userId}/reject` | 拒绝申请 | 组长 |
| DELETE | `/api/groups/members/{userId}` | 移出成员 | 组长 |

### 菜品（自动按本组过滤）
| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/dishes` | 本组菜品列表，可带 `?enable=true` | 成员 |
| POST | `/api/dishes` | 新增菜品 | 组长 |
| PUT | `/api/dishes/{id}` | 更新菜品（仅更新传入字段） | 组长 |
| PUT | `/api/dishes/{id}/enable` | 上下架 `{enable}` | 组长 |
| DELETE | `/api/dishes/{id}` | 删除菜品（订单历史保留快照） | 组长 |

### 订单（自动按本组过滤）
| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/orders` | 本组订单列表，可带 `?status=wait`（含下单人） | 成员 |
| POST | `/api/orders` | 下单 `{items:[{dishId,quantity}],message}`，成功后通知组长 | 成员 |
| GET | `/api/orders/{id}` | 订单详情 | 成员 |
| PUT | `/api/orders/{id}/confirm` | 待确认 → 已确认 | 组长 |
| PUT | `/api/orders/{id}/finish` | 已确认 → 已完成 | 组长 |
| GET | `/api/orders/history` | 历史订单，可带 `?month=2026-12` | 成员 |

### 元信息
| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/health` | 健康检查 | 公开 |
| GET | `/api/categories` | 分类列表 | 公开 |
| GET | `/api/stats/summary` | 本组统计概览 | 组长 |

## 数据模型

| 表 | 说明 |
| --- | --- |
| `app_user` | 用户：`id`(雪花) `nickname`(可空) `openid` `avatar`（相对路径，可空；角色不再全局存储） |
| `family_group` | 家庭组：`id`(雪花) `name` `invite_code`(唯一) `owner_id` |
| `group_member` | 成员关系：`group_id` `user_id`(唯一) `role`(owner/member) `status`(pending/approved) |
| `dish` | 菜品：`id`(雪花) `group_id` `name` `category` `minutes` `note` `image` `enable` `icon` |
| `order_info` | 订单：`id`(雪花) `group_id` `nickname` `user_id` `status` `message` `created_at` |
| `order_item` | 明细：`order_id` `dish_id` `name`(快照) `minutes`(快照) `quantity` |

- 「一个用户同一时间只属于一个组」由 `group_member.uk_user` 唯一约束保证。
- 菜品 / 订单主键使用雪花 ID，JSON 中序列化为**字符串**，与小程序端 `id: string` 对齐。
- `order_info.created_at` 为 `DATETIME`，对外输出为**毫秒时间戳**，与小程序端 `createdAt: number` 对齐。

## 订单通知（微信订阅消息）

- 触发时机：成员下单成功后，**事务提交后异步**向组长推送，失败不影响下单。
- 前置条件：小程序在微信公众平台申请「订阅消息」模板，拿到模板 ID 填入 `lulu.wechat.order-template-id`，
  并配置 `app-id` / `app-secret`。
- **一次性订阅限制**：组长授权一次只能收到一条消息。小程序端在「我的」页提供「开启订单提醒」入口，
  组长每次点击即补充一次接收额度；额度用尽时通知失败。
- 降级方案：通知失败不影响用户体验，小程序内「订单」页以红点提示待处理订单。
- 模板字段（`data` 键名需与模板一致）：`thing1` 组名、`thing2` 菜品概况、`thing3` 下单人、`time4` 下单时间。
- `miniprogram-state` 建议本地联调设 `developer`，正式环境设 `formal`。

## 文件上传（头像）

- 端点：`POST /api/users/me/avatar`（multipart 字段名 `file`，仅限 `image/*`，单文件 ≤ 2MB）。
- 存储：保存到服务本地 `uploads/avatar/`（相对启动目录），文件名 `{userId}-{uuid}.{ext}`，返回相对路径 `/files/avatar/xxx.png`。
- 访问：由 `WebConfig` 把 `uploads/` 映射为静态资源 `GET /files/**`（**位于根路径，不在 `/api` 之下**）。
- 数据库：`app_user.avatar` 存相对路径；上传新头像时会删除同一 `uploads/` 目录下的旧文件。
- 小程序端：登录后用 `<button open-type="chooseAvatar">` 选图并上传，展示时用 `mediaUrl()` 拼接完整地址。
- `uploads/` 已加入 `.gitignore`，不随仓库提交；生产环境请改为对象存储或挂载持久卷。

## 目录结构
```
src/main/java/com/lulu/
  LuluApplication.java          入口（@MapperScan、@ConfigurationPropertiesScan）
  common/                       ApiResponse / BizException / GlobalExceptionHandler
  config/                       MybatisPlusConfig / WebConfig / *Properties
  security/                     JwtUtil / AuthInterceptor / UserContext / CurrentUser
  entity/                       AppUser / FamilyGroup / GroupMember / Dish / OrderInfo / OrderItem
  mapper/                       MyBatis-Plus BaseMapper + StatsMapper
  dto/                          请求与视图对象
  service/                      SessionService / GroupService / AuthService / WechatService
                                / UserService / DishService / OrderService / FileStorageService
  controller/                   Auth / User / Group / Dish / Order / Meta
src/main/resources/
  application.yml
  db/schema.sql                 建表（IF NOT EXISTS，可重复执行）
  db/migration-v2.sql           旧库升级到家庭组版本（一次性）
  mapper/StatsMapper.xml        按组统计聚合 SQL
```

## 自测

```bash
curl http://localhost:8080/api/health

# 本地联调：取组长令牌
curl -X POST http://localhost:8080/api/auth/dev-login \
  -H "Content-Type: application/json" -d '{"role":"admin"}'

# 创建家庭组（把返回的 token 放进 Authorization）
curl -X POST http://localhost:8080/api/groups \
  -H "Content-Type: application/json" -H "Authorization: Bearer <token>" \
  -d '{"name":"噜噜的小厨房"}'

# 新增菜品
curl -X POST http://localhost:8080/api/dishes \
  -H "Content-Type: application/json" -H "Authorization: Bearer <token>" \
  -d '{"name":"蒜蓉虾","category":"潮汕菜","minutes":20,"icon":"shrimp"}'
```

## 相关仓库

- 小程序端：[`capybara-lulu-miniapp`](https://github.com/LweiQAQ/capybara-lulu-miniapp)
- 后端服务：[`capybara-lulu-server`](https://github.com/LweiQAQ/capybara-lulu-server)

## 待办

- 菜品图片上传接口（头像上传已实现，菜品封面仍走 `image` 字段 / 本地保存）
- 把 `lulu.jwt.secret`、微信 `app-secret`、数据库密码改为环境变量注入
- 生产环境启用 HTTPS 并配置合法域名