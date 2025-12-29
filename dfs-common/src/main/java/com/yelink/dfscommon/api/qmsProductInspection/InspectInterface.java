package com.yelink.dfscommon.api.qmsProductInspection;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.qmsProductInspection.InspectSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 调用检验单统一接口
 */
/*@FeignClient(value = "qms-product-inspection", path = "/qms/product")
public interface InspectInterface {
    *//**
     * 检验单 - 列表-按单,分页查询检验单和对应分录明细
     *//*
    @ExceptionCatch
    @PostMapping("/v1/open/inspects/page/order")
    ResponseData pageOrder(@RequestBody InspectSelectDTO selectDTO);

    *//**
     * 检验单-列表-按物料
     *//*
    @ExceptionCatch
    @PostMapping("/v1/open/inspects/page/order/material")
    ResponseData pageOrderMaterial(@RequestBody InspectSelectDTO selectDTO);


}*/

