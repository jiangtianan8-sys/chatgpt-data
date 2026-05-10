package cn.bugstack.chatgpt.data.domain.openai.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Title: UserAccountStatusVO
 * @Description:
 * @author: jiangta
 * @date: 2026/5/9 17:29
 * @Version: 1.0
 */
@Getter
@AllArgsConstructor
public enum UserAccountStatusVO {
    AVAILABLE(0, "可用"),
    FREEZE(1,"冻结"),
    ;

    private final Integer code;
    private final String info;

    public static UserAccountStatusVO get(Integer code) {
        if (null == code) {
            return null;
        }
        return Arrays.stream(UserAccountStatusVO.values())
                .filter(status -> code.equals(status.getCode()))
                .findFirst()
                .orElse(null);
    }
}