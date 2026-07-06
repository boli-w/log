package com.example.logsystem.mq;

import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.logsystem.aspect.LogAspect;
import com.example.logsystem.entity.LogRecord;
import com.example.logsystem.service.LogService;
import com.fasterxml.jackson.databind.ObjectMapper;

// @Slf4j
@Component
@RocketMQMessageListener(
    topic = "log-topic",
    consumerGroup = "log-consumer-group",
    selectorExpression = "*"
)
// @RequiredArgsConstructor

public class LogConsumer implements RocketMQListener<String> {
    
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);


    @Autowired
    private  ObjectMapper objectMapper;

    @Autowired
    private  LogService logService;
    
    @Override
    public void onMessage(String message) {
        try {
            // 反序列化
            LogRecord logRecord = objectMapper.readValue(message, LogRecord.class);
            log.info("[{}] 接收到日志消息", logRecord.getTraceId());
            
            // 处理日志
            logService.saveLog(logRecord);
            
        } catch (Exception e) {
            log.error("处理日志消息失败", e);
        }
    }
}