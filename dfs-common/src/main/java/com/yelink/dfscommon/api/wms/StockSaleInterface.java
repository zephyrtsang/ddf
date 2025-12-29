package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.wms.StockSaleCreateReq;
import com.yelink.dfscommon.dto.wms.StockSaleNumberReq;
import com.yelink.dfscommon.dto.wms.StockSaleUpdateReq;
import com.yelink.dfscommon.entity.wms.SaleMaterialDetailEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author
 * @description: 调用销售出库模块
 * @time 2022/03/05
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockSaleInterface {

    /**
     * 根据销售订单获取销售出库数据
     *
     * @param saleOrderNumber 销售订单
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/get/stocks/by/saleOrder")
    ResponseData getStocksBySaleOrderNumber(@RequestParam(value = "saleOrderNumber") String saleOrderNumber);

    /**
     * 通过销售订单号获取出库数量、退货数量
     *
     * @param saleOrderNumbers 销售订单号
     * @return
     */
    @RequestMapping("/stock_sale/back/fill/quantity")
    ResponseData backFillQuantity(@RequestBody List<String> saleOrderNumbers);

    /**
     * 保存并生效/保存并完成/编辑 销售出库单
     *
     * @param req
     * @return
     */
    @RequestMapping("/v1/open/stock/sale/out/update")
    ResponseData outOrderUpdate(@RequestBody StockSaleUpdateReq req);

    /**
     * 销售出入库单详情
     *
     * @param req
     * @return
     */
    @RequestMapping("/v1/open/stock/sale/details")
    ResponseData outOrderDetails(@RequestBody StockSaleNumberReq req);

    /**
     * 销售出入库单详情
     *
     * @param req
     * @return
     */
    @RequestMapping("/v1/open/stock/sale/simple/details")
    ResponseData getSimpleDetails(@RequestBody StockSaleNumberReq req);
    ///**
    // * 销售出入库单详情
    // *
    // * @return
    // */
    //@RequestMapping("/v1/open/stock/sale/get/sale/order")
    //ResponseData getSaleOrderByStockOrder(@RequestParam(value = "stockOrder") String stockOrder);


    /**
     * 销售出入库单提交批次接口
     *
     * @param saleMaterialDetailEntityList
     * @return
     */
    @RequestMapping("/v1/open/stock/sale/pda/update/materialDetails")
    ResponseData pdaUpdateMaterialDetails(@RequestBody List<SaleMaterialDetailEntity> saleMaterialDetailEntityList);


    /**
     * 删除物料明细接口
     *
     * @param materialDetailsId
     * @return
     */
    @RequestMapping("/v1/open/stock/sale/pda/delete/materialDetails")
    ResponseData pdaDeleteMaterialDetails(@RequestBody List<Integer> materialDetailsId);



    /**
     * 单据新增物料 物料明细接口
     *
     * @param entity
     * @return
     */
    @RequestMapping("/v1/open/stock/sale/pda/add/materialDetails")
    ResponseData pdaAddMaterialDetails(@RequestBody StockSaleCreateReq entity);

}

