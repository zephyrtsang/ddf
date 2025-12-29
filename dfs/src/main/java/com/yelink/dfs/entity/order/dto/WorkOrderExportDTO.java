package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.converters.string.StringStringConverter;
import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 生产工单和物料信息
 *
 * @author yangyang
 * @Date 2021/10/11 21:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderExportDTO {

    @DynamicExcelProperty
    private String workOrderNumber;

    @DynamicExcelProperty
    private String workOrderName;

    /**
     * 工单状态 0-创建 1-发放 2-完成 3-关闭 4-取消
     */
    @DynamicExcelProperty(fieldCode = "state")
    private String stateName;

    /**
     * 工单派工状态 toBeAssigned-待派工、assigned-已派工
     */
    @DynamicExcelProperty(fieldCode = "assignmentState")
    private String assignmentStateName;

    @DynamicExcelProperty(defaultValue = "ERP同步单号")
    private String erpDocumentCode;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String name;

    @UnitColumn
    @DynamicExcelProperty(fieldCode = "code", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String materialCode;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String standard;

    /**
     * 客户物料编码
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String customerMaterialCode;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String customerMaterialName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String customerSpecification;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String drawingNumber;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String rawMaterial;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String unit;

    @ExcelIgnore
    private Double planQuantity;
    @UnitFormatColumn
    @DynamicExcelProperty(fieldCode = "quantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String planQuantityStr;

    @DynamicExcelProperty
    private String saleOrderNumber;

    @DynamicExcelProperty
    private String productOrderNumber;

    /**
     * 关联的销售订单物料行号
     */
    @DynamicExcelProperty(defaultValue = "关联的销售订单物料行号")
    private Integer relatedSaleOrderMaterialLineNumber;

    /**
     * 关联的生产订单物料行号
     */
    @DynamicExcelProperty(defaultValue = "关联的生产订单物料行号")
    private Integer relatedProductOrderMaterialLineNumber;

    /**
     * 计划员
     */
    @DynamicExcelProperty(defaultValue = "计划员")
    private String magNickname;

    /**
     * 计划员联系方式
     */
    @DynamicExcelProperty(defaultValue = "计划员联系方式")
    private String magPhone;

    /**
     * 单据类型
     */
    @DynamicExcelProperty(fieldCode = "orderType")
    private String orderTypeName;

    /**
     * 业务类型
     */
    @DynamicExcelProperty(fieldCode = "businessType")
    private String businessTypeName;

    /**
     * 工单创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DynamicExcelProperty(defaultValue = "工单创建时间")
    private Date createDate;

    /**
     * 计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Date startDate;

    /**
     * 计划完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Date endDate;

    @DynamicExcelProperty(defaultValue = "制造单元类型")
    private String lineModelName;

    /**
     * 制造单元名称
     */
    @DynamicExcelProperty(defaultValue = "制造单元名称")
    private String lineName;

    @DynamicExcelProperty(fieldCode = "procedureIds", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String procedureName;

    @DynamicExcelProperty(defaultValue = "工序别名")
    private String procedureAlias;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String priority;

    @ExcelIgnore
    private Double unqualified;
    @UnitFormatColumn
    @DynamicExcelProperty(fieldCode = "unqualified", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String unqualifiedStr;

    @ExcelIgnore
    private Double finishCount;
    @UnitFormatColumn
    @DynamicExcelProperty(fieldCode = "finishCount", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String finishCountStr;

    @ExcelIgnore
    private Double inputTotal;
    @UnitFormatColumn
    @DynamicExcelProperty(fieldCode = "inputTotal", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String inputTotalStr;

    @ExcelIgnore
    private Double inventoryQuantity;
    @UnitFormatColumn
    @DynamicExcelProperty(fieldCode = "inventoryQuantity", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String inventoryQuantityStr;

    /**
     * 物料当前库存
     */
    @DynamicExcelProperty(fieldCode = "currentInventory", defaultValue = "物料当前库存", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double currentInventory;

    @DynamicExcelProperty(fieldCode = "finStockCount", defaultValue = "流转数量", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double finStockCount;

    @DynamicExcelProperty(fieldCode = "productDuration", defaultValue = "生产时长", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double productDuration;

    @DynamicExcelProperty(fieldCode = "circulationDuration", defaultValue = "流转时长", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double circulationDuration;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    /**
     * 备注
     */
    @DynamicExcelProperty
    private String remarkName;

    /**
     * 进度（完成率）
     */
    @DynamicExcelProperty(converter = DoubleToPercentConverter.class, moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double progress;

    /**
     * 客户编码
     */
    @DynamicExcelProperty
    private String customerCode;

    /**
     * 客户名称
     */
    @DynamicExcelProperty
    private String customerName;

    /**
     * 设备
     */
    @DynamicExcelProperty(fieldCode = "deviceName", defaultValue = "设备名称", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String deviceName;

    /**
     * 班组
     */
    @DynamicExcelProperty(fieldCode = "teamName", defaultValue = "班组名称", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private String teamName;

    /**
     * 计划批数
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double plannedBatches;

    /**
     * 每批计划数
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double plansPerBatch;

    /**
     * 实际批数
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double actualBatches;

    /**
     * 单件理论工时
     */
    @DynamicExcelProperty(fieldCode = "theoryHour", defaultValue = "单件理论工时", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double theoryHour;

    /**
     * 产出理论工时
     */
    @DynamicExcelProperty(fieldCode = "produceTheoryHour", defaultValue = "产出理论工时", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double produceTheoryHour;

    /**
     * 计划理论工时
     */
    @DynamicExcelProperty(fieldCode = "planTheoryHour", defaultValue = "计划理论工时", moduleCode = Constants.BASE_MATERIAL_LINE_FIELD)
    private Double planTheoryHour;

    /**
     * 业务主体编码
     */
    @DynamicExcelProperty(fieldCode = "businessUnitCode", defaultValue = "业务单元编码")
    private String businessUnitCode;

    /**
     * 业务主体名称
     */
    @DynamicExcelProperty(fieldCode = "businessUnitName", defaultValue = "业务主体名称")
    private String businessUnitName;

    /**
     * 工单扩展字段1名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldOne", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldOneName;

    /**
     * 工单扩展字段2名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldTwo", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldTwoName;

    /**
     * 工单扩展字段3名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldThree", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldThreeName;

    /**
     * 工单扩展字段4名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldFour", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldFourName;

    /**
     * 工单扩展字段5名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldFive", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldFiveName;

    /**
     * 工单扩展字段6名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldSix", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldSixName;

    /**
     * 工单扩展字段7名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldSeven", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldSevenName;

    /**
     * 工单扩展字段8名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldEight", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldEightName;

    /**
     * 工单扩展字段9名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldNine", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldNineName;

    /**
     * 工单扩展字段名称10名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderExtendFieldTen", moduleCode = Constants.BASE_EXTEND_FIELD)
    private String workOrderExtendFieldTenName;

    /**
     * 工单物料扩展字段1名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldOne", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldOneName;

    /**
     * 工单物料扩展字段2名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldTwo", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldTwoName;

    /**
     * 工单物料扩展字段3名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldThree", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldThreeName;

    /**
     * 工单物料扩展字段4名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldFour", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldFourName;

    /**
     * 工单物料扩展字段5名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldFive", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldFiveName;

    /**
     * 工单物料扩展字段6名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldSix", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldSixName;

    /**
     * 工单物料扩展字段7名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldSeven", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldSevenName;

    /**
     * 工单物料扩展字段8名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldEight", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldEightName;

    /**
     * 工单物料扩展字段9名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldNine", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldNineName;

    /**
     * 工单物料扩展字段10名称
     */
    @DynamicExcelProperty(fieldCode = "workOrderMaterialExtendFieldTen", moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD)
    private String workOrderMaterialExtendFieldTenName;

    /**
     * 物料实体类扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldOne;
    /**
     * 物料实体类扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldTwo;
    /**
     * 物料实体类扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldThree;
    /**
     * 物料实体类扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldFour;
    /**
     * 物料实体类扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldFive;
    /**
     * 物料实体类扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldSix;
    /**
     * 物料实体类扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldSeven;
    /**
     * 物料实体类扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldEight;
    /**
     * 物料实体类扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldNine;
    /**
     * 物料实体类扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldTen;
    /**
     * 物料实体类扩展字段11
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
//    @ExcelProperty(converter =  StringStringConverter.class)
    private Object customFieldEleven;

    public void buildUnitColumn() {
        planQuantityStr = Optional.ofNullable(planQuantity).map(Objects::toString).orElse(null);
        unqualifiedStr =  Optional.ofNullable(unqualified).map(Objects::toString).orElse(null);
        finishCountStr = Optional.ofNullable(finishCount).map(Objects::toString).orElse(null);
        inputTotalStr = Optional.ofNullable(inputTotal).map(Objects::toString).orElse(null);
        inventoryQuantityStr =  Optional.ofNullable(inventoryQuantity).map(Objects::toString).orElse(null);
    }
}
