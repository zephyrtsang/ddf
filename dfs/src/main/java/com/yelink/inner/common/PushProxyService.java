package com.yelink.inner.common;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhuangwq
 * @description 获取云端平台信息
 * @Date 2022/7/15
 */
@Service
@AllArgsConstructor
@Slf4j
public class PushProxyService {
    //    private RestTemplate restTemplate;
//    private WorkPropertise workPropertise;
//    private PushProxyInterface pushProxyInterface;
//    private RedisTemplate redisTemplate;
//    private final String JINGZHI_CLOUD_PLATFORM_TOKEN = "JINGZHI_CLOUD_PLATFORM_TOKEN";
    private final String DFS_SERVICE_ID = "yelinkedb56904f21d4b8d9a61a9296b20f302";

    /**
     * 获取token
     */
    /*public String getJzToken() {
        String accessToken;
        try {
            accessToken = (String) redisTemplate.opsForValue().get(JINGZHI_CLOUD_PLATFORM_TOKEN);
            if (StringUtils.isNotBlank(accessToken)) {
                return accessToken;
            }
            //创建请求对象
            HttpHeaders httpHeaders = new HttpHeaders();
            MultiValueMap<String, String> requestEntity = new LinkedMultiValueMap<>();
            requestEntity.add("grant_type", workPropertise.getPushProxyGrantType());
            requestEntity.add("client_id", workPropertise.getPushProxyClientId());
            requestEntity.add("client_secret", workPropertise.getPushProxyClientSecret());
            requestEntity.add("username", workPropertise.getPushProxyUsername());
            requestEntity.add("password", workPropertise.getPushProxyPassword());
            HttpEntity<MultiValueMap> request = new HttpEntity<>(requestEntity, httpHeaders);
            ResponseEntity<ResponseData> responseEntity = restTemplate.postForEntity(
                    workPropertise.getPushProxyIpPort() + "/auth/oauth/token", request, ResponseData.class
            );
            AppsToken token = JacksonUtil.getResponseObject(responseEntity.getBody(), AppsToken.class);
            accessToken = "Bearer " + token.getAccess_token();
            redisTemplate.opsForValue().set(JINGZHI_CLOUD_PLATFORM_TOKEN, accessToken, (long) token.getExpires_in() - 50, TimeUnit.SECONDS);
            return accessToken;
        } catch (Exception e) {
            log.error("获取token失败", e);
            return null;
        }
    }*/

    /**
     * 创建dfs服务名，返回服务名id
     */
    public String getServiceIdByDfsService() {
        /*String token = getJzToken();
        if (StringUtils.isBlank(token)) {
            return null;
        }
        try {
            // 获取dfs服务名，如果不存在则创建dfs服务名
            ResponseData getRes = pushProxyInterface.getServiceName(token, serviceNickName);
            if (ResponseData.IOT_SUCCESS_CODE.equals(getRes.getCode()) && getRes.getData() != null) {
                Map<String, Object> getResMap = JacksonUtil.getResponseObject(getRes, new TypeReference<Map<String, Object>>() {});
                return (String) getResMap.get(Constant.SERVICE_ID);
            }

            CreateServiceNameDTO dto = CreateServiceNameDTO.builder().serviceName(serviceNickName).build();
            ResponseData createRes = pushProxyInterface.createServiceName(token, dto);
            if (ResponseData.IOT_SUCCESS_CODE.equals(createRes.getCode()) && createRes.getData() != null) {
                Map<String, Object> createResMap = JacksonUtil.getResponseObject(createRes, new TypeReference<Map<String, Object>>() {});
                return (String) createResMap.get(Constant.SERVICE_ID);
            }
            return null;
        } catch (Exception e) {
            log.error("调用云端服务失败", e);
            return null;
        }*/
        return DFS_SERVICE_ID;
    }
}
