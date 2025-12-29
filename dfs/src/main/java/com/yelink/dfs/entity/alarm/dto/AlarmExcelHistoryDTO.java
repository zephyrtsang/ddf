package com.yelink.dfs.entity.alarm.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description 历史告警列表的导出
 * @author yangyang
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmExcelHistoryDTO {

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
    @ExcelProperty(value = "告警分类")
    private String alarmClassifyName;

    /**
     * 告警描述
     */
    @ExcelProperty(value = "告警描述")
    private String alarmDes;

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
     * 处理人
     */
    @ExcelProperty(value = "告警处理人")
    private String dealNickName;

    /**
     * 告警恢复时间
     */
    @ExcelProperty(value = "告警恢复时间")
    private Date alarmRecoveryTime;

    /**
     * 恢复类型
     */
    @ExcelProperty(value = "告警恢复类型")
    private String alarmRecoveryTypeName;

    @ExcelProperty(value = "告警说明")
    private String alarmExplain;

    /**
     * 工单编号
     */
    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;

    @ExcelProperty(value = "异常工时")
    private Double influenceWorkHour;

    @ExcelProperty("生产订单号")
    private String productOrderNumber;

    @ExcelProperty("工作中心")
    private String workCenterName;

    @ExcelProperty("工序")
    private String procedureName;

    @ExcelProperty("设备")
    private String deviceName;

    @ExcelProperty("产线")
    private String productionLineName;

    @ExcelProperty("班组")
    private String teamName;

    @ExcelProperty(value = "备注")
    private String remark;






}
