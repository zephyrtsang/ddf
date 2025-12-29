package com.yelink.dfscommon.api.ams;

import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @description: 物料批次
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "ams", path = "/ams")
public interface ProductOrderInterface {

    /**
     * 通过生产订单号获取生产单号
     * 
     * @param productOrderNumbers
     * @return
     */
    @RequestMapping("/v1/open/product_orders/get/by/numbers")
    ResponseData getProductOrdersByNumbers(@RequestBody List<String> productOrderNumbers);

    /**
     * 插入生效的订单
     * @param dto 入参
     * @return
     */
    @RequestMapping("/v1/open/product_orders/insert/released2")
    ResponseData addReleasedProductOrder(@RequestBody ProductOrderEntity dto);
}
