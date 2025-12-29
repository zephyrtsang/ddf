package com.yelink.dfs.entity.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.beust.jcommander.internal.Maps;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.service.target.ApiTransformService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.HttpMethod;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptException;
import java.util.Map;
import java.util.Objects;


/**
 * api转换调用
 * @author shiqidi
 */
@Data
@ToString
@Slf4j
public class ApiTransformInvoker {

    private static final String AUTHORIZATION = "Authorization";

    // 库里面的参数
    /**
     * url
     */
    @NotNull
    private String url;

    /**
     * 请求方式
     */
    @NotNull
    private HttpMethod requestMethod;

    /**
     * 请求头
     */
    private String requestHeader;

    /**
     * 开启脚本_转换脚本： 入参-param
     */
    @NotNull
    private Boolean reqParamScriptEnable;

    /**
     * 开启脚本_转换脚本： 入参-body
     */
    @NotNull
    private Boolean reqBodyScriptEnable;

    /**
     * 开启脚本_转换脚本： 出参-body
     */
    @NotNull
    private Boolean resBodyScriptEnable;


    /**
     * 转换脚本： 入参-param
     */
    private String reqParamScript;

    /**
     * 转换脚本： 入参-body
     */
    private String reqBodyScript;

    /**
     * 转换脚本： 出参
     */
    private String resBodyScript;


    // 额外参数
    /**
     * 请求头，补充/替换
     */
    @JsonIgnore
    private Map<String, String> extraReqHeader;

    /**
     * 请求参数，拼接与请求头
     */
    @JsonIgnore
    private Map<String, Object> replaceReqParam;
    /**
     * 请求体， 直接替换
     */
    @JsonIgnore
    private Object replaceReqBody;

    public Map<String, String> calHeader() {
        try {
            Map<String, String> headers = JacksonUtil.parseObject(requestHeader, new TypeReference<Map<String, String>>() {
            });
            if(CollUtil.isEmpty(headers)) {
                headers = Maps.newHashMap();
            }
            if(CollUtil.isNotEmpty(extraReqHeader)) {
                headers.putAll(extraReqHeader);
            }
            // 增加dfs内置的token
            if(!headers.containsKey(AUTHORIZATION)) {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    //添加token
                    String authorization = request.getHeader(AUTHORIZATION);
                    if (StringUtils.isNotBlank(authorization)) {
                        headers.put(AUTHORIZATION, authorization);
                    }
                }
            }
            return headers;
        }catch (Exception e) {
            throw new ResponseException("[请求头]格式异常, 请检查!");
        }
    }

    public String calUrl() {
        if(StringUtils.isEmpty(this.url)) {
            throw new ResponseException("调用的url为空!");
        }
        // 1. 如果存在替换的，直接替换
        if(CollUtil.isNotEmpty(this.replaceReqParam)) {
            return buildParamUrl(this.replaceReqParam);
        }
        // 2. 使用脚本转换(这里可以认为函数不需要入参，即返回一个固定值, 这个值的格式与replaceReqParam一致)
        if(this.reqParamScriptEnable) {
            Object o = jsTransform(this.reqParamScript, null, "[入参-param]");
            try {
                Map<String, Object> reqParam = JacksonUtil.convertObject(o, new TypeReference<Map<String, Object>>() {
                });
                return buildParamUrl(reqParam);
            }catch (Exception e) {
                throw new ResponseException("[入参-param]转换脚本的结果非对象, 请检查脚本返回格式!");
            }
        }
        // 3. 什么都没有则直接返回
        return this.url;
    }

    private String buildParamUrl(Map<String, Object> mapParam) {
        if(CollUtil.isEmpty(mapParam)) {
            return this.url;
        }
        String params = mapParam.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + (Objects.isNull(entry.getValue())? "" : entry.getValue().toString()))
                .reduce((a, b) -> a + "&" + b)
                .orElse("");
        return this.url + "?" + params;
    }

    public String calBody() {
        Object o = null;
        // 1. 如果存在替换的，直接替换
        if(this.replaceReqBody != null) {
            o = this.replaceReqBody;
        }else if(this.reqBodyScriptEnable) {
            o = jsTransform(this.reqBodyScript, null, "[入参-body]");
        }
        return JacksonUtil.toJSONStringIfNull(o);
    }
    public Object invoke() {
        Object responseBody = http(this.getRequestMethod(), this.calUrl(), this.calHeader(), this.calBody());
        if(this.resBodyScriptEnable) {
            return jsTransform(this.resBodyScript, responseBody, "[出参-body]" + JacksonUtil.toJSONString(responseBody));
        }else {
            return responseBody;
        }
    }


    public static Object jsTransform(String script, Object input, String scriptName) {
        if(StrUtil.isBlank(script)) {
            throw new ResponseException("javaScript" + scriptName + "脚本为空");
        }
        try {
            ScriptEngineFactory factory  = new NashornScriptEngineFactory();
            ScriptEngine engine = factory .getScriptEngine();
            script = "var scriptFunc = " + script + "; scriptFunc(data);";
            // 将 data 变量传递给脚本引擎
            engine.put("data", input);
            engine.eval(script);
            Invocable jsInvoke = (Invocable) engine;
            //java中调用js
            Object jsObj = jsInvoke.invokeFunction("scriptFunc", input);
            return ApiTransformService.jsToJava(jsObj);
        } catch (ScriptException | NoSuchMethodException e) {
            throw new ResponseException("javaScript" + scriptName + "脚本执行异常, 请检查语法或入参. " + e.getMessage());
        }
    }

    public Object http(HttpMethod requestMethod, String url, Map<String, String> requestHeader, String requestBody) {
        RestTemplate restTemplate = SpringUtil.getBean(RestTemplate.class);
        HttpHeaders headers = new HttpHeaders();
        if (!CollUtil.isEmpty(requestHeader)) {
            headers.setAll(requestHeader);
        }
        HttpEntity<String> httpEntity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Object> response;
        try {
            assert restTemplate != null;
            log.info("调用api转换接口: url: {}, method: {}, body: {}", url, requestMethod, requestBody);
            response = restTemplate.exchange(url, requestMethod.toHttpMethod(), httpEntity, Object.class);
        } catch (Exception e) {
            throw new ResponseException("调用接口失败, error:" + e.getMessage());
        }
        if (!HttpStatus.OK.equals(response.getStatusCode())) {
            throw new ResponseException("调用接口未成功, msg：{}" + response);
        }
        return response.getBody();
    }

}
