package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author xiong
 * @description: 调用dfs隔离工单统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface IsolationInterface {

    /**
     * 数据隔离，根据用户名获取隔离信息
     * @return
     */
    @RequestMapping("/inner/permissions/isolation")
    ResponseData getIsolationDTO(@RequestParam String username);

}
