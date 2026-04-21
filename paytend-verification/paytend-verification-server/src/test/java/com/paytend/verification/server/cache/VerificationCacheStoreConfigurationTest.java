package com.paytend.verification.server.cache;

import com.paytend.verification.core.cache.InMemoryVerificationCacheStore;
import com.paytend.verification.core.cache.VerificationCacheService;
import com.paytend.verification.core.cache.VerificationCacheStore;
import com.paytend.verification.core.config.VerificationCoreConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;

class VerificationCacheStoreConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldUseInMemoryCacheStoreByDefault() {
        contextRunner
            .withPropertyValues("paytend.verification.cache.mode=memory")
            .run(context -> {
                VerificationCacheStore cacheStore = context.getBean(VerificationCacheStore.class);
                assertInstanceOf(InMemoryVerificationCacheStore.class, cacheStore);
                assertInstanceOf(VerificationCacheService.class, context.getBean(VerificationCacheService.class));
            });
    }

    @Test
    void shouldPreferRedisCacheStoreWhenModeIsRedis() {
        contextRunner
            .withPropertyValues("paytend.verification.cache.mode=redis")
            .run(context -> {
                VerificationCacheStore cacheStore = context.getBean(VerificationCacheStore.class);
                assertInstanceOf(RedisVerificationCacheStore.class, cacheStore);
                assertInstanceOf(VerificationCacheService.class, context.getBean(VerificationCacheService.class));
            });
    }

    @Import({
        VerificationCoreConfiguration.class,
        VerificationCacheService.class,
        InMemoryVerificationCacheStore.class,
        RedisVerificationCacheStore.class
    })
    static class TestConfiguration {

        @Bean
        StringRedisTemplate stringRedisTemplate() {
            RedisConnectionFactory connectionFactory = mock(RedisConnectionFactory.class);
            return new StringRedisTemplate(connectionFactory);
        }
    }
}
