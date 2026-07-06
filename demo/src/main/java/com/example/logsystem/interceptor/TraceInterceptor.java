package com.example.logsystem.interceptor;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.logsystem.aspect.LogAspect;
import com.example.logsystem.util.TraceIdHolder;

// @Slf4j
public class TraceInterceptor implements HandlerInterceptor {
    
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 生成TraceId
        String traceId = UUID.randomUUID().toString().replace("-", "");
        
        // 存入ThreadLocal
        TraceIdHolder.setTraceId(traceId);
        
        // 设置响应头
        response.setHeader(TRACE_ID_HEADER, traceId);
        
        log.info("[{}] 请求开始: {} {}", traceId, request.getMethod(), request.getRequestURI());
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        String traceId = TraceIdHolder.getTraceId();
        if (traceId != null) {
            log.info("[{}] 请求结束: {} {}", traceId, request.getMethod(), request.getRequestURI());
        }
        TraceIdHolder.clear();
    }
}