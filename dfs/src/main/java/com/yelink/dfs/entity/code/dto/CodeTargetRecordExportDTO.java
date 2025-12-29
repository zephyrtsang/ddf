package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/8/23 16:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CodeTargetRecordExportDTO {
    
//关联工序,开始时间,产线,物料名称,物料编号,物料码,供应商,操作时间
    /**
     * 工序名称
     */
    @ExcelProperty(value = "关联工序")
    private String produreName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线")
    private String lineName;

    /**
     * 指标名
     */
    @ExcelProperty(value = "检验项目")
    private String targetName;

    /**
     * 检验标准
     */
    @ExcelProperty(value = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @ExcelProperty(value = "检验仪器")
    private String inspectionInstrument;

    /**
     * 标准值
     */
    @ExcelProperty(value = "标准值")
    private String standardValue;

    /**
     * 指标值
     */
    @ExcelProperty(value = "检测值")
    private String value;

    /**
     * 结果
     */
    @ExcelProperty(value = "检验结果")
    private Boolean result;

    /**
     * 上报人
     */
    @ExcelProperty(value = "检验员")
    private String reportBy;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "检测时间")
    private Date reportTime;




}
