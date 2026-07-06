package com.example.logsystem.task;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.logsystem.aspect.LogAspect;
import com.example.logsystem.entity.LogRecord;
import com.example.logsystem.mq.LogProducer;


@Component

public class LogGenerateTask {
    
    @Autowired
    private  LogProducer logProducer;
    
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);
    //每10秒1次的模拟日志发送
    @Scheduled(fixedDelay = 10000)
    public void generateLog() {
        LogRecord logRecord = new LogRecord();    //命名冲突错误
        logRecord.setTraceId(UUID.randomUUID().toString().replace("-", ""));
        logRecord.setLevel(getRandomLevel());
        logRecord.setSource("scheduled-task");
        logRecord.setContent("定时生成的模拟日志 - " + System.currentTimeMillis());
        logRecord.setClassName("LogGenerateTask");
        logRecord.setMethodName("generateLog");
        logRecord.setCostTime((long) (Math.random() * 100));
        logRecord.setIpAddress("127.0.0.1");
        logRecord.setCreateTime(LocalDateTime.now());
        
        // 发送到MQ
        logProducer.sendAsync(logRecord);
        log.info("[{}] 定时生成日志", logRecord.getTraceId());
    }
    
    @Scheduled(cron = "0 * * * * ?")
    public void printStats() {
        log.info("=== 日志统计 ===");
        String[] levels = {"INFO", "WARN", "ERROR", "DEBUG"};
        for (String level : levels) {
            
        }
    }
    
    private String getRandomLevel() {
        String[] levels = {"INFO", "INFO", "INFO", "WARN", "WARN", "ERROR"};
        return levels[(int) (Math.random() * levels.length)];
    }
}