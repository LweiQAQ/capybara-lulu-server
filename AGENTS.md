# AGENTS.md · 水豚噜噜点菜（后端服务）

本文件是本仓库对 AI 编码代理的**强制工作约定**，优先级高于默认行为。违反即视为出错。

## 1. 先出方案，确认后再动手（强制）

每次准备新增 / 修改代码之前，**必须先输出「方案」并等待用户明确确认**。方案至少包含：

1. **改动文件清单**：新增 / 修改 / 删除，逐条列出具体路径。
2. **实现思路**：数据模型（含 DDL 变更）、接口契约、鉴权与状态流转、依赖变化、影响范围。
3. **样式 / 交互方案**：本仓库为纯后端，需说明对应的接口行为、错误码与提示文案，以及对小程序端交互的影响。

输出方案后**停下来等待确认**（如「可以 / 开始 / 动手 / OK」）才能改代码。

**严禁**：
- 方案还没有确认就直接动手改代码；
- 一边描述方案一边改代码。

未被要求的改动不要做，不要顺手重构无关代码。

## 2. 需求不明确，先提问

存在歧义、信息缺失，或存在多种合理实现时，**先提问澄清**，不要自行假设后开做。提问时可给出推荐选项（标注「推荐」）供用户选择。

## 3. 完成后：先给提交信息，再问是否提交

代码改完后：

1. 列出建议的 **git 提交信息文本**（标题 + 必要正文）；
2. 询问用户是否提交；
3. **只有用户明确同意**（如「提交 / 是」）后才执行 `git add` / `commit` / `push`，不得自动提交。

提交信息使用中文，前缀参考：`feat` / `fix` / `docs` / `refactor` / `chore`。只提交与本次任务相关的文件。

## 4. 同步更新文档

每次更新后评估文档是否需要同步，需要时一并修改，至少考虑：

- `README.md`
- `src/main/resources/db/migration-v2.sql` 与 `schema.sql`（数据结构变化时）
- 小程序端 `README.md`（接口契约变化时）

## 5. 验证要求（本机无 Maven）

本机未安装 Maven，依赖已缓存在 `C:\Users\jack\.m2\repository`。用 `javac` 做静态编译校验：

```powershell
# 取 .m2 中每个坐标的最高版本 jar 作为类路径
$repo='C:\Users\jack\.m2\repository'
$all = Get-ChildItem $repo -Recurse -File -Filter *.jar | Where-Object { $_.Name -notmatch '(-sources|-javadoc)\.jar$' }
$best = $all | Group-Object { $_.Directory.Parent.Name } | ForEach-Object { $_.Group | Sort-Object -Property @{Expression={ try { [version]($_.Directory.Name -replace '[^0-9.]','') } catch { [version]'0.0' } }} | Select-Object -Last 1 }
$cp = ($best | ForEach-Object { $_.FullName.Replace('\','/') }) -join ';'
$src = Get-ChildItem 'src/main/java' -Recurse -File -Filter *.java | ForEach-Object { $_.FullName.Replace('\','/') }
$arg = Join-Path $env:TEMP 'lulu_args.txt'
[IO.File]::WriteAllLines($arg, (@('-classpath "' + $cp + '"') + $src), (New-Object Text.UTF8Encoding($false)))
javac -encoding UTF-8 -nowarn "@$arg" -d "target/classes"
```

- 必须带 `-encoding UTF-8`（否则中文字符会报错），且不要加 `-proc:none`（Lombok 需要注解处理）。
- `EXIT=0` 视为通过。
- 注意：`D:\clash\shuiba_lulu_miniapp-server` 位于工作区之外，读写文件与 git 操作需要提权。

## 项目速览

- 技术栈：JDK 1.8、Spring Boot 2.7.18、MyBatis-Plus 3.5.5、`com.mysql:mysql-connector-j` 8.0.33、jjwt 0.11.5、Lombok。
- `server.port: 8080`，`context-path: /api`，`spring.application.name: shuiba-lulu-server`。
- 数据模型：`app_user`（id/nickname/openid）、`family_group`（id/name/invite_code/owner_id）、`group_member`（group_id/user_id(唯一)/role/status）、`dish`（+`group_id`）、`order_info`（+`group_id`）、`order_item`。
- 鉴权：JWT 只保存 `userId`；`SessionService` 每次请求实时装载「用户 + 所属组 + 组内角色」，因此审核通过 / 被移出 / 解散立即生效。写操作一律用 `UserContext.requireOwner()` / `requireMember()` / `requireLogin()`。
- 统一响应体 `{ code, message, data }`：成功 `code=200`；失败 HTTP 状态码与 `code` 一致（400/401/403/404/500），`data=null`（见 `GlobalExceptionHandler` / `BizException`）。
- 契约约定：雪花主键序列化为**字符串**；`order_info.created_at` 对外为**毫秒时间戳**。
- 启动脚本：`spring.sql.init` 每次启动执行 `db/schema.sql`（`IF NOT EXISTS`，可重复执行）。**注意**：`CREATE TABLE IF NOT EXISTS` 不会给旧表加列，结构变更需提供 `db/migration-v2.sql`。
- 订单通知：成员下单后，事务提交后异步向组长推送微信订阅消息（`lulu.wechat.order-template-id` / `app-id` / `app-secret`），失败不影响下单，模板字段键名为 `thing1`/`thing2`/`thing3`/`time4`。
- 相关仓库：小程序端 [`capybara-lulu-miniapp`](https://github.com/LweiQAQ/capybara-lulu-miniapp)。
- 文件行尾统一使用 **LF**，编码 UTF-8（无 BOM）。
- 安全提示：`application.yml` 中数据库密码与 JWT secret 目前为明文，生产环境应改为环境变量注入。