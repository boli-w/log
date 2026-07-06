package com.example.logsystem.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.example.logsystem.entity.LogRecord;
import com.example.logsystem.mapper.LogRecordMapper;


@Service

public class StatsService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private LogRecordMapper logRecordMapper;
    
    //更新Redis统计信息
    public void updateStats(LogRecord logRecord) {
        //更新级别统计
        String levelKey = "stats:level:" + logRecord.getLevel();
        redisTemplate.opsForValue().increment(levelKey);
        
        //更新来源统计
        String sourceKey = "stats:source";
        redisTemplate.opsForZSet().incrementScore(sourceKey, logRecord.getSource(), 1);
        
        //更新总日志数
        redisTemplate.opsForValue().increment("stats:total");
    }
    
    //获取统计信息
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        //获取各级别统计Redis
        String[] levels = {"INFO", "WARN", "ERROR", "DEBUG"};
        Map<String, Long> levelStats = new HashMap<>();
        for (String level : levels) {
            String key = "stats:level:" + level;
            Object value = redisTemplate.opsForValue().get(key);
            levelStats.put(level, value != null ? Long.parseLong(value.toString()) : 0L);
        }
        stats.put("levelStats", levelStats);
        
        //获取来源统计Redis ZSet
        String sourceKey = "stats:source";
        Set<Object> sources = redisTemplate.opsForZSet()
            .reverseRange(sourceKey, 0, 9);  // Top 10
        Map<String, Double> sourceStats = new HashMap<>();
        if (sources != null) {
            for (Object source : sources) {
                Double score = redisTemplate.opsForZSet().score(sourceKey, source);
                if (score != null) {
                    sourceStats.put(source.toString(), score);
                }
            }
        }
        stats.put("sourceStats", sourceStats);
        
        //获取总日志数
        Object total = redisTemplate.opsForValue().get("stats:total");
        stats.put("total", total != null ? Long.parseLong(total.toString()) : 0L);
        
        //从数据库获取额外统计
        List<Map<String, Object>> dbLevelStats = logRecordMapper.countByLevel();
        stats.put("dbLevelStats", dbLevelStats);
        
        return stats;
    }
}