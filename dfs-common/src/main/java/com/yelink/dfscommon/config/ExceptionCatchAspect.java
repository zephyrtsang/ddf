package com.yelink.dfscommon.config;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 切面处理类，服务间调用异常捕获处理
 *
 * @author zhenghengqiu
 * @Date 2022/12/21 11:19
 */
@Slf4j
@Aspect
@Component
@AllArgsConstructor
public class ExceptionCatchAspect {

    /**
     * 设置异常捕获切入点 在注解的位置切入代码
     */
    @Pointcut("@annotation(com.yelink.dfscommon.annotation.ExceptionCatch)")
    public void exceptionCatchPointCut() {
    }

    /**
     * 环绕通知
     *
     * @param joinPoint 切入点
     */
    @Around(value = "exceptionCatchPointCut()")
    public Object aroundOperLog(ProceedingJoinPoint joinPoint) throws Throwable {
        // 从切面织入点处通过反射机制获取织入点处的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 获取切入点所在的方法
        Method method = signature.getMethod();
        // 获取操作
        ExceptionCatch exceptionCatch = method.getAnnotation(ExceptionCatch.class);
        // 异常类数组
        Class[] exceptions = exceptionCatch.exceptions();
        //执行目标方法
        Object proceed = null;
        try {
            proceed = joinPoint.proceed();
        } catch (Throwable throwable) {
            Throwable cause = throwable.getCause();
            for (Class clazz : exceptions) {
                // 捕获特定异常报错，不往外抛
                if (clazz.isInstance(cause)) {
                    log.error(String.valueOf(cause));
                    return null;
                }
            }
            // 其他异常，往外抛
            throw throwable;
        }
        return proceed;
    }

}
