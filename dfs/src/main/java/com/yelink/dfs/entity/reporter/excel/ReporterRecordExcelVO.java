package com.yelink.dfs.entity.reporter.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfs.entity.statement.dto.MaterialTypeConfigFieldExportDTO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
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
public class ReporterRecordExcelVO extends MaterialTypeConfigFieldExportDTO {
    // 工单表

    @ExcelProperty("生产工单号")
    private String workOrderNumber;

    @ExcelProperty("状态")
    private String state;

    @ExcelProperty("产品编码")
    private String materialCode;

    @ExcelProperty("计划数量")
    private Double planQuantity;

    @ExcelProperty("工序名称")
    private String procedureName;

    @ExcelProperty("工序别名")
    private String procedureAlias;

    @ExcelProperty("工作中心")
    private String workCenterName;

    @ExcelProperty("项目名称")
    private String projectDefineName;

    @ExcelProperty("制造单元类型")
    private String lineModelName;

    @ExcelProperty("制造单元名称")
    private String lineName;

    @ExcelProperty("计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;

    @ExcelProperty("计划完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;

    @ExcelProperty("实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    @ExcelProperty("实际完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    @ExcelProperty("投入数量")
    private Double inputTotal;

    @ExcelProperty("计划工时")
    private Double plannedWorkingHours;

    @ExcelProperty("投产时长")
    private Double actualWorkingHours;

    @ExcelProperty("流转时长")
    private Double circulationDuration;

    @ExcelProperty("上报完成数")
    private Double reportCount;

    @ExcelProperty("上报不良数")
    private Double reportUnqualified;

    @ExcelProperty("上报报工时长")
    private Double reportHumanHour;

    @ExcelProperty("审核完成数")
    private Double auditCount;

    @ExcelProperty("审核不良数")
    private Double auditUnqualified;

    @ExcelProperty("审核报工时长")
    private Double auditHumanHour;

    @ExcelProperty("审核人")
    private String auditorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty("审核时间")
    private Date auditTime;

    @ExcelProperty("生产订单号")
    private String orderNumber;

    @ExcelProperty("销售订单号")
    private String saleOrderNumber;

    // 报工表

    @ExcelProperty("上报方式")
    private String type;

    @ExcelProperty("批次")
    private String batch;

    @ExcelProperty("载具号")
    private String vehicleCode;

    @ExcelProperty("班次")
    private String shiftType;

    @ExcelProperty("上报完成数")
    private Double finishCountTwo;

    @ExcelProperty("上报不良数")
    private Double unqualifiedTwo;

    @ExcelProperty("不良描述")
    private String defectDesc;

    /**
     * 后端是有效工时
     */
    @ExcelProperty("上报工时")
    private double effectiveHours;

    @ExcelProperty("生产日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reportDate;

    @ExcelProperty("报工开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    @ExcelProperty("报工结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportEndTime;

    @ExcelProperty("操作员")
    private String operator;

    @ExcelProperty("上报人")
    private String userNickname;

    @ExcelProperty("上报时间")
    private Date createTime;

    /**
     * 对应物料表的name
     */
    @ExcelProperty("产品名称")
    private String materialName;

    /**
     * 客户名称
     */
    @ExcelProperty("客户名称")
    private String customer;

    @ExcelProperty(value = "物料编码")
    private String code;

    @ExcelProperty(value = "单位")
    private String unit;

    @ExcelProperty(value = "图号")
    private String drawingNumber;

    @ExcelProperty(value = "物料规格")
    private String standard;

    @ExcelProperty(value = "材质")
    private String rawMaterial;

    @ExcelProperty(value = "质量等级")
    private String qualityLevel;

    /**
     * 单件理论工时
     */
    @ExcelProperty(value = "单件理论工时")
    private Double theoryHour;
    /**
     * 产出理论工时
     */
    @ExcelProperty(value = "产出理论工时")
    private Double produceTheoryHour;

    @ExcelProperty(value = "单重")
    private Double scaleFactor;
    /**
     * 标准单重
     */
    @ExcelProperty(value = "标准单重")
    private Double standardScaleFactor;
    /**
     * 总重
     */
    @ExcelProperty(value = "总重")
    private Double totalScale;

    @ExcelProperty(value = "工单报工类型")
    private String orderReportName;

    @ExcelProperty("报工扩展字段1")
    private String reportFieldOneName;

    @ExcelProperty("报工扩展字段2")
    private String reportFieldTwoName;

    @ExcelProperty("报工扩展字段3")
    private String reportFieldThreeName;

    @ExcelProperty("报工扩展字段4")
    private String reportFieldFourName;

    @ExcelProperty("报工扩展字段5")
    private String reportFieldFiveName;

    public static ReporterRecordExcelVO convertToReporterRecordExportDTO(ReporterRecordVO recordVO) {
        ReporterRecordExcelVO excelVO = JacksonUtil.convertObject(recordVO, ReporterRecordExcelVO.class);
        MaterialEntity materialFields = JacksonUtil.convertObject(recordVO.getMaterialFields(), MaterialEntity.class);
        excelVO.setUnit(materialFields.getComp());
        excelVO.setCode(materialFields.getCode());
        excelVO.setMaterialName(materialFields.getName());
        excelVO.setDrawingNumber(materialFields.getDrawingNumber());
        excelVO.setStandard(materialFields.getStandard());
        excelVO.setRawMaterial(materialFields.getRawMaterial());
        excelVO.setQualityLevel(materialFields.getQualityLevel());
        MaterialTypeConfigFieldExportDTO.setMaterialFieldVale(excelVO, materialFields);
        return excelVO;
    }
}

