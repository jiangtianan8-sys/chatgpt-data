package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import cn.bugstack.chatgpt.data.domain.openai.model.aggregates.ChatProcessAggregate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class RuleFilterFactory {

    @Resource
    private List<IRuleFilter> ruleFilters;

    @Value("${app.config.chat.rule.order:accessFrequency,sensitiveWord}")
    private String ruleOrder;

    public RuleResult doFilter(ChatProcessAggregate chatProcessAggregate) {
        if (null == ruleFilters || ruleFilters.isEmpty()) {
            return RuleResult.allow();
        }

        Map<String, IRuleFilter> filterGroup = ruleFilters.stream()
                .collect(Collectors.toMap(IRuleFilter::ruleCode, Function.identity(), (r1, r2) -> r1));

        List<String> ruleCodeList = Arrays.stream(ruleOrder.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        for (String ruleCode : ruleCodeList) {
            IRuleFilter filter = filterGroup.get(ruleCode);
            if (null == filter) {
                log.warn("聊天前置规则未找到，ruleCode:{}", ruleCode);
                continue;
            }
            RuleResult result = filter.filter(chatProcessAggregate);
            if (!result.isSuccess()) {
                return result;
            }
        }

        return RuleResult.allow();
    }

}

