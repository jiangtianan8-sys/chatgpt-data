package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import cn.bugstack.chatgpt.data.domain.openai.model.aggregates.ChatProcessAggregate;
import cn.bugstack.chatgpt.data.types.common.Constants;
import com.auth0.jwt.JWT;
import com.google.common.cache.Cache;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class AccessFrequencyRuleFilter implements IRuleFilter {

    @Resource(name = "accessLimitCache")
    private Cache<String, Integer> accessLimitCache;

    @Value("${app.config.chat.rule.access.max-requests:10}")
    private int maxRequests;

    @Override
    public String ruleCode() {
        return RuleType.ACCESS_FREQUENCY.getCode();
    }

    @Override
    public RuleResult filter(ChatProcessAggregate chatProcessAggregate) {
        String openId = this.resolveOpenId(chatProcessAggregate.getToken());
        String cacheKey = StringUtils.isNotBlank(openId) ? openId : chatProcessAggregate.getToken();

        Integer requestCount = accessLimitCache.getIfPresent(cacheKey);
        if (null == requestCount) {
            accessLimitCache.put(cacheKey, 1);
            return RuleResult.allow();
        }

        if (requestCount >= maxRequests) {
            return RuleResult.deny(Constants.ResponseCode.ACCESS_LIMIT_ERROR.getCode(), Constants.ResponseCode.ACCESS_LIMIT_ERROR.getInfo());
        }

        accessLimitCache.put(cacheKey, requestCount + 1);
        return RuleResult.allow();
    }

    private String resolveOpenId(String token) {
        if (StringUtils.isBlank(token)) {
            return null;
        }

        try {
            return JWT.decode(token).getClaim("openId").asString();
        } catch (Exception e) {
            return null;
        }
    }

}

