package com.example.logsystem.mq;

import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult; //异步发送适配
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import com.example.logsystem.aspect.LogAspect;
import com.example.logsystem.entity.LogRecord; 
import com.fasterxml.jackson.databind.ObjectMapper;

// @Slf4j
@Component
// @RequiredArgsConstructor

public class LogProducer {
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;


    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String TOPIC = "log-topic";
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);


    //同步发送
    public void sendSync(LogRecord logRecord) {
        try {
            String json = objectMapper.writeValueAsString(logRecord);
            Message<String> message = MessageBuilder
                .withPayload(json)
                .setHeader("traceId", logRecord.getTraceId())
                .build();
            
            rocketMQTemplate.syncSend(TOPIC, message);
            log.info("[{}] 同步发送日志成功", logRecord.getTraceId());
        } catch (Exception e) {
            log.error("[{}] 同步发送日志失败", logRecord.getTraceId(), e);
        }
    }
    
    //异步发送
    public void sendAsync(LogRecord logRecord) {
    try {
        String json = objectMapper.writeValueAsString(logRecord);
        Message<String> message = MessageBuilder
            .withPayload(json)
            .setHeader("traceId", logRecord.getTraceId())
            .build();
        
        rocketMQTemplate.asyncSend(TOPIC, message, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("[{}] 异步发送日志成功, 消息ID: {}", 
                    logRecord.getTraceId(), sendResult.getMsgId());
            }
            
            @Override
            public void onException(Throwable e) {
                log.error("[{}] 异步发送日志失败", logRecord.getTraceId(), e);
            }
        });
    } catch (Exception e) {
        log.error("[{}] 异步发送日志失败", logRecord.getTraceId(), e);
    }
}
}