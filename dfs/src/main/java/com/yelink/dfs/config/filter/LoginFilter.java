package com.yelink.dfs.config.filter;


import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.keycloak.AccessTokenResponse;
import com.yelink.dfs.entity.keycloak.AuthTokenDTO;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.keycloak.IAuthService;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.IpUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static com.yelink.dfs.constant.Constant.KEY_CLOAK;
import static com.yelink.dfs.constant.Constant.SPRING_SECURITY;

/**
 * @Description: 登录接口拦截，进行日志记录
 * @Author: zengzhengfu
 * @Date: 2021/4/13
 */
@Slf4j
public class LoginFilter implements Filter {

    private static final String UTF_8 = "UTF-8";
    private final OperationLogService operationLogService;
    private final WorkPropertise workPropertise;
    private final IAuthService iAuthService;

    public LoginFilter(OperationLogService operationLogService, WorkPropertise workPropertise, IAuthService iAuthService) {
        this.operationLogService = operationLogService;
        this.workPropertise = workPropertise;
        this.iAuthService = iAuthService;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void doFilter(ServletRequest arg0, ServletResponse arg1, FilterChain arg2) throws IOException, ServletException {
        //获取ip、uri、入参
        String remoteIp = IpUtil.getRemoteIp((HttpServletRequest) arg0);
        String requestUri = ((HttpServletRequest) arg0).getRequestURI();
        String ua = ((HttpServletRequest) arg0).getHeader(Constant.HEADER_USER_AGENT);
        StringBuilder sb = new StringBuilder();
        InputStream inputStream = null;
        BufferedReader bufferedReader = null;

        //if (!MediaType.APPLICATION_JSON_VALUE.equals(arg0.getContentType())) {
         //   throw new ResponseException("获取Request Headers ContentType错误: " + arg0.getContentType());
        //}

        BodyReaderRequestWrapper wrapper = new BodyReaderRequestWrapper((HttpServletRequest) arg0);
        try {
            inputStream = wrapper.getInputStream();
            bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            log.error("", e);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error("", e);
                }
            }
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException e) {
                    log.error("", e);
                }
            }
        }
        AuthTokenDTO authTokenDTO = JSON.parseObject(sb.toString(), AuthTokenDTO.class);
        String requestJson = sb.toString();
        String respJson = "";
        if (workPropertise.getOauthType().equals(KEY_CLOAK)) {
            AccessTokenResponse token;
            ResponseData fail;
            try {
                token = iAuthService.getToken(authTokenDTO.getGrantType(), authTokenDTO.getUsername(), authTokenDTO.getPassword(), authTokenDTO.getRefreshToken());
//                ResponseData success = success(JsonConvertUtil.Convert(token));
                ResponseData success = ResponseData.success(token);
                respJson = JacksonUtil.toJSONString(success);
            } catch (Exception e){
                /*if (e instanceof NotAuthorizedException ){
                    fail = ResponseData.fail(RespCodeEnum.USER_OR_PASSWORD_ERROR);
                }else if (e instanceof NotAllowedException){
                    fail = ResponseData.fail(RespCodeEnum.USER_LOCKED);
                } else {
                    fail = ResponseData.fail();
                }*/
                fail = ResponseData.fail(e.getMessage());
                respJson = JacksonUtil.toJSONString(fail);
            }
        } else if (workPropertise.getOauthType().equals(SPRING_SECURITY)) {
            //转换成代理类
            ResponseWrapper wrapperResponse = new ResponseWrapper((HttpServletResponse) arg1);
            arg2.doFilter(arg0, wrapperResponse);
            //获取出参
            byte[] content = wrapperResponse.getContent();
            respJson = new String(content, StandardCharsets.UTF_8);
        }
        ServletOutputStream out = arg1.getOutputStream();
        out.write(respJson.getBytes(StandardCharsets.UTF_8));
        out.flush();
        //异步处理日志
        operationLogService.dealLoginLog(requestJson, respJson, remoteIp, requestUri, ua, authTokenDTO.getUsername());
    }

    @Override
    public void init(FilterConfig arg0) throws ServletException {

    }
}
