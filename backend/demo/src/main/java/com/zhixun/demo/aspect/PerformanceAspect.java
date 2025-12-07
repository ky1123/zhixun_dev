// PerformanceAspect.java
package com.zhixun.demo.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceAspect.class);

    @Around("execution(* com.zhixun.demo.Service..*(..))")
    public Object monitorServicePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String args = Arrays.toString(joinPoint.getArgs());
        
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 记录正常执行时间
            if (executionTime > 1000) { // 超过1秒记录警告
                logger.warn("[性能警告] 服务方法执行缓慢: {}.{} - 耗时: {}ms, 参数: {}", 
                           className, methodName, executionTime, args);
            } else {
                logger.debug("[性能监控] 服务方法执行: {}.{} - 耗时: {}ms", 
                            className, methodName, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("[性能监控] 服务方法执行异常: {}.{} - 耗时: {}ms, 参数: {}, 异常: {}", 
                        className, methodName, executionTime, args, e.getMessage());
            throw e;
        }
    }
}