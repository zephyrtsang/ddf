package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ams.open.order.MaterialListCodeDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListSelectOpenDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptDetailDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptStackAmountDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseRequestDetailDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseOpenSelectDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseReceiptSelectDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseRequestOpenSelectDTO;
import com.yelink.dfscommon.entity.ams.dto.PurchaseDetailDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 如果需要调用第三方服务，不建议调用此接口，建议自己写套逻辑，使用aksk调用其他服务，此接口仅为临时处理方案
 *
 * @author zhuangwq
 * @Date 2023/3/8 12:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface OpenApiInterface {

    // ----------------------------销售订单---------------------------------

    /**
     * 通过单号查询销售订单信息
     */
    @PostMapping("/inner/get/sale_order/detail")
    ResponseData getSaleOrderDetailBySaleOrderByNumber(@RequestBody SaleOrderDetailDTO dto);

    /**
     * 查询销售订单列表
     *
     * @param saleOrderSelectDTO
     * @return page
     */
    @PostMapping("/inner/get/sale_order/page")
    ResponseData getSaleOrderPage(@RequestBody SaleOrderSelectOpenDTO saleOrderSelectDTO);


    // ----------------------------生产订单---------------------------------

    /**
     * 通过单号查询生产订单信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/get/product_order/detail")
    ResponseData getProductOrderDetailByProductOrderByNumber(@RequestBody ProductOrderDetailDTO dto);

    /**
     * 通过查询条件查询生产订单列表
     *
     * @param productOrderSelectDTO
     * @return page
     */
    @PostMapping("/inner/get/product_order/page")
    ResponseData getProductOrderPage(@RequestBody ProductOrderSelectOpenDTO productOrderSelectDTO);


    // ----------------------------生产订单用料清单---------------------------------

    /**
     * 查询生产订单用料清单列表（可分页查询）
     *
     * @param materialListSelectDTO
     * @return page
     */
    @PostMapping("/inner/get/product_order/material_list/page")
    ResponseData getProductOrderMaterialListPage(@RequestBody ProductOrderMaterialListSelectOpenDTO materialListSelectDTO);

    /**
     * 通过编号查询生产订单用料清单详情
     *
     * @param param
     * @return
     */
    @PostMapping("/inner/get/product_order/material_list/detail")
    ResponseData getProductOrderMaterialListDetailByCode(@RequestBody MaterialListCodeDetailDTO param);


    // ----------------------------采购需求单---------------------------------
    /**
     * 查询采购需求单列表
     *
     * @param selectDTO
     * @return
     */
    @PostMapping("/inner/get/purchase_request/page")
    ResponseData getPurchaseRequestPage(@RequestBody PurchaseRequestOpenSelectDTO selectDTO);

    /**
     * 通过id查询采购需求详细信息
     *
     * @param id 采购需求ID
     * @return
     */
    @GetMapping("/inner/get/purchase_request/by/id")
    ResponseData getPurchaseRequestDetailById(@RequestParam(value = "id") Integer id);

    /**
     * 通过采购需求单号查询采购需求详细信息
     *
     * @param dto 采购需求单号
     * @return
     */
    @PostMapping("/inner/get/purchase_request/by/code")
    ResponseData getPurchaseRequestDetailByCode(@RequestBody PurchaseRequestDetailDTO dto);


    // ----------------------------采购订单---------------------------------

    /**
     * 根据采购单号查询详细信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/get/purchase/by/code")
    ResponseData getPurchaseByCode(@RequestBody PurchaseDetailDTO dto);

    /**
     * 查询采购订单列表（采购订单物料维度）
     *
     * @param purchaseOpenSelectDTO 查询条件
     * @return page
     */
    @PostMapping("/inner/get/purchase/page")
    ResponseData getPurchasePage(@RequestBody PurchaseOpenSelectDTO purchaseOpenSelectDTO);

    // ----------------------------采购收货单---------------------------------

    /**
     * 分页查询采购收货列表
     *
     * @param dto 查询条件
     * @return page
     */
    @PostMapping("/inner/get/purchase_receipt/page")
    ResponseData getPurchaseReceiptPage(@RequestBody PurchaseReceiptSelectDTO dto);

    /**
     * 根据采购收货单号查询详情
     *
     * @param dto 采购收货单
     * @return
     */
    @PostMapping("/inner/get/purchase_receipt/by/code")
    ResponseData getPurchaseReceiptDetailByCode(@RequestBody PurchaseReceiptDetailDTO dto);

    /**
     * 获取采购收货单物料堆放数量 （状态为A（正常），时间在当月之内的数据）
     *
     * @param dto 物料编码
     * @return
     */
    @PostMapping("/inner/get/purchase_receipt/stack/amount")
    ResponseData getPurchaseReceiptMaterialStackAmount(@RequestBody PurchaseReceiptStackAmountDTO dto);

    // ----------------------------采购退料单---------------------------------

    // ----------------------------来料检验单---------------------------------


}
