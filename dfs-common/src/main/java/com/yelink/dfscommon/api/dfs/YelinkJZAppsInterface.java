package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.AppMessageDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * @author zhuangwq
 * @description: 调用dfs维修模块统一接口
 * @time 2021/7/22 17:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface YelinkJZAppsInterface {

    /**
     * 发送新消息至精制
     *
     * @param appMessageDTO
     */
    @RequestMapping(value = "/jingzhi/push/batchMsg", method = RequestMethod.POST)
    void pushMessage( @RequestBody AppMessageDTO appMessageDTO);
}
