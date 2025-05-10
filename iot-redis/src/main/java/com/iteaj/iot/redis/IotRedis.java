package com.iteaj.iot.redis;

import org.springframework.data.redis.core.RedisTemplate;

public interface IotRedis {

    default RedisTemplate<String, Object> template() {
        if(RedisTemplateWrapper.template == null) {
            throw new IllegalStateException("[RedisTemplate]未完成初始化");
        }

        return RedisTemplateWrapper.template;
    }

    /**
     */
    class RedisTemplateWrapper {
        public static RedisTemplate<String, Object> template;
    }
}
