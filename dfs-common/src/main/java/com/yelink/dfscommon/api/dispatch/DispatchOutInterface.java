package com.yelink.dfscommon.api.dispatch;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangxiaocheng
 * @description: 调度模块对外统一dfs接口
 * @time 2021/7/22 17:35
 */
@FeignClient(value = "dfs-dispatch", path = "/dispatch")
public interface DispatchOutInterface {

    /**
     * 入库任务完成
     *
     * @param taskId
     * @return
     */
    @RequestMapping("/input/task/completed")
    ResponseData inputCompleted(@RequestParam String taskId,@RequestParam Integer state);
}
