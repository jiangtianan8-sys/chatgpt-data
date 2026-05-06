package cn.bugstack.chatgpt.data.config;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * @author Fuzhengwei bugstack.cn @小傅哥
 * @description
 * @create 2023-08-05 17:45
 */
@Configuration
public class GoogleGuavaCodeCacheConfig {

    @Value("${app.config.chat.rule.access.window-seconds:60}")
    private int accessWindowSeconds;

    @Bean(name = "codeCache")
    public Cache<String, String> codeCache() {
        return CacheBuilder.newBuilder()
                .expireAfterWrite(3, TimeUnit.MINUTES)
                .build();
    }

    @Bean(name = "accessLimitCache")
    public Cache<String, Integer> accessLimitCache() {
        return CacheBuilder.newBuilder()
                .expireAfterWrite(accessWindowSeconds, TimeUnit.SECONDS)
                .build();
    }

}
