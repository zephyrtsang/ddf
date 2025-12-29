package com.yelink.dfs.inner;

import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderMaterialListInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseReceiptInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseRequestInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfscommon.api.dfs.OpenApiInterface;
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
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

/**
 * 如果需要调用第三方服务，不建议调用此接口，建议自己写套逻辑，使用aksk调用其他服务，此接口仅为临时处理方案
 * todo 目前方案 ：wms --> dfs --> ams ，建议外包自己写套逻辑，达到效果 wms --> ams
 * todo 目前方案 ：wms --> dfs --> ams ，建议外包自己写套逻辑，达到效果 wms --> ams
 * todo 目前方案 ：wms --> dfs --> ams ，建议外包自己写套逻辑，达到效果 wms --> ams
 * @author zhuangwq
 *
 * @Date 2023/3/8 12:14
 */
@AllArgsConstructor
@RestController
public class InnerOpenApiController implements OpenApiInterface {

    private ExtSaleOrderInterface extSaleOrderInterface;
    private ExtProductOrderInterface extProductOrderInterface;
//    private ExtSupplierBomInterface extSupplierBomInterface;
    private ExtProductOrderMaterialListInterface extProductOrderMaterialListInterface;
    private ExtPurchaseInterface extPurchaseInterface;
    private ExtPurchaseRequestInterface extPurchaseRequestInterface;
    private ExtPurchaseReceiptInterface extPurchaseReceiptInterface;
//    private ExtPurchaseReturnInterface extPurchaseReturnInterface;

    @Override
    public ResponseData getSaleOrderDetailBySaleOrderByNumber(SaleOrderDetailDTO dto) {
        return ResponseData.success(extSaleOrderInterface.selectSaleOrderByNumber(dto));
    }

    @Override
    public ResponseData getSaleOrderPage(SaleOrderSelectOpenDTO saleOrderSelectDTO) {
        return ResponseData.success(extSaleOrderInterface.getPage(saleOrderSelectDTO));
    }

    @Override
    public ResponseData getProductOrderDetailByProductOrderByNumber(ProductOrderDetailDTO dto) {
        return ResponseData.success(extProductOrderInterface.selectProductOrderByNumber(dto));
    }

    @Override
    public ResponseData getProductOrderPage(ProductOrderSelectOpenDTO productOrderSelectDTO) {
        return ResponseData.success(extProductOrderInterface.getPage(productOrderSelectDTO));
    }

    @Override
    public ResponseData getProductOrderMaterialListPage(ProductOrderMaterialListSelectOpenDTO materialListSelectDTO) {
        return ResponseData.success(extProductOrderMaterialListInterface.getProductOrderMaterialListList(materialListSelectDTO));
    }

    @Override
    public ResponseData getProductOrderMaterialListDetailByCode(MaterialListCodeDetailDTO param) {
        return ResponseData.success(extProductOrderMaterialListInterface.getProductOrderMaterialListDetailByCode(param));
    }

    @Override
    public ResponseData getPurchaseRequestPage(PurchaseRequestOpenSelectDTO selectDTO) {
        return ResponseData.success(extPurchaseRequestInterface.getPage(selectDTO));
    }

    @Override
    public ResponseData getPurchaseRequestDetailById(Integer id) {
        return ResponseData.success(extPurchaseRequestInterface.detailById(id));
    }

    @Override
    public ResponseData getPurchaseRequestDetailByCode(PurchaseRequestDetailDTO dto) {
        return ResponseData.success(extPurchaseRequestInterface.detailByCode(dto));
    }

    @Override
    public ResponseData getPurchaseByCode(PurchaseDetailDTO dto) {
        return ResponseData.success(extPurchaseInterface.getPurchaseByCode(dto));
    }

    @Override
    public ResponseData getPurchasePage(PurchaseOpenSelectDTO purchaseOpenSelectDTO) {
        return ResponseData.success(extPurchaseInterface.getPage(purchaseOpenSelectDTO));
    }

    @Override
    public ResponseData getPurchaseReceiptPage(PurchaseReceiptSelectDTO dto) {
        return ResponseData.success(extPurchaseReceiptInterface.getPage(dto));
    }

    @Override
    public ResponseData getPurchaseReceiptDetailByCode(PurchaseReceiptDetailDTO dto) {
        return ResponseData.success(extPurchaseReceiptInterface.getDetailByCode(dto));
    }

    @Override
    public ResponseData getPurchaseReceiptMaterialStackAmount(PurchaseReceiptStackAmountDTO dto) {
        return ResponseData.success(extPurchaseReceiptInterface.getPurchaseReceiptMaterialStackAmount(dto));
    }
}
