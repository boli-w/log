package com.example.logsystem.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.logsystem.util.TraceIdHolder;



// @Slf4j
@Aspect
@Component

public class LogAspect {
    
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Pointcut("execution(* com.example.logsystem.controller.*.*(..))")
    public void controllerMethod() {}
    
    @Pointcut("execution(* com.example.logsystem.service.*.*(..))")
    public void serviceMethod() {}
    
    @Around("controllerMethod() || serviceMethod()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String traceId = TraceIdHolder.getTraceId();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long costTime = System.currentTimeMillis() - startTime;
            
            log.info("[{}] {}.{} 执行成功, 耗时: {}ms", 
                traceId, className, methodName, costTime);
            
            return result;
        } catch (Throwable e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("[{}] {}.{} 执行失败, 耗时: {}ms, 异常: {}", 
                traceId, className, methodName, costTime, e.getMessage());
            throw e;
        }
    }
}