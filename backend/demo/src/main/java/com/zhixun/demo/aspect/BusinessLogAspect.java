// BusinessLogAspect.java
package com.zhixun.demo.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class BusinessLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(BusinessLogAspect.class);

    // 定义切点 - 匹配Service包下的所有方法
    @Pointcut("execution(* com.zhixun.demo.Service.*.*(..))")
    public void businessService() {}

    // 前置通知 - 记录方法调用
    @Before("businessService()")
    public void logBefore(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String args = Arrays.toString(joinPoint.getArgs());
        
        logger.info("[业务操作] 开始执行: {}.{}, 参数: {}", className, methodName, args);
    }

    // 后置通知 - 记录方法成功返回
    @AfterReturning(pointcut = "businessService()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        logger.info("[业务操作] 成功完成: {}.{}", className, methodName);
    }
}