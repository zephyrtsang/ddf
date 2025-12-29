package com.yelink.dfs.service.barcode;

import com.yelink.dfscommon.dto.dfs.CodeInfoSelectDTO;
import com.yelink.dfscommon.dto.dfs.PrintInfoDTO;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
public interface LabelPrintService {


    String getWorkOrderNumber(CodeInfoSelectDTO selectDTO);

    String getProductOrderNumber(CodeInfoSelectDTO selectDTO);

    String getPurchaseCode(CodeInfoSelectDTO selectDTO);

    String getPurchaseSingleProductCode(CodeInfoSelectDTO selectDTO);

    String getProductBatch(CodeInfoSelectDTO selectDTO);

    String getPurchaseBatch(CodeInfoSelectDTO selectDTO);

    String getFinishedProductCode(CodeInfoSelectDTO selectDTO);

    String getOrderProductCode(CodeInfoSelectDTO selectDTO);

    String getMaterialCode(CodeInfoSelectDTO selectDTO);

    String getMaterialName(CodeInfoSelectDTO selectDTO);

    String getSupplier(CodeInfoSelectDTO selectDTO);

    String getSupplierName(CodeInfoSelectDTO selectDTO);

    String getSupplierMaterialCode(CodeInfoSelectDTO selectDTO);

    String getSupplierContactWay(CodeInfoSelectDTO selectDTO);

    String getProducer(CodeInfoSelectDTO selectDTO);

    String getBarCodeCount(CodeInfoSelectDTO selectDTO);

    String getBatchRemark(CodeInfoSelectDTO selectDTO);

    String getLineModelCode(CodeInfoSelectDTO selectDTO);

    String getLineCode(CodeInfoSelectDTO selectDTO);

    String getProductFlowCode(CodeInfoSelectDTO selectDTO);

    String getWorkOrderActualFinishDate(CodeInfoSelectDTO selectDTO);

    String getAreaName(CodeInfoSelectDTO selectDTO);

    String getCustomerName(CodeInfoSelectDTO selectDTO);

    String getMaterialStandard(CodeInfoSelectDTO selectDTO);

    String getCurrentDate(CodeInfoSelectDTO selectDTO);

    String getReceiptDate(CodeInfoSelectDTO selectDTO);

    String getWorkOrderName(CodeInfoSelectDTO selectDTO);

    String getWorkCenterName(CodeInfoSelectDTO selectDTO);

    String getProcedureName(CodeInfoSelectDTO selectDTO);

    String getProductionBasicUnitName(CodeInfoSelectDTO selectDTO);

    String getWorkOrderPlanQuantity(CodeInfoSelectDTO selectDTO);

    String getWorkOrderStartDate(CodeInfoSelectDTO selectDTO);

    String getWorkOrderEndDate(CodeInfoSelectDTO selectDTO);

    String getMaterialRemark(CodeInfoSelectDTO selectDTO);

    String getDrawingNumber(CodeInfoSelectDTO selectDTO);

    String getMaterialPrice(CodeInfoSelectDTO selectDTO);

    String getLoseRate(CodeInfoSelectDTO selectDTO);

    String getRawMaterial(CodeInfoSelectDTO selectDTO);

    String getNameEnglish(CodeInfoSelectDTO selectDTO);

    String getMinimumProductionLot(CodeInfoSelectDTO selectDTO);

    String getFactoryModel(CodeInfoSelectDTO selectDTO);

    String getCustomFieldOne(CodeInfoSelectDTO selectDTO);

    String getCustomFieldTwo(CodeInfoSelectDTO selectDTO);

    String getCustomFieldThree(CodeInfoSelectDTO selectDTO);

    String getCustomFieldFour(CodeInfoSelectDTO selectDTO);

    String getCustomFieldFive(CodeInfoSelectDTO selectDTO);

    String getCustomFieldSix(CodeInfoSelectDTO selectDTO);

    String getCustomFieldSeven(CodeInfoSelectDTO selectDTO);

    String getCustomFieldEight(CodeInfoSelectDTO selectDTO);

    String getCustomFieldNine(CodeInfoSelectDTO selectDTO);

    String getCustomFieldTen(CodeInfoSelectDTO selectDTO);

    String getCustomFieldEleven(CodeInfoSelectDTO selectDTO);

    String getUserId(CodeInfoSelectDTO selectDTO);

    String getUsername(CodeInfoSelectDTO selectDTO);

    String getUserNickName(CodeInfoSelectDTO selectDTO);

    String getUserSex(CodeInfoSelectDTO selectDTO);

    String getUserRoleName(CodeInfoSelectDTO selectDTO);

    String getUserMobile(CodeInfoSelectDTO selectDTO);

    String getUserJobNumber(CodeInfoSelectDTO selectDTO);

    String getUserDepartmentName(CodeInfoSelectDTO selectDTO);

    String getUserWeChat(CodeInfoSelectDTO selectDTO);

    String getUserPost(CodeInfoSelectDTO selectDTO);

    String getUserEntryDate(CodeInfoSelectDTO selectDTO);

    String getUserEmail(CodeInfoSelectDTO selectDTO);

    String getDeviceCode(CodeInfoSelectDTO selectDTO);

    String getDeviceName(CodeInfoSelectDTO selectDTO);

    String getDeviceTypeName(CodeInfoSelectDTO selectDTO);

    String getDeviceBrandModel(CodeInfoSelectDTO selectDTO);

    String getDeviceRemark(CodeInfoSelectDTO selectDTO);

    String getDevicePurchaseDate(CodeInfoSelectDTO selectDTO);

    String getDeviceMagName(CodeInfoSelectDTO selectDTO);

    String getDeviceMaintainer(CodeInfoSelectDTO selectDTO);

    String getDevicePlace(CodeInfoSelectDTO selectDTO);

    String getBomCode(CodeInfoSelectDTO selectDTO);

    String getBatchFinishCount(CodeInfoSelectDTO selectDTO);

    String getLineReportFinishCount(CodeInfoSelectDTO selectDTO);

    String getLineReportUnqualifiedCount(CodeInfoSelectDTO selectDTO);

    String getLineReportTime(CodeInfoSelectDTO selectDTO);

    String getLineOperator(CodeInfoSelectDTO selectDTO);

    String getWorkOrderRemark(CodeInfoSelectDTO selectDTO);

    String getMaterialScaleFactor(CodeInfoSelectDTO selectDTO);

    String getWorkOrderCustomerMaterialCode(CodeInfoSelectDTO selectDTO);

    String getWorkOrderCustomerMaterialName(CodeInfoSelectDTO selectDTO);

    String getWorkOrderCustomerSpecification(CodeInfoSelectDTO selectDTO);

    String getProductOrderCustomerMaterialCode(CodeInfoSelectDTO selectDTO);

    String getProductOrderCustomerMaterialName(CodeInfoSelectDTO selectDTO);

    String getProductOrderCustomerSpecification(CodeInfoSelectDTO selectDTO);

    /**
     * 获取客户编码
     * @param selectDTO
     * @return
     */
    String getCustomerCode(CodeInfoSelectDTO selectDTO);

    /**
     * 获取客户物料编码
     * @param selectDTO
     * @return
     */
    String getCustomerMaterialName(CodeInfoSelectDTO selectDTO);
    /**
     * 获取客户物料规格
     * @param selectDTO
     * @return
     */
    String getCustomerMaterialStandard(CodeInfoSelectDTO selectDTO);
    /**
     * 获取客户物料编码
     * @param selectDTO
     * @return
     */
    String getCustomerMaterialCode(CodeInfoSelectDTO selectDTO);

    String getCustomerNames(CodeInfoSelectDTO selectDTO);

    String getWorkOrderRelateProductOrderNumber(CodeInfoSelectDTO selectDTO);

    String getWorkOrderCustomerCode(CodeInfoSelectDTO selectDTO);

    /**
     * 采购收料单
     * 获取批次号关联的检验单号
     * @param selectDTO
     * @return
     */
    String getRelateInspectOrder(CodeInfoSelectDTO selectDTO);

    /**
     * 查询标签单据打印信息
     * @param relateType
     * @param relateNumbers
     * @return
     */
    Map<String, PrintInfoDTO> getPrintInfoMap(String relateType, List<String> relateNumbers);

    /**
     * 根据关联类型获取打印时占位符的值
     * @param selectDTO
     * @return
     */
    String getPlaceholderValue(CodeInfoSelectDTO selectDTO);
}
