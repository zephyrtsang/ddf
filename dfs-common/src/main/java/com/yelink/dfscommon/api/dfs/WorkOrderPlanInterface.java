package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;



/**
 * @author zengzhengfu
 * @description: 调用dfs工单计划统一接口
 * @time 2021/3/6 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface WorkOrderPlanInterface {

    /**
     * 获取指定日期的计划数
     *
     * @param date
     * @return
     */
    @RequestMapping("/inner/work/order/plan/quantity")
    ResponseData getPlanQuantityByDate(@RequestParam(value = "date") Long date);
    


}
