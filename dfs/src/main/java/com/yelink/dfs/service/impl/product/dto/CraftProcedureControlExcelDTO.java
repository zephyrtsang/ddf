package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureControlExcelDTO {

    @ExcelProperty(value = "工艺编码*")
    private String originCode;

    @ExcelProperty(value = "版本*")
    private String version;

    @ExcelIgnore
    private String craftCode;
    @ExcelIgnore
    private Integer craftId;
    /**
     * 工序名称(此字段为工艺工序名称，饶燕生的需求写着工序名称)
     */
    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;
    /**
     * 工艺工序id
     */
    @ExcelIgnore
    private Integer craftProcedureId;

    /**
     * 工序流转条件类型
     */
    @ExcelProperty(value = "工序流转条件类型")
    private String standardCirculationDurationTypeName;
    @ExcelIgnore
    private String standardCirculationDurationType;

    @ExcelProperty(value = "工序流转条件")
    private Double standardCirculationDuration;

    /**
     * 工序检查项
     */
    @ExcelProperty(value = "工序检查项")
    private String procedureInspect;
    /**
     * 跳站检查
     */
    @ExcelIgnore
    private Boolean jumpStationCheck;
    /**
     * 重做检查
     */
    @ExcelIgnore
    private Boolean reformCheck;
    /**
     * 物料检查
     */
    @ExcelIgnore
    private Boolean materialCheck;
    /**
     * 投产检查
     */
    @ExcelIgnore
    private Boolean productionCheck;
    /**
     * 工序间互检
     */
    @ExcelIgnore
    private Boolean lastValueCheck;

    /**
     * 生产超时配置
     */
    @ExcelProperty(value = "生产超时配置")
    private Double productTimeoutThresholdConf;

    /**
     * 生产超时阈值配置单位类型(百分比/固定值)
     */
    @ExcelProperty(value = "生产超时阈值配置单位类型")
    private String productTimeoutThresholdConfUnitTypeName;
    @ExcelIgnore
    private String productTimeoutThresholdConfUnitTypeCode;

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
    @ExcelIgnore
    private String flowTimeoutThresholdConfUnitTypeCode;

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

    @ExcelProperty(value = "报工系数")
    private Double coefficient;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "唯一标识符")
    private String uniCode;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;

}
