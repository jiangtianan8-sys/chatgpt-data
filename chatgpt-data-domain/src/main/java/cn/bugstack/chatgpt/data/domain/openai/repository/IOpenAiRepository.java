package cn.bugstack.chatgpt.data.domain.openai.repository;

import cn.bugstack.chatgpt.data.domain.openai.model.entity.UserAccountQuotaEntity;

/**
 * @Title: IOpenAiRepository
 * @Description:仓储接口
 * @author: jiangta
 * @date: 2026/5/9 17:52
 * @Version: 1.0
 */
public interface IOpenAiRepository {

    int subAccountQuota(String openai);

    UserAccountQuotaEntity queryUserAccount(String openid);

}