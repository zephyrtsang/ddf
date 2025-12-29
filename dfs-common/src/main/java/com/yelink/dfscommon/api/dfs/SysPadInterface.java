package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author xiong
 * @description: 调用dfs用户模块工单统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface SysPadInterface {

    /**
     * 根据设备id查询设备名称
     * @return
     */
    @GetMapping("/inner/pad/name")
    ResponseData getPadName(@RequestParam String mac);

}
