package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import cn.bugstack.chatgpt.data.domain.openai.model.aggregates.ChatProcessAggregate;

/**
 * 聊天请求前置规则过滤器。
 */
public interface IRuleFilter {

    String ruleCode();

    RuleResult filter(ChatProcessAggregate chatProcessAggregate);

}

