package com.yelink.dfs.config.third;

import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


/**
 * @Description: 第三方认证实体
 * @Author: zengzhengfu
 * @Date: 2023/12/8
 */
@Slf4j
@Component
public class ThirdAuthenticationService {

    @Autowired
    BusinessConfigValueService businessConfigValueService;
    @Autowired
    RestTemplate restTemplate;


    /*public Authentication attemptAuthentication(KeycloakAuthenticationException ex, HttpServletRequest request, HttpServletResponse response) throws KeycloakAuthenticationException {
        //如果不是keycloak鉴权不通过的错误则正常抛出
        boolean equals = ex.getMessage().equals("Invalid authorization header, see WWW-Authenticate header for details");
        if (!equals) {
            throw ex;
        }
        //如果不启用配置则正常抛出
        String enable = businessConfigValueService.getValueByRedis(ConfigConstant.THIRD_AUTHENTICATION_ENABLE);
        if (!Constant.TRUES.equals(enable)) {
            throw ex;
        }

        String interfaceAddr = businessConfigValueService.getValue(ConfigConstant.THIRD_AUTHENTICATION_INTERFACE).replace("\"", "");
        try {
            //创建请求对象
            HttpHeaders httpHeaders = new HttpHeaders();
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String header = headerNames.nextElement();
                httpHeaders.set(header, request.getHeader(header));
            }
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            MultiValueMap<String, Object> requestEntity = new LinkedMultiValueMap<>();
            HttpEntity<MultiValueMap> entity = new HttpEntity<>(requestEntity, httpHeaders);
            ResponseEntity<ResponseData> responseEntity = restTemplate.postForEntity(interfaceAddr, entity, ResponseData.class);
            ResponseData body = responseEntity.getBody();

            ThirdAuthDTO tokenDTO = JSON.parseObject(JSON.toJSONString(body.getData()), ThirdAuthDTO.class);
            ThirdAuthenticationToken token = new ThirdAuthenticationToken(tokenDTO.getPrincipal(), tokenDTO.getToken(), null);
            return token;
        } catch (Exception e) {
            log.error("获取token失败", e);
            return null;
        }

    }*/

}
