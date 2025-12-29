package com.yelink.dfscommon.config;

import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 参数解析类，对外接口分页参数预处理
 *
 * @author zhenghengqiu
 * @Date 2022/10/19 16:05
 */
@Component
public class OpenPageMethodArgumentResolver implements HandlerMethodArgumentResolver {

    private static final Map<String, Boolean> CURRENT_MAP = new HashMap<>();
    private static final Map<String, Boolean> SIZE_MAP = new HashMap<>();
    private static final String OPEN_API_REGEX = ".*?/v\\d+/open.*";
    private static final Pattern PATTERN = Pattern.compile(OPEN_API_REGEX);

    static {
        CURRENT_MAP.put("current", true);
        CURRENT_MAP.put("currentPage", true);
        SIZE_MAP.put("size", true);
        SIZE_MAP.put("pageSize", true);
    }

    private final Map<MethodParameter, HandlerMethodArgumentResolver> argumentResolverCache =
            new ConcurrentHashMap<>(256);

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return true;
    }

    /**
     * 解析参数，对外接口分页参数添加限制，当前页默认为1，每页显示条数默认为100，最大为100
     */
    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) throws Exception {
        HandlerMethodArgumentResolver resolver = getArgumentResolver(parameter);
        if (resolver == null) {
            throw new IllegalArgumentException("Unsupported parameter type [" +
                    parameter.getParameterType().getName() + "]. supportsParameter should be called first.");
        }
        Object result = resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory);
        // 非对外接口不处理
        Matcher matcher = PATTERN.matcher(webRequest.getNativeRequest(HttpServletRequest.class).getRequestURI());
        if (!matcher.find()) {
            return result;
        }
        String parameterName = parameter.getParameterName();
        // 单属性请求参数，如：@RequestParam Integer current
        Integer defaultCurrent = 1;
        Integer defaultSize = 100;
        if (CURRENT_MAP.containsKey(parameterName) && result == null) {
            return defaultCurrent;
        } else if (SIZE_MAP.containsKey(parameterName) && (result == null || (Integer) result > defaultSize)) {
            return defaultSize;
        }
        // 非分页参数为空不处理
        if (result == null) {
            return null;
        } else {
            // 实体类请求参数
            List<Field> fieldList = getDeclaredFields(result.getClass());
            // 分页的两个参数需要同时存在才对数据进行限制
            boolean currentMatch = fieldList.stream().map(Field::getName).anyMatch(CURRENT_MAP::containsKey);
            boolean sizeMatch = fieldList.stream().map(Field::getName).anyMatch(SIZE_MAP::containsKey);
            if (!currentMatch || !sizeMatch) {
                return result;
            }
            // 进行数据限制
            for (Field field : fieldList) {
                String fieldName = field.getName();
                ReflectionUtils.makeAccessible(field);
                Object value = field.get(result);
                if (CURRENT_MAP.containsKey(fieldName) && value == null) {
                    field.set(result, defaultCurrent);
                }
                if (SIZE_MAP.containsKey(fieldName) && (value == null || (Integer) value > defaultSize)) {
                    field.set(result, defaultSize);
                }
            }
        }
        return result;
    }

    private HandlerMethodArgumentResolver getArgumentResolver(MethodParameter parameter) {
        HandlerMethodArgumentResolver result = this.argumentResolverCache.get(parameter);
        if (result == null) {
            for (HandlerMethodArgumentResolver resolver : CustomHandlerMethodArgumentResolverConfig.getResolver()) {
                if (resolver.supportsParameter(parameter)) {
                    result = resolver;
                    this.argumentResolverCache.put(parameter, result);
                    break;
                }
            }
        }
        return result;
    }

    /**
     * 获取class类中的元素
     */
    private List<Field> getDeclaredFields(Class<?> c) {
        // 获取当前类中的元素
        Field[] fields = c.getDeclaredFields();
        List<Field> fieldList = new ArrayList(Arrays.asList(fields));
        //  判断是否存在父类信息，如果存在则递归获取父类下面的元素
        if (!c.getSuperclass().equals(Object.class)) {
            fieldList.addAll(getDeclaredFields(c.getSuperclass()));
        }
        return fieldList;
    }

}
