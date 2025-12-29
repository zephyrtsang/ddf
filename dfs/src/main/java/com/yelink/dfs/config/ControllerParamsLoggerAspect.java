package com.yelink.dfs.config;

import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;


/**
 * @Description: 打印接口入参
 * @Author: zengzhengfu
 * @Date: 2024/7/30
 */
@Slf4j
@Aspect
@Component
public class ControllerParamsLoggerAspect {

    /**
     * Spring参数名发现器
     */
    private static final ParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    /**
     * 打印入参 扫描所有controller注解
     */
    @Pointcut("@within(org.springframework.stereotype.Controller) || @within(org.springframework.web.bind.annotation.RestController)")
    public void webLog() {
    }

    /**
     * 打印入参
     *
     * @param joinPoint 切入点
     */
    @Before(value = "webLog()")
    public void before(JoinPoint joinPoint) {
        try {
            printParams(joinPoint);
        } catch (Exception e) {
            log.error("打印入参异常", e);
        }
    }

    private void printParams(JoinPoint joinPoint) {
        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return;
        }
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes
                .resolveReference(RequestAttributes.REFERENCE_REQUEST);
        if (request == null) {
            return;
        }
        String requestUri = request.getRequestURI();

        Map<String, Object> nameAndArgs = getReqParamMap(joinPoint);
        log.info("当前访问的地址:{}\n请求参数：{}",
                requestUri,
                JacksonUtil.toJSONString(nameAndArgs)
        );
    }

    /**
     * 获取请求参数Map（不依赖旧的operationLogService）
     *
     * @param joinPoint 切入点
     * @return 参数名和参数值的映射
     */
    private Map<String, Object> getReqParamMap(JoinPoint joinPoint) {
        Map<String, Object> map = new LinkedHashMap<>();
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            // 获取参数名
            String[] parameterNames = PARAMETER_NAME_DISCOVERER.getParameterNames(signature.getMethod());
            // 获取参数值
            Object[] args = joinPoint.getArgs();

            if (parameterNames != null && args != null) {
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    String paramName = parameterNames[i];
                    // 过滤不需要打印的参数类型
                    if (shouldSkipParameter(arg)) {
                        continue;
                    }
                    map.put(paramName, arg);
                }
            }
        } catch (Exception e) {
            log.error("获取请求参数异常", e);
        }
        return map;
    }

    /**
     * 判断参数是否应该跳过（不打印）
     *
     * @param arg 参数值
     * @return true表示跳过
     */
    private boolean shouldSkipParameter(Object arg) {
        if (arg == null) {
            return false;
        }
        // 过滤特殊类型
        return arg instanceof BindingResult
                || arg instanceof HttpServletRequest
                || arg instanceof HttpServletResponse
                || arg instanceof MultipartFile;
    }
}
