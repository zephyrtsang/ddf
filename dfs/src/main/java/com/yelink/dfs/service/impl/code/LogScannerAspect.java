package com.yelink.dfs.service.impl.code;

import com.yelink.dfs.entity.code.ScannerLogEntity;
import com.yelink.dfs.service.code.ScannerLogService;
import lombok.AllArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
@AllArgsConstructor
public class LogScannerAspect {

    private ScannerLogService scannerLogService;

    /**
     * 定义切入点：匹配被@LogScanner注解标记的方法
     */
    @Pointcut("@annotation(com.yelink.dfs.service.code.LogScanner)")
    public void logScannerPointCut() {
    }

    // 方法执行后记录响应信息
    @Around("logScannerPointCut()")
    public Object logResponseInfo(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long endTime = System.currentTimeMillis();
        long timeElapsed = endTime - startTime;

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String method = request.getMethod();
        String url = request.getRequestURL().toString();
        Object[] args = joinPoint.getArgs();
        ScannerLogEntity scannerLogEntity = ScannerLogEntity.builder()
                .uri(url)
                .time(timeElapsed)
                .method(method)
                .reqParam(Arrays.toString(args))
                .respParam(result.toString())
                .requestTime(new Date()).build();
        scannerLogService.save(scannerLogEntity);

        return result;
    }

    // 方法异常时记录错误信息
    @AfterThrowing(pointcut = "logScannerPointCut()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String url = request.getRequestURL().toString();
        String method = request.getMethod();
        Object[] args = joinPoint.getArgs();
        String message=ex.getMessage();
        if(message!=null&&message.length()>200){
            message=message.substring(0,200);
        }
        ScannerLogEntity scannerLogEntity = ScannerLogEntity.builder()
                .uri(url)
                .method(method)
                .reqParam(Arrays.toString(args))
                .excMessage(message)
                .requestTime(new Date()).build();
        scannerLogService.save(scannerLogEntity);
    }

}
