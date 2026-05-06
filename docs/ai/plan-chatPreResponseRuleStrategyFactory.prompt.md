## Plan: 聊天前置规则策略化扩展

在不改动现有流式主链路的前提下，把“访问频次限制 + 敏感词过滤”抽成可扩展规则策略，并通过工厂统一编排到 `AbstractChatService.completions(...)` 的应答处理前。这样可以先拦截无效请求再调用 OpenAI，降低成本并避免后续规则散落在控制器/业务代码中。

### Steps
1. 梳理前置校验切入点，固定在 `AbstractChatService` 的 `completions` 调用 `doMessageResponse` 之前。  
2. 在 `rule` 目录定义 `IRuleFilter` 策略接口与统一 `RuleResult` 返回对象。  
3. 新增两类策略：频次策略（基于 token/用户键）与敏感词策略（接入 `sensitive-word`），消费 `ChatProcessAggregate.messages`。  
4. 引入规则工厂与执行器（如 `RuleFilterFactory`），按顺序编排策略并在 `ChatService` 之外复用于抽象层。  
5. 补充依赖与配置：更新 `chatgpt-data-domain/pom.xml`、`pom.xml`、`GoogleGuavaCodeCacheConfig` 与 `Constants` 的规则失败码。  
6. 增加最小回归测试：覆盖“通过/超频/命中敏感词”三种路径，优先放在 `AuthTest` 同级的 domain 测试目录。  

### Further Considerations
1. 频控维度你希望用什么键？A: `token` 直接限流 / B: 解析 `openId` 限流 / C: `token+IP` 组合限流。
B
2. 敏感词命中后返回策略？A: 直接拒绝 / B: 脱敏后继续 / C: 记录告警并拒绝。  
B
4. 规则顺序是否固定为“先频控再敏感词”？A: 固定顺序 / B: 配置化顺序 / C: 按工厂默认可覆盖。
B