package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleType {

    ACCESS_FREQUENCY("accessFrequency"),
    SENSITIVE_WORD("sensitiveWord");

    private final String code;

}

