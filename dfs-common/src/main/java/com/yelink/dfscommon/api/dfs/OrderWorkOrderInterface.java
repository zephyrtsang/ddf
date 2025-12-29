package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @Description: 调用工单订单关联接口
 * @Author: zengzhengfu
 * @Date: 2022/10/8
 */
@FeignClient(value = "dfs", path = "/api")
public interface OrderWorkOrderInterface {

    @RequestMapping("/inner/get/orderWorkOrder/by/workOrderId")
    ResponseData getByWorkOrderId(@RequestParam(value = "workOrderId") Integer workOrderId, @RequestParam(value = "orderType") String orderType);
}
