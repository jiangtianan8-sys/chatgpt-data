package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RuleResult {

    private boolean success;
    private String code;
    private String info;

    public static RuleResult allow() {
        return new RuleResult(true, null, null);
    }

    public static RuleResult deny(String code, String info) {
        return new RuleResult(false, code, info);
    }

}

