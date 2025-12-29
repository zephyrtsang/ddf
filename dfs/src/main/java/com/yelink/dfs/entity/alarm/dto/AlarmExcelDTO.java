package com.yelink.dfs.entity.alarm.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description 告警列表的导出
 * @author yangyang
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmExcelDTO {

    /**
     * 告警流水号
     */
    @ExcelProperty(value = "告警流水号")
    private String alarmCodeId;

    /**
     * 告警ID(定义)
     */
    @ExcelProperty(value = "告警ID")
    private String alarmDefinitionCode;

    /**
     * 告警分类
     */
    @ExcelProperty(value = "告警类型")
    private String alarmClassifyName;

    /**
     * 告警描述
     */
    @ExcelProperty(value = "告警名称")
    private String alarmDes;

    /**
     * 告警说明
     */
    @ExcelProperty(value = "告警说明")
    private String alarmExplain;

    /**
     * 告警级别
     */
    @ExcelProperty(value = "告警级别")
    private String alarmLevelName;

    /**
     * 告警发生时间
     */
    @ExcelProperty(value = "告警发生时间")
    private Date alarmReportTime;

    /**
     * 告警变更时间
     */
    @ExcelProperty(value = "告警变更时间")
    private Date alarmUpdateTime;

    /**
     * 上报人
     */
    @ExcelProperty(value = "告警上报人")
    private String alarmReportPersonnelNickName;

    /**
     * 处理状态
     */
    @ExcelProperty(value = "处理状态")
    private String dealStateName;

    /**
     * 处理人
     */
    @ExcelProperty(value = "告警处理人")
    private String dealNickName;

    /**
     * 处理时间
     */
    @ExcelProperty(value = "处理时间")
    private String dealTime;




}
