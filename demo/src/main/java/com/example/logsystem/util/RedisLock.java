package com.example.logsystem.util;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import com.example.logsystem.aspect.LogAspect;


@Component

public class RedisLock {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /**
     * 尝试获取锁
     * @param key 锁的key
     * @param value 锁的值
     * @param expireSeconds 过期时间
     * @return 是否获取成功
     */
    
    public boolean tryLock(String key, String value, long expireSeconds) {
        try {
            Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(key, value, expireSeconds, TimeUnit.SECONDS);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("获取分布式锁失败: {}", key, e);
            return false;
        }
    }
    
    //释放锁
    public boolean unlock(String key, String value) {
        try {
            String script = 
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                "    return redis.call('del', KEYS[1]) " +
                "else " +
                "    return 0 " +
                "end";
            
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(script);
            redisScript.setResultType(Long.class);
            
            Long result = redisTemplate.execute(
                redisScript,
                Collections.singletonList(key),
                value
            );
            
            return result != null && result == 1L;
        } catch (Exception e) {
            log.error("释放分布式锁失败: {}", key, e);
            return false;
        }
    }
}