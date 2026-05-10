package cn.bugstack.chatgpt.data.infrastructure.dao;

import cn.bugstack.chatgpt.data.infrastructure.po.UserAccountPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Title: IUserAccountDao
 * @Description:
 * @author: jiangta
 * @date: 2026/5/9 17:48
 * @Version: 1.0
 */
@Mapper
public interface IUserAccountDao {
    int subAccountQuota(String openid);

    UserAccountPO queryUserAccount(String openid);
}
