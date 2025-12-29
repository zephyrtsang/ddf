package com.yelink.dfscommon.constant.dfs.barcode;


import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 标签规则的组成信息 枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum LabelInfoEnum {

    /**
     * 类型编码及描述
     */
    WORK_ORDER_NUMBER("workOrderNumber", "生产工单号", "${workOrderNumber}"),
    PRODUCT_ORDER_NUMBER("productOrderNumber", "生产订单号", "${productOrderNumber}"),
    PURCHASE_CODE("purchaseCode", "采购单号", "${purchaseCode}"),
    PURCHASE_SINGLE_PRODUCT_CODE("purchaseSingleProductCode", "采购单品码", "${purchaseSingleProductCode}"),
    PRODUCT_BATCH("productBatch", "生产批次号", "${productBatch}"),
    PURCHASE_BATCH("purchaseBatch", "采购批次", "${purchaseBatch}"),
    FINISHED_PRODUCT_CODE("finishedProductCode", "生产成品码", "${finishedProductCode}"),
    ORDER_PRODUCT_CODE("orderProductCode", "订单流水码", "${orderProductCode}"),
    PACKAGE_CODE("packageCode", "包装码", "${packageCode}"),

    // 物料相关字段
    MATERIAL_CODE("materialCode", "物料编码", "${materialCode}"),
    MATERIAL_NAME("materialName", "物料名称", "${materialName}"),

    SUPPLIER("supplier", "供应商编码", "${supplier}"),
    SUPPLIER_NAME("supplierName", "供应商名称", "${supplierName}"),
    SUPPLIER_MATERIAL_CODE("supplierMaterialCode", "供应商物料编码", "${supplierMaterialCode}"),
    SUPPLIER_CONTACT_WAY("supplierContactWay", "供应商联系方式", "${supplierContactWay}"),
    PRODUCER("producer", "生产商", "${producer}"),
    COUNT("count", "批次数量", "${count}"),
    BATCH_REMARK("batchRemark", "批次备注", "${batchRemark}"),
    BATCH_FINISH_COUNT("batchFinishCount", "批次完成数", "${batchFinishCount}"),

    LINE_MODEL_CODE("lineModelCode", "制造单元类型编号", "${lineModelCode}"),
    LINE_CODE("lineCode", "制造单元编号", "${lineCode}"),
    PRODUCT_FLOW_CODE("productFlowCode", "生产流水号", "${productFlowCode}"),
    AREA_NAME("areaName", "厂区名称", "${areaName}"),
    CUSTOMER_NAME("customerName", "客户名称", "${customerName}"),

    CURRENT_DATE("currentDate", "当前日期", "${currentDate}"),
    INPUT_TIME("inputTime", "入库时间", "${inputTime}"),
    RECEIPT_DATE("receiptDate", "收货日期", "${receiptDate}"),
    SERIAL_NO("serialNo", "序号", "${serialNo}"),

    // 生产工单字段
    WORK_ORDER_NAME("workOrderName", "生产工单名称", "${workOrderName}"),
    WORK_CENTER_NAME("workCenterName", "工作中心名称", "${workCenterName}"),
    PROCEDURE_NAME("procedureName", "工序名称", "${procedureName}"),
    PRODUCTION_BASIC_UNIT_NAME("productionBasicUnitName", "基本生产单元名称", "${productionBasicUnitName}"),
    WORK_ORDER_PLAN_QUANTITY("workOrderPlanQuantity", "工单计划数量", "${workOrderPlanQuantity}"),
    WORK_ORDER_START_DATE("workOrderStartDate", "工单计划生产开始时间", "${workOrderStartDate}"),
    WORK_ORDER_END_DATE("workOrderEndDate", "工单计划生产完成时间", "${workOrderEndDate}"),
    WORK_ORDER_ACTUAL_FINISH_DATE("workOrderActualFinishDate", "工单实际完成时间", "${workOrderActualFinishDate}"),
    WORK_ORDER_REMARK("workOrderRemark", "工单备注", "${workOrderRemark}"),
    WORK_ORDER_CUSTOMER_MATERIAL_CODE("workOrderCustomerMaterialCode", "生产工单客户物料编码", "${workOrderCustomerMaterialCode}"),
    WORK_ORDER_CUSTOMER_MATERIAL_NAME("workOrderCustomerMaterialName", "生产工单客户物料名称", "${workOrderCustomerMaterialName}"),
    WORK_ORDER_CUSTOMER_SPECIFICATION("workOrderCustomerSpecification", "生产工单客户物料规格", "${workOrderCustomerSpecification}"),
    RELATE_PRODUCT_ORDER_NUMBER("relateProductOrderNumber", "关联生产订单号", "${relateProductOrderNumber}"),
    WORK_ORDER_CUSTOMER_CODE("workOrderCustomerCode", "客户编码", "${workOrderCustomerCode}"),

    // 物料拓展字段
    SCALE_FACTOR("scaleFactor", "计量单位", "${scaleFactor}"),
    MATERIAL_STANDARD("standard", "物料规格", "${standard}"),
    MATERIAL_REMARK("remark", "物料备注", "${remark}"),
    DRAWING_NUMBER("drawingNumber", "图号", "${drawingNumber}"),
    MATERIAL_PRICE("materialPrice", "物料单价", "${materialPrice}"),
    LOSE_RATE("loseRate", "损耗率", "${loseRate}"),
    RAW_MATERIAL("rawMaterial", "材质", "${rawMaterial}"),
    NAME_ENGLISH("nameEnglish", "物料英文名称", "${nameEnglish}"),
    MINIMUM_PRODUCTION_LOT("minimumProductionLot", "最小生产批量", "${minimumProductionLot}"),
    FACTORY_MODEL("factoryModel", "工厂型号", "${factoryModel}"),
    CUSTOM_FIELD_ONE("customFieldOne", "扩展字段1", "${customFieldOne}"),
    CUSTOM_FIELD_TWO("customFieldTwo", "扩展字段2", "${customFieldTwo}"),
    CUSTOM_FIELD_THREE("customFieldThree", "扩展字段3", "${customFieldThree}"),
    CUSTOM_FIELD_FOUR("customFieldFour", "扩展字段4", "${customFieldFour}"),
    CUSTOM_FIELD_FIVE("customFieldFive", "扩展字段5", "${customFieldFive}"),
    CUSTOM_FIELD_SIX("customFieldSix", "扩展字段6", "${customFieldSix}"),
    CUSTOM_FIELD_SEVEN("customFieldSeven", "扩展字段7", "${customFieldSeven}"),
    CUSTOM_FIELD_EIGHT("customFieldEight", "扩展字段8", "${customFieldEight}"),
    CUSTOM_FIELD_NINE("customFieldNine", "扩展字段9", "${customFieldNine}"),
    CUSTOM_FIELD_TEN("customFieldTen", "扩展字段10", "${customFieldTen}"),
    CUSTOM_FIELD_ELEVEN("customFieldEleven", "扩展字段11", "${customFieldEleven}"),

    // 用户相关字段
    USER_ID("userId", "用户id", "${userId}"),
    USERNAME("username", "用户名", "${username}"),
    USER_NICK_NAME("userNickName", "用户姓名", "${userNickName}"),
    USER_SEX("userSex", "性别", "${userSex}"),
    USER_ROLE_NAME("userRoleName", "用户角色", "${userRoleName}"),
    USER_MOBILE("userMobile", "手机号", "${userMobile}"),
    USER_JOB_NUMBER("userJobNumber", "工号", "${userJobNumber}"),
    USER_DEPARTMENT_NAME("userDepartmentName", "部门名称", "${userDepartmentName}"),
    USER_WE_CHAT("userWeChat", "微信号", "${userWeChat}"),
    USER_POST("userPost", "职务", "${userPost}"),
    USER_ENTRY_DATE("userEntryDate", "入职日期", "${userEntryDate}"),
    USER_EMAIL("userEmail", "邮箱", "${userEmail}"),

    // 设备相关字段,
    DEVICE_CODE("deviceCode", "设备编码", "${deviceCode}"),
    DEVICE_NAME("deviceName", "设备名称", "${deviceName}"),
    DEVICE_TYPE_NAME("deviceTypeName", "设备类型名称", "${deviceTypeName}"),
    DEVICE_BRAND_MODEL("deviceBrandModel", "品牌型号", "${deviceBrandModel}"),
    DEVICE_REMARK("deviceRemark", "设备备注", "${deviceRemark}"),
    DEVICE_PURCHASE_DATE("devicePurchaseDate", "购置日期", "${devicePurchaseDate}"),
    DEVICE_MAG_NAME("deviceMagName", "设备负责人", "${deviceMagName}"),
    DEVICE_MAINTAINER("deviceMaintainer", "设备维护人", "${deviceMaintainer}"),
    DEVICE_PLACE("devicePlace", "区域位置", "${devicePlace}"),
    // bom相关字段
    BOM_CODE("bomCode", "bom编码", "${bomCode}"),
    // 生产报工相关字段
    LINE_REPORT_FINISH_COUNT("lineReportFinishCount", "报工完成数量", "${lineReportFinishCount}"),
    LINE_REPORT_UNQUALIFIED_COUNT("lineReportUnqualifiedCount", "报工不良数量", "${lineReportUnqualifiedCount}"),
    LINE_REPORT_TIME("lineReportTime", "报工时间", "${lineReportTime}"),
    LINE_REPORTER("lineReporter", "报工操作员", "${lineReporter}"),
    // 生产订单相关字段
    PRODUCT_ORDER_CUSTOMER_MATERIAL_CODE("productOrderCustomerMaterialCode", "生产订单客户物料编码", "${productOrderCustomerMaterialCode}"),
    PRODUCT_ORDER_CUSTOMER_MATERIAL_NAME("productOrderCustomerMaterialName", "生产订单客户物料名称", "${productOrderCustomerMaterialName}"),
    PRODUCT_ORDER_CUSTOMER_SPECIFICATION("productOrderCustomerSpecification", "生产订单客户物料规格", "${productOrderCustomerSpecification}"),



    THIS_LEVEL_OF_PACKAGE_PRODUCT_CODE("thisLevelOfPackageProductCode", "本级包装成品码", "${thisLevelOfPackageProductCode}"),
    THIS_LEVEL_OF_PACKAGE_PRODUCT_SN("thisLevelOfPackageProductSN", "本级包装产品SN", "${thisLevelOfPackageProductSN}"),
    THIS_LEVEL_PACKAGE_NUM("thisLevelPackageNum", "本层级实际包装产品数量", "${thisLevelPackageNum}"),
    PACKING_DATE("packingDate", "包装日期", "${packingDate}"),

    SN("sn","SN","${sn}"),
    CONDITION("condition","温度","${condition}"),
    ITH("ith","电流mA","${ith}"),
    SE("se","功率W/A","${se}"),
    PO("po","频率mW","${po}"),
    VF("vf","电容V","${vf}"),
    VBR("vbr","可变比特率V","${vbr}"),
    IMON("imon","高精度电流µA","${imon}"),
    SENSITIVITY("sensitivity","灵敏度dBm","${sensitivity}"),
    NAME_PLATE("nameplate","铭牌设备名称","${nameplate}"),
    COLOR_LABEL_DEVICE_NAME("colorLabelDeviceName","彩标设备名称","${colorLabelDeviceName}"),
    PRODUCT_NAME("productName","产品名称","${productName}"),
    POWER_STANDARD("powerStandard","电源规格","${powerStandard}"),
    PRE_SN("preSn","铭牌SN前缀","${preSn}"),
    NAMEPLATE_SN("nameplateSn","铭牌SN","${nameplateSn}"),
    GATEWAY_COLOR("gatewayColor","网关颜色","${gatewayColor}"),
    NETWORK_NUMBER("networkNumber","入网证号","${networkNumber}"),
    CODE("code","代码","${code}"),
    SOFT_VERSION("softVersion","软件版本号","${softVersion}"),
    HARDWARE_VERSION("hardwareVersion","硬件版本号","${hardwareVersion}"),
    NETWORK_STANDARD("networkStandard","网口规格","${networkStandard}"),
    DEVICE_TYPE("deviceType","产品型号","${deviceType}"),
    MAC_STAR("macStar","MAC","${macStar}"),
    PRODUCT_CODE("productCode","产品编号","${productCode}"),
    WIRELESS_NET_NAME("wirelessNetName","无线网络名称","${wirelessNetName}"),
    WLAN_PASS("wlanPass","无线网络密码","${wlanPass}"),
    LAN_IP("lanIp","默认终端配置地址","${lanIp}"),
    USER_NAME("userName","默认终端配置账号","${userName}"),
    USER_PASS("userPass","默认终端配置密码","${userPass}"),
    DEVICE_SERIAL_NUMBER_BOX("deviceSerialNumberBox","设备标识(外箱设备集合二维码)","${deviceSerialNumberBox}"),
    DEVICE_SERIAL_NUMBER("deviceSerialNumber","设备标识码","${deviceSerialNumber}"),
    OUI1("oui1","设备标识码第一部分","${oui1}"),
    OUI2("oui2","设备标识码第二部分","${oui2}"),
    DEVICE_SERIAL_NUMBER1("deviceSerialNumber1","设备标识文本","${deviceSerialNumber1}"),
    XPONS_SN("xponSn","XPON SN","${xponSn}"),
    KEY("key","关键字","${key}"),
    BOX_NUMBER("boxNumber","箱编号(XPON)","${boxNumber}"),
    NAMEPLATE_SN_BOX("boxNameplateSn","铭牌SN(外箱设备集合二维码)","${boxNameplateSn}"),
    PACKAGE_CONTAINER_NAME("packageContainerName","包装容器名称","${packageContainerName}"),
    PACKAGE_UNIT("packageUnit","包装单位","${packageUnit}"),
    PACKAGE_FACTOR("packageFactor","包装系数","${packageFactor}"),
    NUM("num", "数量", "${num}"),


    //包装小程序字段
    CUSTOMER_MATERIAL_CODE("customerMaterialCode", "客户物料编码", "${customerMaterialCode}"),
    NUMBER("number", "数量", "${number}"),
    WEIGHT("weight", "重量", "${weight}"),
    PRODUCT_BATCH_A("productBatchCode", "生产批号", "${productBatchCode}"),
    BAGGING_BATCH("baggingBatch", "装袋批次(二维码)", "${baggingBatch}"),
    PRODUCT_TIME("productTime", "生产日期", "${productTime}"),
    OPERATOR_NAME("operatorName", "操作员", "${operatorName}"),
    CHECK_NAME("checkName", "检查员", "${checkName}"),

    //包装工单字段
    PACKAGE_ORDER_NUMBER("packageOrderNumber","包装工单编号","${packageOrderNumber}"),
    PACKAGE_ORDER_NAME("packageOrderName","包装工单名称","${packageOrderName}"),
    PACKAGE_COUNT("packageCount","包装数量","${packageCount}"),
    PACKAGE_ORDER_EXTEND_FIELD_ONE("packageOrderExtendFieldOne","包装工单拓展字段1","${packageOrderExtendFieldOne}"),
    PACKAGE_ORDER_EXTEND_FIELD_TWO("packageOrderExtendFieldTwo","包装工单拓展字段2","${packageOrderExtendFieldTwo}"),
    PACKAGE_ORDER_EXTEND_FIELD_THREE("packageOrderExtendFieldThree","包装工单拓展字段3","${packageOrderExtendFieldThree}"),
    PACKAGE_ORDER_EXTEND_FIELD_FOUR("packageOrderExtendFieldFour","包装工单拓展字段4","${packageOrderExtendFieldFour}"),
    PACKAGE_ORDER_EXTEND_FIELD_FIVE("packageOrderExtendFieldFive","包装工单拓展字段5","${packageOrderExtendFieldFive}"),
    PACKAGE_ORDER_EXTEND_FIELD_SIX("packageOrderExtendFieldSix","包装工单拓展字段6","${packageOrderExtendFieldSix}"),
    PACKAGE_ORDER_EXTEND_FIELD_SEVEN("packageOrderExtendFieldSeven","包装工单拓展字段7","${packageOrderExtendFieldSeven}"),
    PACKAGE_ORDER_EXTEND_FIELD_EIGHT("packageOrderExtendFieldEight","包装工单拓展字段8","${packageOrderExtendFieldEight}"),
    PACKAGE_ORDER_EXTEND_FIELD_NINE("packageOrderExtendFieldNine","包装工单拓展字段9","${packageOrderExtendFieldNine}"),
    PACKAGE_ORDER_EXTEND_FIELD_TEN("packageOrderExtendFieldTen","包装工单拓展字段10","${packageOrderExtendFieldTen}"),

    CUSTOMER_CODE("customerCode", "客户编码", "${customerCode}"),
    RELATE_INSPECT_ORDER("relateInspectOrder", "批次关联检验单号", "${relateInspectOrder}"),
    CUSTOMER_NAMES("customerNames", "客户名称", "${customerNames}"),
    CUSTOMER_MATERIAL_STANDARD("customerMaterialStandard", "客户物料规格", "${customerMaterialStandard}"),
    CUSTOMER_MATERIAL_NAME("customerMaterialName", "客户物料名称", "${customerMaterialName}"),


    ;


    private String code;
    private String name;
    /**
     * 占位符
     */
    private String placeholder;

    LabelInfoEnum(String code, String name, String placeholder) {
        this.code = code;
        this.name = name;
        this.placeholder = placeholder;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (LabelInfoEnum stateEnum : LabelInfoEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (LabelInfoEnum stateEnum : LabelInfoEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static List<LabelInfoEnum> getEnumByName(List<String> showFieldList) {
        List<LabelInfoEnum> enums = new ArrayList<>();
        if (CollectionUtils.isEmpty(showFieldList)) {
            return enums;
        }
        for (LabelInfoEnum infoEnum : LabelInfoEnum.values()) {
            if (showFieldList.contains(infoEnum.code)) {
                enums.add(infoEnum);
            }
        }
        return enums;
    }

    public static LabelInfoEnum getEnumByCode(String code) {
        for (LabelInfoEnum infoEnum : LabelInfoEnum.values()) {
            if (infoEnum.getCode().equals(code)) {
                return infoEnum;
            }
        }
        return null;
    }
}
