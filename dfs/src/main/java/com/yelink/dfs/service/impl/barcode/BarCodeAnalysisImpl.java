package com.yelink.dfs.service.impl.barcode;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseReceiptInterface;
import com.yelink.dfs.service.barcode.BarCodeAnalysisService;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.barcode.LabelInfoConfigService;
import com.yelink.dfs.service.barcode.LabelPrintService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ams.ReceiptStateEnum;
import com.yelink.dfscommon.constant.dfs.barcode.LabelInfoEnum;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.qmsProductInspection.DocumentTypeEnum;
import com.yelink.dfscommon.constant.qmsProductInspection.InspectStateEnum;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptDetailDTO;
import com.yelink.dfscommon.dto.dfs.CodeInfoSelectDTO;
import com.yelink.dfscommon.dto.dfs.InspectPrintDTO;
import com.yelink.dfscommon.dto.dfs.PrintInfoDTO;
import com.yelink.dfscommon.dto.qmsProductInspection.InspectSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptEntity;
import com.yelink.dfscommon.entity.ams.dto.PurchaseDetailDTO;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.entity.qmsProductInspection.InspectEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author yejiarun
 * @Date 2021-08-05 15:34
 */
@Slf4j
@Service
@AllArgsConstructor
public class BarCodeAnalysisImpl implements BarCodeAnalysisService {

    private SysUserService userService;
    private BarCodeService barCodeService;
    private WorkOrderService workOrderService;
    private ExtPurchaseInterface extPurchaseInterface;
    private ExtPurchaseReceiptInterface extPurchaseReceiptInterface;
    private LabelPrintService labelPrintService;
    //    private InspectInterface inspectInterface;
    private LabelInfoConfigService labelInfoConfigService;
    private RestTemplate restTemplate;
    private WorkPropertise workProperties;

    /**
     * 打印时需要替换的占位符 ${ }
     */
    private static final Pattern PATTERN = Pattern.compile("\\$\\{(.*?)\\}");
    /**
     * 函数式接口
     */
    private Map<String, Function<CodeInfoSelectDTO, String>> printMap;

    @PostConstruct
    public void printMap() {
        printMap.put(LabelInfoEnum.WORK_ORDER_NUMBER.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderNumber(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCT_ORDER_NUMBER.getPlaceholder(), (selectDTO) -> labelPrintService.getProductOrderNumber(selectDTO));
        printMap.put(LabelInfoEnum.PURCHASE_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getPurchaseCode(selectDTO));
        printMap.put(LabelInfoEnum.PURCHASE_SINGLE_PRODUCT_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getPurchaseSingleProductCode(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCT_BATCH.getPlaceholder(), (selectDTO) -> labelPrintService.getProductBatch(selectDTO));
        printMap.put(LabelInfoEnum.PURCHASE_BATCH.getPlaceholder(), (selectDTO) -> labelPrintService.getPurchaseBatch(selectDTO));
        printMap.put(LabelInfoEnum.FINISHED_PRODUCT_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getFinishedProductCode(selectDTO));
        printMap.put(LabelInfoEnum.ORDER_PRODUCT_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getOrderProductCode(selectDTO));
        // 供应商相关字段
        printMap.put(LabelInfoEnum.SUPPLIER.getPlaceholder(), (selectDTO) -> labelPrintService.getSupplier(selectDTO));
        printMap.put(LabelInfoEnum.SUPPLIER_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getSupplierName(selectDTO));
        printMap.put(LabelInfoEnum.SUPPLIER_MATERIAL_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getSupplierMaterialCode(selectDTO));
        printMap.put(LabelInfoEnum.SUPPLIER_CONTACT_WAY.getPlaceholder(), (selectDTO) -> labelPrintService.getSupplierContactWay(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCER.getPlaceholder(), (selectDTO) -> labelPrintService.getProducer(selectDTO));
        // 批次相关字段
        printMap.put(LabelInfoEnum.COUNT.getPlaceholder(), (selectDTO) -> labelPrintService.getBarCodeCount(selectDTO));
        printMap.put(LabelInfoEnum.BATCH_REMARK.getPlaceholder(), (selectDTO) -> labelPrintService.getBatchRemark(selectDTO));
        printMap.put(LabelInfoEnum.BATCH_FINISH_COUNT.getPlaceholder(), (selectDTO) -> labelPrintService.getBatchFinishCount(selectDTO));
        //
        printMap.put(LabelInfoEnum.LINE_MODEL_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getLineModelCode(selectDTO));
        printMap.put(LabelInfoEnum.LINE_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getLineCode(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCT_FLOW_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getProductFlowCode(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_ACTUAL_FINISH_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderActualFinishDate(selectDTO));
        printMap.put(LabelInfoEnum.AREA_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getAreaName(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOMER_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomerName(selectDTO));
        printMap.put(LabelInfoEnum.CURRENT_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getCurrentDate(selectDTO));
        printMap.put(LabelInfoEnum.RECEIPT_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getReceiptDate(selectDTO));
        // 生产工单相关字段
        printMap.put(LabelInfoEnum.WORK_ORDER_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderName(selectDTO));
        printMap.put(LabelInfoEnum.WORK_CENTER_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkCenterName(selectDTO));
        printMap.put(LabelInfoEnum.PROCEDURE_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getProcedureName(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCTION_BASIC_UNIT_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getProductionBasicUnitName(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_PLAN_QUANTITY.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderPlanQuantity(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_START_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderStartDate(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_END_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderEndDate(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_REMARK.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderRemark(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_CUSTOMER_MATERIAL_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderCustomerMaterialCode(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_CUSTOMER_MATERIAL_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderCustomerMaterialName(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_CUSTOMER_SPECIFICATION.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderCustomerSpecification(selectDTO));
        printMap.put(LabelInfoEnum.RELATE_PRODUCT_ORDER_NUMBER.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderRelateProductOrderNumber(selectDTO));
        printMap.put(LabelInfoEnum.WORK_ORDER_CUSTOMER_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getWorkOrderCustomerCode(selectDTO));
        // 物料相关字段
        printMap.put(LabelInfoEnum.MATERIAL_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialCode(selectDTO));
        printMap.put(LabelInfoEnum.MATERIAL_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialName(selectDTO));
        printMap.put(LabelInfoEnum.MATERIAL_STANDARD.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialStandard(selectDTO));
        printMap.put(LabelInfoEnum.SCALE_FACTOR.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialScaleFactor(selectDTO));
        printMap.put(LabelInfoEnum.MATERIAL_STANDARD.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialStandard(selectDTO));
        printMap.put(LabelInfoEnum.MATERIAL_REMARK.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialRemark(selectDTO));
        printMap.put(LabelInfoEnum.DRAWING_NUMBER.getPlaceholder(), (selectDTO) -> labelPrintService.getDrawingNumber(selectDTO));
        printMap.put(LabelInfoEnum.MATERIAL_PRICE.getPlaceholder(), (selectDTO) -> labelPrintService.getMaterialPrice(selectDTO));
        printMap.put(LabelInfoEnum.LOSE_RATE.getPlaceholder(), (selectDTO) -> labelPrintService.getLoseRate(selectDTO));
        printMap.put(LabelInfoEnum.RAW_MATERIAL.getPlaceholder(), (selectDTO) -> labelPrintService.getRawMaterial(selectDTO));
        printMap.put(LabelInfoEnum.NAME_ENGLISH.getPlaceholder(), (selectDTO) -> labelPrintService.getNameEnglish(selectDTO));
        printMap.put(LabelInfoEnum.MINIMUM_PRODUCTION_LOT.getPlaceholder(), (selectDTO) -> labelPrintService.getMinimumProductionLot(selectDTO));
        printMap.put(LabelInfoEnum.FACTORY_MODEL.getPlaceholder(), (selectDTO) -> labelPrintService.getFactoryModel(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_ONE.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldOne(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_TWO.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldTwo(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_THREE.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldThree(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_FOUR.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldFour(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_FIVE.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldFive(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_SIX.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldSix(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_SEVEN.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldSeven(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_EIGHT.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldEight(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_NINE.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldNine(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_TEN.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldTen(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOM_FIELD_ELEVEN.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomFieldEleven(selectDTO));
        // 用户相关字段
        printMap.put(LabelInfoEnum.USER_ID.getPlaceholder(), (selectDTO) -> labelPrintService.getUserId(selectDTO));
        printMap.put(LabelInfoEnum.USERNAME.getPlaceholder(), (selectDTO) -> labelPrintService.getUsername(selectDTO));
        printMap.put(LabelInfoEnum.USER_NICK_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getUserNickName(selectDTO));
        printMap.put(LabelInfoEnum.USER_SEX.getPlaceholder(), (selectDTO) -> labelPrintService.getUserSex(selectDTO));
        printMap.put(LabelInfoEnum.USER_ROLE_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getUserRoleName(selectDTO));
        printMap.put(LabelInfoEnum.USER_MOBILE.getPlaceholder(), (selectDTO) -> labelPrintService.getUserMobile(selectDTO));
        printMap.put(LabelInfoEnum.USER_JOB_NUMBER.getPlaceholder(), (selectDTO) -> labelPrintService.getUserJobNumber(selectDTO));
        printMap.put(LabelInfoEnum.USER_DEPARTMENT_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getUserDepartmentName(selectDTO));
        printMap.put(LabelInfoEnum.USER_WE_CHAT.getPlaceholder(), (selectDTO) -> labelPrintService.getUserWeChat(selectDTO));
        printMap.put(LabelInfoEnum.USER_POST.getPlaceholder(), (selectDTO) -> labelPrintService.getUserPost(selectDTO));
        printMap.put(LabelInfoEnum.USER_ENTRY_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getUserEntryDate(selectDTO));
        printMap.put(LabelInfoEnum.USER_EMAIL.getPlaceholder(), (selectDTO) -> labelPrintService.getUserEmail(selectDTO));
        // 设备相关字段
        printMap.put(LabelInfoEnum.DEVICE_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceCode(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceName(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_TYPE_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceTypeName(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_BRAND_MODEL.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceBrandModel(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_REMARK.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceRemark(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_PURCHASE_DATE.getPlaceholder(), (selectDTO) -> labelPrintService.getDevicePurchaseDate(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_MAG_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceMagName(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_MAINTAINER.getPlaceholder(), (selectDTO) -> labelPrintService.getDeviceMaintainer(selectDTO));
        printMap.put(LabelInfoEnum.DEVICE_PLACE.getPlaceholder(), (selectDTO) -> labelPrintService.getDevicePlace(selectDTO));
        // bom相关字段
        printMap.put(LabelInfoEnum.DEVICE_PLACE.getPlaceholder(), (selectDTO) -> labelPrintService.getBomCode(selectDTO));
        // 生产报工相关字段
        printMap.put(LabelInfoEnum.LINE_REPORT_FINISH_COUNT.getPlaceholder(), (selectDTO) -> labelPrintService.getLineReportFinishCount(selectDTO));
        printMap.put(LabelInfoEnum.LINE_REPORT_UNQUALIFIED_COUNT.getPlaceholder(), (selectDTO) -> labelPrintService.getLineReportUnqualifiedCount(selectDTO));
        printMap.put(LabelInfoEnum.LINE_REPORT_TIME.getPlaceholder(), (selectDTO) -> labelPrintService.getLineReportTime(selectDTO));
        printMap.put(LabelInfoEnum.LINE_REPORTER.getPlaceholder(), (selectDTO) -> labelPrintService.getLineOperator(selectDTO));
        // 生产订单相关字段
        printMap.put(LabelInfoEnum.PRODUCT_ORDER_CUSTOMER_MATERIAL_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getProductOrderCustomerMaterialCode(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCT_ORDER_CUSTOMER_MATERIAL_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getProductOrderCustomerMaterialName(selectDTO));
        printMap.put(LabelInfoEnum.PRODUCT_ORDER_CUSTOMER_SPECIFICATION.getPlaceholder(), (selectDTO) -> labelPrintService.getProductOrderCustomerSpecification(selectDTO));


        printMap.put(LabelInfoEnum.CUSTOMER_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomerCode(selectDTO));
        printMap.put(LabelInfoEnum.RELATE_INSPECT_ORDER.getPlaceholder(), (selectDTO) -> labelPrintService.getRelateInspectOrder(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOMER_NAMES.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomerNames(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOMER_MATERIAL_NAME.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomerMaterialName(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOMER_MATERIAL_STANDARD.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomerMaterialStandard(selectDTO));
        printMap.put(LabelInfoEnum.CUSTOMER_MATERIAL_CODE.getPlaceholder(), (selectDTO) -> labelPrintService.getCustomerMaterialCode(selectDTO));


    }

    /**
     * 条码追溯采购单
     *
     * @param barCode
     * @return
     */
    @Override
    public JSONObject getPurchaseInfo(String barCode) {
        JSONObject jsonObject = new JSONObject();
        BarCodeEntity barCodeEntity = barCodeService.lambdaQuery().eq(BarCodeEntity::getBarCode, barCode).one();
        String relateNumber = barCodeEntity.getRelateNumber();
        PurchaseReceiptEntity receiptEntity = extPurchaseReceiptInterface.getDetailByCode(PurchaseReceiptDetailDTO.builder().receiptCode(relateNumber).build());

        if (receiptEntity == null) {
            return jsonObject;
        }
        receiptEntity.setStateName(ReceiptStateEnum.getNameByCode(receiptEntity.getState()));
        PurchaseEntity purchaseEntity = extPurchaseInterface.getPurchaseByCode(PurchaseDetailDTO.builder().purchaseCode(receiptEntity.getPurchaseCode()).build());

        jsonObject.put("receipt", receiptEntity);
        jsonObject.put("purchase", purchaseEntity);
        return jsonObject;
    }

    @Override
    public WorkOrderEntity getWorkOrderInfo(String barCode) {
        BarCodeEntity barCodeEntity = barCodeService.lambdaQuery().eq(BarCodeEntity::getBarCode, barCode).one();
        String relateNumber = barCodeEntity.getRelateNumber();
        WorkOrderEntity workOrderEntity = workOrderService.getWorkOrderByNumber(relateNumber);
        if (workOrderEntity != null) {
            workOrderEntity.setStateName(WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()));
            String actualApprover = workOrderEntity.getActualApprover();
            String approver = workOrderEntity.getApprover();
            if (StringUtils.isNotBlank(actualApprover)) {
                String reviewerNickname = userService.getNicknameByUsername(actualApprover);
                workOrderEntity.setActualApproverName(reviewerNickname);
                workOrderEntity.setActualApproverSignatureUrl(userService.getSignatureUrlByUsername(actualApprover));
            }
            if (StringUtils.isNotBlank(approver)) {
                String approverNickname = userService.getNicknameByUsername(approver);
                workOrderEntity.setApproverName(approverNickname);
            }
        }
        return workOrderEntity;
    }


    /**
     * 获取打印时占位符的值
     *
     * @return
     */
    @Override
    public String getPlaceholderValue(CodeInfoSelectDTO selectDTO) {
        // 1、基础字段
        Function<CodeInfoSelectDTO, String> function = printMap.get(selectDTO.getPlaceholder());
        if (function != null) {
            return function.apply(selectDTO);
        }
        // 2、其他类型字段，根据关联类型获取打印时占位符的值
        return labelPrintService.getPlaceholderValue(selectDTO);
    }

    /**
     * 如果存在取值公式，则先进行四则运算，把运算后的值赋值替换到目标标签那
     * 例如字段名为： 总重:${test)，取值公式为${test) = $(planQuantity)+${number)，计算后${test) = 20，赋值给字段为 总重:20
     * 如果公式为空，则直接替换占位符的数值
     */
    @Override
    public String replacePlaceholder(PrintDTO.ParamDto.Content content, CodeInfoSelectDTO selectDTO) {
        // 设置字段的标签信息
        setLabelInfoConfig(content, selectDTO);
        String valueFormula = content.getOptions().getValueFormula();
        // 1、如果公式为空，则直接替换占位符的数值
        if (StringUtils.isBlank(valueFormula)) {
            return getPlaceholderValue(selectDTO);
        }
        // 2、公式不为空，获取等号右边的公式
        int index = valueFormula.indexOf(Constant.EQUAL);
        if (index == -1) {
            return null;
        }
        // 识别替换符并进行数值替换
        String rightSide = valueFormula.substring(index + 1);
        Matcher matcher = PATTERN.matcher(rightSide);
        while (matcher.find()) {
            String placeholder = matcher.group();
            // 将数据赋值到PrintValueDTO对象中，生成打印对象时进行值映射
            String placeholderValue = getPlaceholderValue(selectDTO);
            rightSide = rightSide.replace(placeholder, placeholderValue);
        }
        // 四则运算
        String result = MathUtil.mathAlgorithm(rightSide);
        if (StringUtils.isBlank(result)) {
            return "公式运算异常";
        }
        return result;
    }

    /**
     * 设置字段的标签信息
     *
     * @param content
     * @param selectDTO
     */
    private void setLabelInfoConfig(PrintDTO.ParamDto.Content content, CodeInfoSelectDTO selectDTO) {
        LabelInfoConfigEntity labelInfoConfigEntity = content.getLabelInfoConfigEntity();
        if (labelInfoConfigEntity == null) {
            // 查询标签组成信息
            labelInfoConfigEntity = labelInfoConfigService.lambdaQuery()
                    .eq(LabelInfoConfigEntity::getPlaceholder, selectDTO.getPlaceholder())
                    .last("limit 1")
                    .one();
            if (labelInfoConfigEntity == null) {
                // 第三方自定义字段，构造默认对象，防止为null重复查数据库
                labelInfoConfigEntity = LabelInfoConfigEntity.builder().placeholder(selectDTO.getPlaceholder()).moduleCode("").isSysField(false).build();
            }
            content.setLabelInfoConfigEntity(labelInfoConfigEntity);
        }
        selectDTO.setLabelInfoConfigEntity(labelInfoConfigEntity);
    }

    @Override
    public Map<String, PrintInfoDTO> getPrintInfoMap(String relateType, List<String> relateNumbers) {
        return labelPrintService.getPrintInfoMap(relateType, relateNumbers);
    }

    @Override
    public Map<String, PrintInfoDTO> getPrintBarCodeInfoMap(String relateType, List<BarCodeEntity> barCodeList) {
        if (CollectionUtils.isEmpty(barCodeList)) {
            return new HashMap<>();
        }
        List<String> relateNumbers = barCodeList.stream().map(BarCodeEntity::getRelateNumber).distinct().collect(Collectors.toList());
        Map<String, PrintInfoDTO> printInfoMap = labelPrintService.getPrintInfoMap(relateType, relateNumbers);

        if (CodeRelationTypeEnum.PURCHASE_RECEIPT.getCodeStr().equals(relateType)) {
            // 采购收料单
            // 查询关联的检验单
            InspectSelectDTO selectBuild = InspectSelectDTO.builder()
                    .status(InspectStateEnum.FINISH.getCode())
                    .relateDocumentType(DocumentTypeEnum.PURCHASE_RECEIVE.getCode())
                    .relateDocumentCodes(relateNumbers)
                    .build();
            selectBuild.setCurrent(1);
            selectBuild.setSize(Integer.MAX_VALUE);

            String url = workProperties.getServiceUrl() + "/qms/product/v1/open/inspects/page/order/material";
            ResponseEntity<ResponseData> responseEntity = restTemplate.postForEntity(url, selectBuild, ResponseData.class);
            List<InspectEntity> inspects = JacksonUtil.getResponsePage(responseEntity.getBody(), InspectEntity.class).getRecords();
            if (!CollectionUtils.isEmpty(inspects)) {
                for (BarCodeEntity barCode : barCodeList) {
                    if (printInfoMap.get(barCode.getRelateNumber()) == null) {
                        continue;
                    }
                    // 查询批次对应检验开始时间、检验完成时间
                    List<InspectEntity> filterInspects = inspects.stream()
                            .filter(inspect -> Objects.nonNull(inspect.getMaterial()) && barCode.getRelateNumber().equals(inspect.getMaterial().getRelateDocumentCode())
                                    && barCode.getBarCode().equals(inspect.getMaterial().getRelateBarCode()))
                            .sorted((o1, o2) -> o2.getCreateTime().compareTo(o1.getCreateTime()))
                            .collect(Collectors.toList());
                    if (!CollectionUtils.isEmpty(filterInspects) && Objects.nonNull(filterInspects.get(0).getMaterial())) {
                        InspectPrintDTO inspectPrint = InspectPrintDTO.builder()
                                .inspectBeginTime(DateUtil.parseDate(filterInspects.get(0).getMaterial().getInspectBeginTime()))
                                .inspectEndTime(DateUtil.parseDate(filterInspects.get(0).getMaterial().getInspectEndTime()))
                                .build();
                        barCode.setInspectPrint(inspectPrint);
                    }
                }
            }
        }
        return printInfoMap;
    }

}
