package com.yelink.dfs.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.entity.common.MultipartFileResource;
import com.yelink.dfs.entity.terminal.dto.TokenDTO;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.SignatureUtils;
import com.yelink.dfscommon.utils.UrlUtil;
import com.yelink.inner.entity.AppsToken;
import lombok.Data;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.util.TimeValue;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.net.ssl.SSLContext;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.ssl.TrustStrategy;


/**
 * @Description: 对外API工具类
 * @Author: zhuangwq
 * @Date: 2023/3/3
 */
@Data
@Slf4j
@ToString
@Getter
public class ExtApiUtil {

    private static String DEV = "dev";
    private static String OPEN = "open";
    private static String JINGZHI = "jingzhi";

    /**
     * 生成请求头
     */
    private static HttpHeaders generateHttpHeaders(ExtRequestReq req) {
        WorkPropertise workPropertise = SpringUtil.getBean(WorkPropertise.class);
        String timestamp = DateUtil.getUTCTimeStr();
        // 自然数，只要确保数据唯一即可，防止重复请求
        String signatureNonce = UUID.randomUUID().toString();
        // 请求头公共参数
        HttpHeaders header = new HttpHeaders();
        header.add("AccessKeyId", workPropertise.getAccessKeyId());
        header.add("SignatureNonce", signatureNonce);
        header.add("Timestamp", timestamp);
        header.setContentType(req.getExtApiConfig().getMediaType());
        header.add(Constants.API_TYPE, Constants.INNER_API);
        //当前登录用户的token
        if (StringUtils.isNotEmpty(req.getToken())) {
            header.set("Authorization", req.getToken());
        }

        try {
            //签名参数
            Map<String, String> map = new HashMap<>();
            map.put("AccessKeyId", workPropertise.getAccessKeyId());
            map.put("Timestamp", timestamp);
            map.put("SignatureNonce", signatureNonce);
            if (null != req.getParam()) {
                map.putAll(req.getParam());
            }
            header.add("Signature", SignatureUtils.generate(req.getExtApiConfig().getHttpMethod().name(), map, workPropertise.getAccessKeySecret()));
        } catch (Exception e) {
            log.error("DFS签名失败", e);
            throw ResponseException.of("DFS签名失败");
        }
        return header;
    }

    /**
     * 生成请求头
     */
    private static HttpHeaders generateLocalHttpHeaders(ExtRequestReq req) {
        // 请求头公共参数
        HttpHeaders header = new HttpHeaders();
        //当前登录用户的token
        if (StringUtils.isNotEmpty(req.getToken())) {
            header.set("Authorization", req.getToken());
        }
        header.add(Constants.API_TYPE, Constants.INNER_API);
        return header;
    }

    /**
     * 调用接口
     */
    @ExceptionCatch
    public static JSONObject call(ExtRequestReq req) {
        String url;
        HttpEntity<Object> httpEntity;
//        WorkPropertise workPropertise = SpringUtil.getBean(WorkPropertise.class);
        // 本地运行
//        if (workPropertise.getEnvironment().equals(DEV)) {
//            String token = null;
//            // 本地无需/openApi/dfs路径
//            String dfsUrl = req.getExtApiConfig().getPath().replace("/openApi/dfs", "");
//            // 如果为精制接口，端口号改成8301，如果为第三方OPEN接口，端口号改成8080，避免SSL认证失败，其他情况为8000
//            if (req.getExtApiConfig().getService().equals(JINGZHI)) {
//                url = workPropertise.getLocalHostGateway().replace("http", "https").replace("8000", "8301") + dfsUrl;
//            } else if (req.getExtApiConfig().getService().equals(OPEN)) {
//                url = workPropertise.getLocalHostGateway().replace("8000", "8080") + dfsUrl;
//            } else {
//                url = workPropertise.getLocalHostGateway() + dfsUrl;
//            }
//            // 本地调试默认使用yelinkoncall用户获取token信息
//            token = getDfsToken();
//
//            // 请求参数不为空时，拼接参数
//            if (!CollectionUtils.isEmpty(req.getParam())) {
//                url = url.concat("?").concat(UrlUtil.generateQueryString(req.getParam(), true));
//            }
//
//            // 生成请求头
//            req.setToken(token);
//            httpEntity = new HttpEntity<>(req.getBody(), generateLocalHttpHeaders(req));
//        }
        // 调用外部接口
//        else {
        // 如果调用的服务为open接口，走Nginx8080端口，其余情况走IOT 8301网关
        if (req.getExtApiConfig().getService().equals(OPEN)) {
            url = req.getDFSUrl();
        } else {
            url = req.getIOTUrl();
        }
        // 请求参数不为空时，拼接参数
        if (!CollectionUtils.isEmpty(req.getParam())) {
            url = url.concat("?").concat(UrlUtil.generateQueryString(req.getParam(), false));
        }
        // 生成请求头
        httpEntity = new HttpEntity<>(req.getBody(), generateHttpHeaders(req));
//        }
        log.info("dfs->" + req.getExtApiConfig().getService() + " req {} {} {}" + (req.getBody() != null ? " body: {}" : ""), req.getExtApiConfig().getHttpMethod().name(), url,
                req.getExtApiConfig().getInterfaceName(), req.getBody() != null ? req.getBody() : "");
        // 发送请求，获取返回的数据
        RestTemplate restTemplate = SpringUtil.getBean(RestTemplate.class);
        ResponseEntity<JSONObject> responseEntity;
        JSONObject result;
        try {
            responseEntity = restTemplate.exchange(url, req.getExtApiConfig().getHttpMethod(), httpEntity, JSONObject.class);
            result = responseEntity.getBody();
            log.info(req.getExtApiConfig().getService() + "响应：{}", responseEntity);
        } catch (HttpServerErrorException.ServiceUnavailable e) {
            // 捕获特定异常报错[服务不可用]，不往外抛，其他异常正常抛出
            log.error(String.valueOf(e));
            result = null;
        } catch (HttpClientErrorException.NotFound e) {
            // 404 需抛出异常，提醒用户及时调整url
            throw new ResponseException(RespCodeEnum.API_NOT_FOUND.fmtDes(url));
        }
        return result;
    }

    public static JSONObject callWithFormData(ExtRequestReq req, Map<String, Object> formDataParams, Integer timeoutMillis) {
        ExtApiConfig extApiConfig = req.getExtApiConfig();
        // 如果调用的服务为open接口，走Nginx8080端口，其余情况走IOT 8301网关
        String url = extApiConfig.getService().equals(OPEN)?req.getDFSUrl():req.getIOTUrl();

        // 构建multipart/form-data请求体
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // 添加所有form-data参数
        if (!CollectionUtils.isEmpty(formDataParams)) {
            for (Map.Entry<String, Object> entry : formDataParams.entrySet()) {
                if (entry.getValue() instanceof MultipartFile) {
                    // 文件参数
                    body.add(entry.getKey(), new MultipartFileResource((MultipartFile) entry.getValue()));
                } else if (entry.getValue() != null) {
                    // 普通参数
                    body.add(entry.getKey(), entry.getValue().toString());
                }
            }
        }
        // 添加原有的URL参数（如果有，作为查询字符串）
        if (!CollectionUtils.isEmpty(req.getParam())) {
            url = url.concat("?").concat(UrlUtil.generateQueryString(req.getParam(), false));
        }

        // 生成请求头
        HttpHeaders headers = generateHttpHeaders(req);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> httpEntity = new HttpEntity<>(body, headers);


        log.info("dfs->{} form-data req {} {} {} with params: {}",
                extApiConfig.getService(),
                extApiConfig.getHttpMethod().name(),
                url,
                extApiConfig.getInterfaceName(),
                formDataParams);

        // 获取RestTemplate并设置超时
        RestTemplate restTemplate = timeoutMillis != null? createRestTemplateWithTimeout(timeoutMillis) : SpringUtil.getBean(RestTemplate.class);
        ResponseEntity<JSONObject> responseEntity;
        JSONObject result;

        try {
            responseEntity = restTemplate.exchange(url, extApiConfig.getHttpMethod(), httpEntity, JSONObject.class);
            result = responseEntity.getBody();
            log.info("{}响应：{}", extApiConfig.getService(), responseEntity);
        } catch (HttpServerErrorException.ServiceUnavailable e) {
            log.error("Service unavailable error: {}", e.getMessage());
            result = null;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseException(RespCodeEnum.API_NOT_FOUND.fmtDes(url));
        } catch (Exception e) {
            log.error("Form data request failed: {}", e.getMessage());
            throw new RuntimeException("Form data request failed", e);
        }
        return result;
    }


    public static RestTemplate createRestTemplateWithTimeout(int timeoutMillis) {
        try {
            // 跳过 SSL 验证
            TrustStrategy acceptingTrustStrategy = (X509Certificate[] chain, String authType) -> true;
            SSLContext sslContext = SSLContexts.custom()
                    .loadTrustMaterial(null, acceptingTrustStrategy)
                    .build();

            // 创建 SSL Socket Factory
            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(
                    sslContext,
                    NoopHostnameVerifier.INSTANCE
            );

            // 配置 SocketFactory registry
            Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
                    .register("https", sslSocketFactory)
                    .register("http", new PlainConnectionSocketFactory())
                    .build();

            // 配置连接池管理器
            PoolingHttpClientConnectionManager connectionManager =
                    new PoolingHttpClientConnectionManager(socketFactoryRegistry);
            connectionManager.setMaxTotal(100);
            connectionManager.setDefaultMaxPerRoute(20);

            // 创建 HttpClient 并配置超时
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setConnectionManager(connectionManager)
                    .evictIdleConnections(TimeValue.ofSeconds(30))
                    .setDefaultRequestConfig(org.apache.hc.client5.http.config.RequestConfig.custom()
                            .setConnectTimeout(timeoutMillis, TimeUnit.MILLISECONDS)
                            .setConnectionRequestTimeout(timeoutMillis, TimeUnit.MILLISECONDS)
                            .setResponseTimeout(timeoutMillis, TimeUnit.MILLISECONDS)
                            .build())
                    .build();

            // 创建 RequestFactory 并设置 HttpClient
            HttpComponentsClientHttpRequestFactory requestFactory =
                    new HttpComponentsClientHttpRequestFactory(httpClient);

            // 设置超时（可能已经通过 RequestConfig 设置，但保留以兼容 Spring 的设置）
            requestFactory.setConnectTimeout(timeoutMillis);
            requestFactory.setConnectionRequestTimeout(timeoutMillis);

            return new RestTemplate(requestFactory);
        } catch (Exception e) {
            throw new RuntimeException("创建 SSL 跳过验证的 RestTemplate 失败", e);
        }
    }

    public static String getDfsToken() {
        String token = null;
        String authServerUrl = "http://127.0.0.1:8000/api/oauth/token";
        TokenDTO tokenDTO = TokenDTO.builder()
                .client_id("web-admin-client")
                .client_secret("web-secret-8888")
                .username("yelinkoncall")
                .password("888888")
                .grant_type("password")
                .build();
        HttpEntity<Object> httpEntity = new HttpEntity<>(tokenDTO, new HttpHeaders());
        try {
            RestTemplate restTemplate = SpringUtil.getBean(RestTemplate.class);
            ResponseEntity<String> responseEntity = restTemplate.exchange(authServerUrl, HttpMethod.POST, httpEntity, String.class);
            JSONObject jsonObject = JSON.parseObject(responseEntity.getBody());
            AppsToken data = JSON.parseObject(JSON.toJSONString(jsonObject.get("data")), AppsToken.class);
            // 获取值
            token = data.getAccess_token();
            log.debug("调用token成功: {}", jsonObject);
        } catch (Exception e) {
            log.error("调用token失败: ", e);
        }
        return "Bearer " + token;
    }

    /**
     * 根据上下文获取token
     */
    public static String getTokenBasedOnContext() {
        String token = BaseController.getToken();
        /*Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof KeycloakAuthenticationToken) {
            KeycloakAuthenticationToken keycloakAuth = (KeycloakAuthenticationToken) auth;
            SimpleKeycloakAccount keycloakAccount = (SimpleKeycloakAccount) keycloakAuth.getDetails();
            token = "Bearer " + keycloakAccount.getKeycloakSecurityContext().getTokenString();
        } else if (auth instanceof OAuth2AuthenticationDetails) {
            token = "Bearer " + ((OAuth2AuthenticationDetails) auth.getDetails()).getTokenValue();
        }*/
        return token;
    }

    /**
     * 获取结果
     *
     * @param resultBody
     * @param <T>
     * @return
     */
    public static <T> T generateResult(Result<T> resultBody) {
        if (resultBody != null) {
            if (resultBody.getCode() != null) {
                // 精制成功返回的是0，其他接口成功返回的是200
                if (resultBody.getCode().equals(Result.SUCCESS_CODE) || resultBody.getCode().equals(Result.JZ_SUCCESS_CODE)) {
                    return resultBody.getData();
                } else {
                    throw ResponseException.of("{}|{}", resultBody.getCode(), resultBody.getMessage());
                }
            }
        }
        throw ResponseException.of("系统错误，请稍后再试");
    }

    /**
     * 获取对象结果
     *
     * @param resultBody
     * @param <T>
     * @return
     */
    public static <T> T generateObjectResult(Result<T> resultBody, Class<T> cls) {
        if (resultBody != null) {
            if (resultBody.getCode() != null) {
                // 精制成功返回的是0，其他接口成功返回的是200
                if (resultBody.getCode().equals(Result.SUCCESS_CODE) || resultBody.getCode().equals(Result.JZ_SUCCESS_CODE)) {
                    return JSONArray.parseObject(JSON.toJSONString(resultBody.getData()), cls);
                } else {
                    throw ResponseException.of("{}|{}", resultBody.getCode(), resultBody.getMessage());
                }
            }
        }
        throw ResponseException.of("系统错误，请稍后再试");
    }

    /**
     * 获取数组结果
     *
     * @param resultBody
     * @param <T>
     * @return
     */
    public static <T> List<T> generateArrayResult(Result<T> resultBody, Class<T> cls) {
        if (resultBody != null) {
            if (resultBody.getCode() != null) {
                // 精制成功返回的是0，其他接口成功返回的是200
                if (resultBody.getCode().equals(Result.SUCCESS_CODE) || resultBody.getCode().equals(Result.JZ_SUCCESS_CODE)) {
                    return JSONArray.parseArray(JSON.toJSONString(resultBody.getData()), cls);
                } else {
                    throw ResponseException.of("{}|{}", resultBody.getCode(), resultBody.getMessage());
                }
            }
        }
        throw ResponseException.of("系统错误，请稍后再试");
    }

}
