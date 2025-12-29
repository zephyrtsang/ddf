package com.yelink.dfscommon.api.control;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhuangwq
 * @description: 调用控制模块统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "dfs-control", path = "/control")
public interface ControlInterface {

    /**
     * 清空该产线实例下，连续生产的作业工单任务列表
     *
     * @param lineId 产线实例Id
     * @return
     */
    @RequestMapping(value = "/empty/task/list", method = RequestMethod.GET)
    ResponseData emptyTaskList(@RequestParam Integer lineId);

    /**
     * 根据作业工单号，获取连续生产任务详情
     *
     * @param operationOrderNumber 作业工单号
     * @return
     */
    @RequestMapping(value = "/get/task/detail", method = RequestMethod.GET)
    ResponseData getTaskEntity(@RequestParam(value = "operationOrderNumber") String operationOrderNumber);

}

