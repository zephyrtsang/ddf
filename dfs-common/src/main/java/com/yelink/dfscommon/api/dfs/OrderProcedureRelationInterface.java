package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.ams.OrderProcedureFinishEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 20:50
 */
@FeignClient(value = "dfs", path = "/api")
public interface OrderProcedureRelationInterface {

    /**
     * 获取生产订单的成品率
     *
     * @param productOrderNumbers 生产订单号
     * @return
     */
    @RequestMapping("/inner/get/yield/by/product/order")
    ResponseData getYieldByProductOrders(@RequestBody List<String> productOrderNumbers);

    /**
     * 通过生产订单号获取订单工序表
     *
     * @param productOrderNumber 生产订单号
     * @return
     */
    @RequestMapping("/inner/get/list")
    ResponseData getListByProductOrderNumber(@RequestParam(value = "productOrderNumber") String productOrderNumber);

    @RequestMapping("/inner/list/order/procedure/finish")
    ResponseData listProductOrderProcedureFinish(@RequestBody List<String> productOrderNumbers);

    /**
     * 更新生产订单工序完成数
     *
     * @param orderProcedureFinishes
     * @return
     */
    @RequestMapping("/inner/update/product_order/finish_sum")
    ResponseData saveOrUpdateProductOrderProcedureFinishSum(@RequestBody List<OrderProcedureFinishEntity> orderProcedureFinishes);
}
