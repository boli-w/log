package com.example.logsystem.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.logsystem.entity.LogRecord;
import com.example.logsystem.mapper.LogRecordMapper;
import com.example.logsystem.util.RedisLock;


@Service

public class LogService extends ServiceImpl<LogRecordMapper, LogRecord> {
    @Autowired
    private RedisLock redisLock;
    @Autowired
    private StatsService statsService;
    
    private static final Logger log = LoggerFactory.getLogger(LogService.class);
    /**
     * 保存日志（事务和分布式锁）
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public void saveLog(LogRecord logRecord) {
        String traceId = logRecord.getTraceId();
        String lockKey = "log:lock:" + traceId;
        String lockValue = traceId;
        
        // 获取分布式锁，防止重复处理
        if (!redisLock.tryLock(lockKey, lockValue, 10)) {
            log.warn("[{}] 获取分布式锁失败", traceId);
            return;
        }
        
        try {
            // 设置创建时间
            if (logRecord.getCreateTime() == null) {
                logRecord.setCreateTime(LocalDateTime.now());
            }
            
            // 保存到数据库
            save(logRecord);
            log.info("[{}] 日志保存成功", traceId);
            
            // 更新Redis统计
            statsService.updateStats(logRecord);
            
        } catch (Exception e) {
            log.error("[{}] 日志保存失败", traceId, e);
            throw new RuntimeException("日志保存失败", e);
        } finally {
            // 释放锁
            redisLock.unlock(lockKey, lockValue);
        }
    }
    
    /**
     * 查询最近N条日志
     */
    public List<LogRecord> getRecentLogs(int limit) {
        return lambdaQuery()
            .orderByDesc(LogRecord::getCreateTime)
            .last("LIMIT " + limit)
            .list();
    }
    
    /**
     * 按级别查询
     */
    public List<LogRecord> getLogsByLevel(String level) {
        return lambdaQuery()
            .eq(LogRecord::getLevel, level)
            .orderByDesc(LogRecord::getCreateTime)
            .list();
    }
}