package com.yelink.dfs.entity.statement.dto;


import com.alibaba.excel.converters.string.StringStringConverter;
import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 报工表导出excelVO
 *
 * @author liangyurong
 * @date 2022-08-24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporterRecordExcelDTO {
    // 工单表

    @DynamicExcelProperty
    private String workOrderNumber;

    @DynamicExcelProperty
    private String state;

    @DynamicExcelProperty
    private String materialCode;

    @DynamicExcelProperty
    private Double planQuantity;

    //@DynamicExcelProperty
    //private String craftName;

    @DynamicExcelProperty
    private String lineModelName;

    @DynamicExcelProperty
    private String lineName;

    @DynamicExcelProperty
    private String deviceName;

    @DynamicExcelProperty
    private String teamName;

    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;

    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;

    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    @DynamicExcelProperty
    private Double inputTotal;

    @DynamicExcelProperty
    private Double finishCount;

    @DynamicExcelProperty
    private Double unqualified;

    @DynamicExcelProperty
    private Double plannedWorkingHours;

    @DynamicExcelProperty
    private Double actualWorkingHours;

    @DynamicExcelProperty
    private Double circulationDuration;

    @DynamicExcelProperty
    private String orderNumber;

    @DynamicExcelProperty
    private String saleOrderNumber;

    @DynamicExcelProperty
    private String procedureName;

    @DynamicExcelProperty
    private String procedureAlias;

    @DynamicExcelProperty
    private String projectDefineName;

    // 报工表

    @DynamicExcelProperty
    private String type;

    @DynamicExcelProperty
    private String batch;

    @DynamicExcelProperty
    private String vehicleCode;

    @DynamicExcelProperty
    private String shiftType;

    @DynamicExcelProperty
    private Double reportCount;

    @DynamicExcelProperty
    private Double reportUnqualified;

    @DynamicExcelProperty
    private String defectDesc;

    /**
     * 后端是有效工时
     */
    @DynamicExcelProperty
    private Double effectiveHours;

    @DynamicExcelProperty
    private String reportDate;

    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportEndTime;

    @DynamicExcelProperty
    private String operator;

    @DynamicExcelProperty
    private String userNickname;

    @DynamicExcelProperty
    private Date createTime;

    /**
     * 对应物料表的name
     */
    @DynamicExcelProperty(fieldCode = "name", moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String materialName;

    /**
     * 销售订单号-客户名称
     */
    @DynamicExcelProperty
    private String customerName;


    /**
     * 工作中心
     */
    @DynamicExcelProperty
    private String workCenterName;


    /**
     * 基本生产单元类型
     */
    @DynamicExcelProperty
    private String workCenterTypeName;

    /**
     * 关联资源类型
     */
    @DynamicExcelProperty
    private String resourceTypeName;

    ///**
    // * 关联资源-制造单元名称
    // */
    //@DynamicExcelProperty
    //private String resourceLineName;
    //
    ///**
    // * 关联资源-班组名称
    // */
    //@DynamicExcelProperty
    //private String resourceTeamName;
    //
    ///**
    // * 关联资源-设备名称
    // */
    //@DynamicExcelProperty
    //private String resourceDeviceName;

    /**
     * 产成品损耗数量
     */
    @DynamicExcelProperty
    private Double lossQuantity;

    /**
     * 人员数量
     */
    @DynamicExcelProperty
    private Integer crewSize;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String unit;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String drawingNumber;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String standard;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD)
    private String rawMaterial;

    @DynamicExcelProperty
    private Double scaleFactor;
    /**
     * 标准单重
     */
    @DynamicExcelProperty
    private Double standardScaleFactor;
    /**
     * 总重
     */
    @DynamicExcelProperty
    private Double totalScale;

    /**
     * 报工系数
     */
    @DynamicExcelProperty
    private Double coefficient;

    /**
     * 报工拓展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String reportFieldOneName;
    /**
     * 报工拓展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String reportFieldTwoName;
    /**
     * 报工拓展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String reportFieldThreeName;
    /**
     * 报工拓展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String reportFieldFourName;
    /**
     * 报工拓展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String reportFieldFiveName;

    /**
     * 物料实体类扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldOne;
    /**
     * 物料实体类扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldTwo;
    /**
     * 物料实体类扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldThree;
    /**
     * 物料实体类扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldFour;
    /**
     * 物料实体类扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldFive;
    /**
     * 物料实体类扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldSix;
    /**
     * 物料实体类扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldSeven;
    /**
     * 物料实体类扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldEight;
    /**
     * 物料实体类扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldNine;
    /**
     * 物料实体类扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldTen;
    /**
     * 物料实体类扩展字段11
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD, converter = StringStringConverter.class)
    private Object customFieldEleven;

    public static ReporterRecordExcelDTO convertToReporterRecordExportDTO(ReporterRecordVO recordVO, MaterialEntity materialFields) {
        ReporterRecordExcelDTO build = ReporterRecordExcelDTO.builder()
                .workOrderNumber(recordVO.getWorkOrderNumber())
                .state(recordVO.getState())
                .materialCode(recordVO.getMaterialCode())
                .planQuantity(recordVO.getPlanQuantity())
                //.craftName(recordVO.getCraftName())
                .lineModelName(recordVO.getLineModelName())
                .lineName(recordVO.getLineName())
                .deviceName(recordVO.getDeviceName())
                .teamName(recordVO.getTeamName())
                .startDate(recordVO.getStartDate())
                .endDate(recordVO.getEndDate())
                .actualStartDate(recordVO.getActualStartDate())
                .actualEndDate(recordVO.getActualEndDate())
                .inputTotal(recordVO.getInputTotal())
                .finishCount(recordVO.getFinishCount())
                .unqualified(recordVO.getUnqualified())
                .plannedWorkingHours(recordVO.getPlannedWorkingHours())
                .actualWorkingHours(recordVO.getActualWorkingHours())
                .circulationDuration(recordVO.getCirculationDuration())
                .orderNumber(recordVO.getOrderNumber())
                .saleOrderNumber(recordVO.getSaleOrderNumber())
                .procedureName(recordVO.getProcedureName())
                .procedureAlias(recordVO.getProcedureAlias())
                .projectDefineName(recordVO.getProjectDefineName())
                .type(recordVO.getType())
                .batch(recordVO.getBatch())
                .vehicleCode(recordVO.getVehicleCode())
                .shiftType(recordVO.getShiftType())
                .reportCount(recordVO.getReportCount())
                .reportUnqualified(recordVO.getReportUnqualified())
                .defectDesc(recordVO.getDefectDesc())
                .effectiveHours(recordVO.getEffectiveHours())
                .reportDate(DateUtil.format(recordVO.getReportDate(), DateUtil.DATE_FORMAT))
                .reportTime(recordVO.getReportTime())
                .reportEndTime(recordVO.getReportEndTime())
                .operator(recordVO.getOperator())
                .userNickname(recordVO.getUserNickname())
                .createTime(recordVO.getCreateTime())
                .customerName(recordVO.getCustomer())
                .workCenterName(recordVO.getWorkCenterName())
                .workCenterTypeName(recordVO.getWorkCenterTypeName())
                .resourceTypeName(recordVO.getResourceTypeName())
                //.resourceLineName(recordVO.getResourceLineName())
                //.resourceTeamName(recordVO.getResourceTeamName())
                //.resourceDeviceName(recordVO.getResourceDeviceName())
                .lossQuantity(recordVO.getLossQuantity())
                .crewSize(recordVO.getCrewSize())
                .unit(materialFields.getComp())
                .materialName(materialFields.getName())
                .drawingNumber(materialFields.getDrawingNumber())
                .rawMaterial(materialFields.getRawMaterial())
                .scaleFactor(recordVO.getScaleFactor())
                .standardScaleFactor(recordVO.getStandardScaleFactor())
                .totalScale(recordVO.getTotalScale())
                .reportFieldOneName(recordVO.getReportFieldOne())
                .reportFieldTwoName(recordVO.getReportFieldTwo())
                .reportFieldThreeName(recordVO.getReportFieldThree())
                .reportFieldFourName(recordVO.getReportFieldFour())
                .reportFieldFiveName(recordVO.getReportFieldFive())
                .build();
        build.setCustomFieldOne(materialFields.getCustomFieldOne());
        build.setCustomFieldTwo(materialFields.getCustomFieldTwo());
        build.setCustomFieldThree(materialFields.getCustomFieldThree());
        build.setCustomFieldFour(materialFields.getCustomFieldFour());
        build.setCustomFieldFive(materialFields.getCustomFieldFive());
        build.setCustomFieldSix(materialFields.getCustomFieldSix());
        build.setCustomFieldSeven(materialFields.getCustomFieldSeven());
        build.setCustomFieldEight(materialFields.getCustomFieldEight());
        build.setCustomFieldNine(materialFields.getCustomFieldNine());
        build.setCustomFieldTen(materialFields.getCustomFieldTen());
        build.setCustomFieldEleven(materialFields.getCustomFieldEleven());
        return build;
    }
}

