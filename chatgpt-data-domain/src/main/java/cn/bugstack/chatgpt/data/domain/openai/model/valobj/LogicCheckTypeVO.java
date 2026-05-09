package cn.bugstack.chatgpt.data.domain.openai.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Title: LogicCheckTypeVO
 * @Description:
 * @author: jiangta
 * @date: 2026/5/9 14:15
 * @Version: 1.0
 */
@Getter
@AllArgsConstructor
public enum LogicCheckTypeVO {

    SUCCESS("0000", "校验通过"),
    REFUSE("0001", "校验拒绝"),
    ;

    private final String code;
    private final String info;
}