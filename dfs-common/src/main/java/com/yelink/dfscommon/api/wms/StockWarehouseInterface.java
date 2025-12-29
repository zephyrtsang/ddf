package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.wms.StockWarehouseSelectDTO;
import com.yelink.dfscommon.entity.wms.WarehouseEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhuangwq
 * @description: 调用仓储模块--仓库  统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockWarehouseInterface {

    /**
     * 根据仓库名称获取仓库
     *
     * @param selectDTO 查询条件
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_warehouse/list")
    ResponseData getList(@RequestBody StockWarehouseSelectDTO selectDTO);

    /**
     * 根据仓库code获取仓库对象
     *
     * @param warehouseCode 仓库编码
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_warehouse/one")
    ResponseData getOne(@RequestParam(value = "warehouseCode") String warehouseCode);

    /**
     * 根据仓库id获取仓库对象
     *
     * @param warehouseId 仓库id
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_warehouse/oneById")
    ResponseData getOneById(@RequestParam(value = "warehouseId") Integer warehouseId);

    /**
     * 批量保存
     *
     * @param
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_warehouse/save_or_update/batch")
    ResponseData saveOrUpdateBatch(@RequestBody List<WarehouseEntity> list);

    /**
     * 批量保存
     *
     * @param
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/stocks/warehouse/default/selectDefaultWarehouse")
    ResponseData selectDefaultWarehouse();

}

