package com.yelink.dfs.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: spring容器实列化
 * @author: shuang
 * @time: 2020/7/6
 */
@Slf4j
@Component
public class NacosUtil {

    /**
     * 查询nacos注册服务列表
     * @return
     */
    private static List<String> getNacosServiceNames() {
        try {
            NacosDiscoveryProperties discoveryProperties = SpringUtil.getBean(NacosDiscoveryProperties.class);
            String url = "http://" + discoveryProperties.getServerAddr() + "/nacos/v1/ns/catalog/services?hasIpCount=true&pageNo=1&pageSize=" + Integer.MAX_VALUE;
            MultiValueMap<String, String> requestEntity = new LinkedMultiValueMap<>();
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestEntity);
            RestTemplate restTemplate = SpringUtil.getBean(RestTemplate.class);
            ResponseEntity<JSONObject> responseEntity = restTemplate.exchange(url, HttpMethod.GET, request, JSONObject.class);
            List<LinkedHashMap<String, String>> list = (List) responseEntity.getBody().get("serviceList");
            List<String> serviceNames = list.stream().map(o -> o.get("name")).collect(Collectors.toList());
            return serviceNames;
        } catch (Exception e) {
            log.error("查询nacos服务列表错误" + e.getMessage());
        }
        return new ArrayList<>();
    }

    public static List<String> getServiceNames() {
        List<String> serviceNames = getNacosServiceNames();
        // 添加默认的空服务名
        if (CollectionUtils.isNotEmpty(serviceNames)) {
            serviceNames.add("");
        }
        return serviceNames;
    }
}
