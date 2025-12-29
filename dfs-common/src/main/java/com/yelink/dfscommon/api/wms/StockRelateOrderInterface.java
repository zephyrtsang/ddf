package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.entity.wms.StockRelateOrderEntity;
import com.yelink.dfscommon.entity.wms.dto.InventoryQuantityDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhuangwq
 * @description: 调用仓储模块--出入库关联单据  统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockRelateOrderInterface {

    /**
     * 通过出入库单号获取对象
     *
     * @param stockOrderNumber 出入库单据号
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_relate_order/one")
    ResponseData getOneByStockOrderNumber(@RequestParam(value = "stockOrderNumber") String stockOrderNumber);

    /**
     * 通过关联单号获取对象
     *
     * @param relateOrderNumbers 关联单号
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_relate_order/list")
    ResponseData getListByRelateNumber(@RequestParam(value = "relateOrderNumbers") String relateOrderNumbers,
                                       @RequestParam(value = "inOrOutType", required = false) String inOrOutType);

    /**
     * 通过出入库单据id获取列表
     *
     * @param orderIds 出入库单据id
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_relate_order/list/orderIds")
    ResponseData getListByStockOrderIds(@RequestBody List<Integer> orderIds);

    /**
     * 保存
     *
     * @param stockRelateOrderEntity
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_relate_order/save")
    ResponseData save(@RequestBody StockRelateOrderEntity stockRelateOrderEntity);

    /**
     * 查询关联采购收货单的采购入库单的实际入库数量
     * @param
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/stock_relate_order/inventory_quantity")
    ResponseData getPurchaseInventoryQuantity(@RequestBody InventoryQuantityDTO inventoryQuantityDTO);

}

