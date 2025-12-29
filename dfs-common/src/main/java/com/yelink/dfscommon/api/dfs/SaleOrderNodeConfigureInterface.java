package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/8/31 17:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface SaleOrderNodeConfigureInterface {

    /**
     * 销售订单状态改变时，销售订单关联多个物料，根据物料数量拆分多个订单进行保存,并绑定节点定义
     *
     * @param entity
     * @return
     */
    @PostMapping("/inner/sale/order/node/update/sate")
    ResponseData updateSate(@RequestBody SaleOrderEntity entity);

    /**
     * 查询销售订单物料关联的上报节点的配置代码
     *
     * @param materialCode
     * @param saleOrderNumber
     * @return
     */
    @GetMapping("/inner/sale/order/node/get/material")
    ResponseData getByMaterial(@RequestParam(value = "saleOrderNumber") String saleOrderNumber, @RequestParam(value = "materialCode") String materialCode);

    /***
     * 查询已绑定的配置代号的订单编号列表
     * @return
     */
    @GetMapping("/inner/sale/order/node/list/bind")
    ResponseData getBindNodeOrderList();

}
