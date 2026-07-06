package com.example.logsystem.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.logsystem.entity.LogRecord;
import com.example.logsystem.mq.LogProducer;
import com.example.logsystem.response.Result;
import com.example.logsystem.service.LogService;
import com.example.logsystem.service.StatsService;

// @Slf4j
@RestController
@RequestMapping("/api/logs")
// @RequiredArgsConstructor  //  java版本矫正导致lombok无法使用但保留

public class LogController {
    
    @Autowired
    private  LogProducer logProducer;

    @Autowired
    private  LogService logService;

    @Autowired
    private  StatsService statsService;
    
    //生产日志
    @PostMapping("/produce")
    public Result<String> produceLog(@RequestBody @Valid LogRecord logRecord) {
        // 设置TraceId
        if (logRecord.getTraceId() == null) {
            logRecord.setTraceId(UUID.randomUUID().toString().replace("-", ""));
        }
        logRecord.setCreateTime(LocalDateTime.now());
        
        // 发送到MQ
        logProducer.sendSync(logRecord);
        
        return Result.success("日志已发送: " + logRecord.getTraceId());
    }
    
    //批量生产
    @PostMapping("/produce/batch")
    public Result<String> produceBatchLogs(@RequestBody List<LogRecord> logs) {
        for (LogRecord log : logs) {
            if (log.getTraceId() == null) {
                log.setTraceId(UUID.randomUUID().toString().replace("-", ""));
            }
            log.setCreateTime(LocalDateTime.now());
            logProducer.sendAsync(log);
        }
        return Result.success("批量发送成功，数量: " + logs.size());
    }
    
    //查询
    @GetMapping("/list")
    public Result<List<LogRecord>> getLogs(@RequestParam(defaultValue = "20") int limit) {
        List<LogRecord> logs = logService.getRecentLogs(limit);
        return Result.success(logs);
    }
    
    //按级别查询
    @GetMapping("/level/{level}")
    public Result<List<LogRecord>> getLogsByLevel(@PathVariable String level) {
        List<LogRecord> logs = logService.getLogsByLevel(level);
        return Result.success(logs);
    }
    
    //获取统计信息
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = statsService.getStats();
        return Result.success(stats);
    }
    
    //异常检查
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("服务正常");
    }
}