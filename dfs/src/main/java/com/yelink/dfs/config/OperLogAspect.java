package com.yelink.dfs.config;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import com.yelink.dfscommon.utils.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;


/**
 * @Description: 切面处理类，操作日志异常日志记录处理
 * @Author: zengzhengfu
 * @Date: 2021/4/7
 */
@Slf4j
@Aspect
@Component
@AllArgsConstructor
public class OperLogAspect {

    private OperationLogService operationLogService;


    /**
     * 设置操作日志切入点 记录操作日志 在注解的位置切入代码
     */
    @Pointcut("@annotation(com.yelink.dfscommon.annotation.OperLog)")
    public void operLogPointCut() {
    }

    /**
     * 设置操作异常切入点记录异常日志 扫描所有controller包下操作
     */
    @Pointcut("@annotation(com.yelink.dfscommon.annotation.OperLog)")
    public void operExceptionLogPointCut() {
    }


    /**
     * 环绕通知
     *
     * @param joinPoint 切入点
     */
    @Around(value = "operLogPointCut()")
    public Object aroundOperLog(ProceedingJoinPoint joinPoint) throws Throwable {
        OperationLogEntity logEntity = new OperationLogEntity();
        Object oldValue = null;
        try {
            oldValue = operationLogService.beforeProceed(joinPoint, logEntity);
        } catch (Exception e) {
            log.error("前置方法异常：" , e);
        }
        //执行目标方法
        Object proceed = joinPoint.proceed();
        operationLogService.afterProceed(logEntity, oldValue, proceed);
        return proceed;

    }

    /**
     * 异常返回通知，用于拦截异常日志信息 连接点抛出异常后执行
     *
     * @param joinPoint 切入点
     * @param e         异常信息
     */
    @AfterThrowing(pointcut = "operExceptionLogPointCut()", throwing = "e")
    public void saveExceptionLog(JoinPoint joinPoint, Throwable e) {
        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes
                .resolveReference(RequestAttributes.REFERENCE_REQUEST);
        String remoteIp = IpUtil.getRemoteIp(request);
        String requestUri = request.getRequestURI();
        String ua = request.getHeader(Constant.HEADER_USER_AGENT);
        operationLogService.dealExceptionLog(joinPoint, e, remoteIp, requestUri, ua);
    }
}
