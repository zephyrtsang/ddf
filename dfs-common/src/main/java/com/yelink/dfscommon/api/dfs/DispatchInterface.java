package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhuangwq
 * @description: 调度模块统一调用dfs接口
 * @time 2021/7/22 17:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface DispatchInterface {

    /**
     * 获取工位从车间开始的树状列表
     *
     * @return
     */
    @GetMapping("/dispatch/facilities/tree/list")
    ResponseData facTreeList();

    /**
     * 判断是否有库存,是否可以入库
     * @return
     */
    @GetMapping("/dispatch/input/ok")
    ResponseData isInput();

    /**
     * 修改报工记录的任务状态
     *
     * @param reportLineId
     * @param state
     * @return
     */
    @GetMapping("/dispatch/update/report/line/state")
    ResponseData updateLineSate(@RequestParam Integer reportLineId, @RequestParam Integer state);
}
