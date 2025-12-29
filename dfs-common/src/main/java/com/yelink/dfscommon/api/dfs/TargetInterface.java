package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.target.ConsumptionEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @author shiqidi
 */
@FeignClient(value = "dfs", path = "/api")
public interface TargetInterface {

    /**
     * 获取指标限制中，禁行的生产订单号
     * @param orderNumbers 所有生产订单号
     * @return 禁行的生产订单号
     */
    @RequestMapping("/inner/target-limit/forbid/product-orders")
    ResponseData forbidProductOrders(@RequestBody List<String> orderNumbers);

    /**
     * 能耗假数据保存。 当前不支持班次能耗
     * @param consumption 入参
     * @return 结果
     */
    @RequestMapping("/inner/faker-target/consumption")
    ResponseData fakerTargetConsumption(@RequestBody ConsumptionEntity consumption);

}
