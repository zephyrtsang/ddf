package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureControlExportDTO {

    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelIgnore
    private String craftCode;
    /**
     * 工序名称(此字段为工艺工序名称，饶燕生的需求写着工序名称)
     */
    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;


    /**
     * 工序流转条件类型
     */
    @ExcelProperty(value = "工序流转条件类型")
    private String standardCirculationDurationTypeName;

    @ExcelProperty(value = "工序流转条件")
    private Double standardCirculationDuration;


    /**
     * 生产超时阈值配置单位类型(百分比/固定值)
     */
    @ExcelProperty(value = "生产超时阈值配置单位类型")
    private String productTimeoutThresholdConfUnitTypeName;
    /**
     * 生产超时配置
     */
    @ExcelProperty(value = "生产超时配置")
    private Double productTimeoutThresholdConf;


    /**
     * 流转超时配置
     */
    @ExcelProperty(value = "流转超时配置")
    private Double flowTimeoutThresholdConf;
    /**
     * 流转超时阈值配置单位类型(百分比/固定值)
     */
    @ExcelProperty(value = "流转超时阈值配置单位类型")
    private String flowTimeoutThresholdConfUnitTypeName;

    /**
     * 最大失败次数
     */
    @ExcelProperty(value = "最大失败次数")
    private Integer maxFailCount;

    /**
     * 换算系数
     */
    @ExcelProperty(value = "换算系数")
    private Double conversionFactor;

    @ExcelProperty(value = "工序检查项")
    private String procedureInspect;

    @ExcelProperty(value = "报工系数")
    private Double coefficient;


}
