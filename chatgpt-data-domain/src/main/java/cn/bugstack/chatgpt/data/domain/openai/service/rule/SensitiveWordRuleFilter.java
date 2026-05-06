package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import cn.bugstack.chatgpt.data.domain.openai.model.aggregates.ChatProcessAggregate;
import cn.bugstack.chatgpt.data.domain.openai.model.entity.MessageEntity;
import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SensitiveWordRuleFilter implements IRuleFilter {

    private final SensitiveWordBs sensitiveWordBs = SensitiveWordBs.newInstance();

    @Override
    public String ruleCode() {
        return RuleType.SENSITIVE_WORD.getCode();
    }

    @Override
    public RuleResult filter(ChatProcessAggregate chatProcessAggregate) {
        List<MessageEntity> messages = chatProcessAggregate.getMessages();
        if (null == messages || messages.isEmpty()) {
            return RuleResult.allow();
        }

        for (MessageEntity message : messages) {
            if (null == message || StringUtils.isBlank(message.getContent())) {
                continue;
            }
            message.setContent(sensitiveWordBs.replace(message.getContent()));
        }
        return RuleResult.allow();
    }

}

