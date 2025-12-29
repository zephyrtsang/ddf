package com.yelink.dfs.manager;

import com.yelink.dfscommon.dto.CreateServiceNameDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 云端接口
 *
 * @author zhuangwq
 * @Date 2022-7-15 15:46
 */

@FeignClient(name = "push-proxy", url = "${pushProxy.ipPort}")
public interface PushProxyInterface {

    /**
     * 创建dfs服务名
     *
     * @param createServiceNameDTO 服务名对象
     * @return
     */
    @RequestMapping(value = "/serviceNumber", method = RequestMethod.POST)
    ResponseData createServiceName(@RequestHeader(value = "Authorization") String token, @RequestBody CreateServiceNameDTO createServiceNameDTO);

    /**
     * 获取服务名
     *
     * @param
     * @return
     */
    @RequestMapping(value = "/serviceNumber/{serviceName}", method = RequestMethod.GET)
    ResponseData getServiceName(@RequestHeader(value = "Authorization") String token, @PathVariable(value = "serviceName") String serviceName);

}
