package cn.bugstack.chatgpt.data.domain.openai.service.rule;

import cn.bugstack.chatgpt.data.domain.openai.model.aggregates.ChatProcessAggregate;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.cache.CacheBuilder;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;

public class AccessFrequencyRuleFilterTest {

    @Test
    public void test_access_frequency_limit_by_open_id() throws Exception {
        AccessFrequencyRuleFilter filter = new AccessFrequencyRuleFilter();
        this.setField(filter, "accessLimitCache", CacheBuilder.newBuilder().build());
        this.setField(filter, "maxRequests", 2);

        String token = JWT.create().withClaim("openId", "openid-001").sign(Algorithm.HMAC256("unit-test"));
        ChatProcessAggregate aggregate = ChatProcessAggregate.builder()
                .token(token)
                .messages(Collections.emptyList())
                .build();

        Assert.assertTrue(filter.filter(aggregate).isSuccess());
        Assert.assertTrue(filter.filter(aggregate).isSuccess());
        Assert.assertFalse(filter.filter(aggregate).isSuccess());
    }

    private void setField(Object target, String fieldName, Object fieldValue) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, fieldValue);
    }

}

