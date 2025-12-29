package com.yelink.dfscommon.api.ams;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.entity.ams.dto.ProductOrderPlanPushRecordAddDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * @author sunwu
 * @Date 2024/4/12 10:50
 */
@FeignClient(value = "ams", path = "/ams")
public interface ProductOrderDailyPlanInterface {

    /**
     * 根据生产订单编码获取日计划列表
     *
     * @param productOrderNumber 生产订单编码
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/product_orders/daily/list")
    ResponseData dailyPlanList(@RequestParam(value = "productOrderNumber") String productOrderNumber);

    /**
     * 新增生产订单订单计划下推记录
     *
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/product_orders/add/push/record")
    ResponseData addDailyPlanPushRecord(@RequestBody List<ProductOrderPlanPushRecordAddDTO> productOrderPlanPushRecordAddDTOS);

}
