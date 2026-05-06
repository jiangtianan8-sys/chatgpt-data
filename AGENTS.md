# AGENTS 工作指引（chatgpt-data）

本文档记录我通读当前仓库后得到的项目认知，供后续开发者或自动化 Agent 快速上手。

## 1. 项目概览

- 项目名：`chatgpt-data`
- 技术栈：Java 8、Spring Boot 2.7.12、Maven 多模块
- 核心能力：
  - 对外提供 ChatGPT 流式问答接口
  - 提供验证码登录与 JWT 鉴权
  - 对接微信公众号（验签 + 消息处理）
- 启动入口：`chatgpt-data-app/src/main/java/cn/bugstack/chatgpt/data/Application.java`

## 2. 模块结构与职责

根 `pom.xml` 定义 5 个模块：

1. `chatgpt-data-app`
   - Spring Boot 启动模块
   - 聚合 `trigger` + `infrastructure`
   - 包含配置装配（OpenAI Session、线程池、验证码缓存）

2. `chatgpt-data-trigger`
   - HTTP 接口层（Controller）
   - 主要接口：
     - `ChatGPTAIServiceController`：`/api/${app.config.api-version}/chatgpt/chat/completions`
     - `AuthController`：`/api/${app.config.api-version}/auth/login`
     - `WeiXinPortalController`：微信公众号验签与消息入口

3. `chatgpt-data-domain`
   - 领域服务层
   - 关键服务：
     - `ChatService` / `AbstractChatService`：流式对话转发与 SSE 输出
     - `AuthService` / `AbstractAuthService`：验证码校验、JWT 生成与校验
     - `WeiXinBehaviorService`：微信公众号用户消息处理，生成验证码

4. `chatgpt-data-types`
   - 通用类型与工具
   - 包含异常、统一响应模型、常量、微信 XML/签名工具

5. `chatgpt-data-infrastructure`
   - 当前较轻（占位/基础模块），用于后续基础设施扩展

## 3. 核心业务流程（已确认）

### 3.1 聊天流式接口

- `ChatGPTAIServiceController` 接收请求后：
  1. 设置 `text/event-stream` 响应头
  2. 校验 `Authorization` token（`IAuthService.checkToken`）
  3. 封装 `ChatProcessAggregate`
  4. 调用 `IChatService.completions` 进行流式输出
- `ChatService` 使用 `openAiSession.chatCompletions(...)` 监听事件并 `emitter.send(...)` 逐段返回。

### 3.2 登录鉴权流程

- 用户通过 `POST /api/v1/auth/login?code=xxxx` 登录
- `AuthService` 从 Guava Cache 读取验证码并校验
- 校验成功后 `AbstractAuthService.encode(...)` 生成 JWT（有效期 7 天）
- 聊天接口通过 token 校验放行

### 3.3 微信公众号流程

- `GET /api/v1/wx/portal/{appid}`：微信验签
- `POST /api/v1/wx/portal/{appid}`：接收消息
- 文本消息触发验证码生成（4 位数字，缓存 3 分钟）并以 XML 回复

## 4. 配置与环境

### 4.1 配置文件矩阵

位于 `chatgpt-data-app/src/main/resources/`：

- `application.yml`：默认激活 `dev`
- `application-dev.yml`：端口 `8091`
- `application-test.yml`：端口 `8090`
- `application-prod.yml`：端口 `80`
- `application-jta.yml`：另一个 `8091` 运行配置（供应商地址不同）

### 4.2 主要配置项

- `app.config.api-version`：接口版本（当前 `v1`）
- `app.config.cross-origin`：跨域来源
- `chatgpt.sdk.config.*`：`api-host`、`api-key`、`auth-token`
- `wx.config.*`：公众号 `originalid`、`appid`、`token`
- `thread.pool.executor.config.*`：业务线程池参数

## 5. 构建、打包、部署

### 5.1 Maven

- 根工程为聚合 `pom`，默认 profile 为 `dev`
- `chatgpt-data-app` 使用 `spring-boot-maven-plugin` 指定主类
- `chatgpt-data-app` 的 surefire 设置为 `skipTests=true`（默认跳过单元测试）

### 5.2 Docker 与脚本

- `chatgpt-data-app/Dockerfile`：基于 `openjdk:8-jre-slim`
- `chatgpt-data-app/build.sh`：构建镜像 `fuzhengwei/chatgpt-data-app:1.1`
- `chatgpt-data-app/src/main/bin/start.sh`：容器启动（端口变量 `8090`）
- `chatgpt-data-app/src/main/bin/stop.sh`：停止容器

> 说明：脚本中的容器名、镜像版本、端口与配置文件端口存在不一致，使用前应统一。

### 5.3 外部依赖

- `docs/dev-ops/environment-docker-compose.yml`：MySQL 5.7 本地依赖
- `docs/natapp/config.ini`：内网穿透配置示例

## 6. 测试现状

- 现有测试文件：
  - `chatgpt-data-app/src/test/java/cn/bugstack/chatgpt/data/test/ApiTest.java`
  - `chatgpt-data-app/src/test/java/cn/bugstack/chatgpt/data/test/domain/auth/AuthTest.java`
- 测试主要偏集成/联调性质（依赖外部 API 与配置）
- 由于 `skipTests=true`，常规构建默认不会执行这些测试

## 7. 安全与配置风险（重点）

仓库中的多个配置文件和文档中出现了真实格式的敏感信息（如 `api-key`、`auth-token`、`natapp authtoken`、数据库口令等）。

建议：

1. 立即将敏感值迁移为环境变量或密钥管理系统注入。
2. 对已提交历史进行凭据轮换（尤其是 OpenAI/代理平台 token、JWT 相关密钥）。
3. 在仓库层面补充密钥扫描与提交前校验（如 pre-commit + secret scan）。
4. 增加 `.env.example` 或 `application-*.yml.example` 模板，避免再次误提交。

## 8. 当前代码可见的实现特点与注意点

- 鉴权密钥在 `AbstractAuthService` 中硬编码（注释也提示应改为外部配置）。
- `AuthService` 对验证码缓存存在 key 失效处理细节，后续改造时需确认 `code/openId` 双向映射逻辑。
- 流式响应依赖 `ResponseBodyEmitter`，异常处理要避免中途抛出导致连接悬挂。
- 公众号消息当前只重点处理 `text`，其他消息类型未扩展。

## 9. 给后续 Agent 的执行建议

1. 修改任何配置前，先核对目标 profile（`dev/test/prod/jta`）是否一致。
2. 新增接口优先放在 `trigger`，业务逻辑下沉到 `domain`，通用结构放 `types`。
3. 涉及认证与 token 逻辑时，先补测试再改代码，避免线上鉴权回归。
4. 提交前关注脚本与配置一致性：端口、容器名、镜像 tag、profile。
5. 避免把任何新凭据写入仓库明文文件。

---

如需把本文档进一步升级为“开发手册 + 上线检查单”，可在此基础上补充：
- 标准本地启动命令
- OpenAPI/接口示例
- 环境变量清单
- 发布回滚流程

