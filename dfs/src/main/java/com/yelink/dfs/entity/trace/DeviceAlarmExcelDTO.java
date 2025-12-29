package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.alarm.AlarmEntity;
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
public class DeviceAlarmExcelDTO {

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
     * 告警级别
     */
    @ExcelProperty(value = "告警级别")
    private String alarmLevelName;

    /**
     * 告警描述
     */
    @ExcelProperty(value = "告警名称")
    private String alarmDes;

    /**
     * 告警分类
     */
    @ExcelProperty(value = "告警类型")
    private String alarmClassifyName;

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
     * 处理状态
     */
    @ExcelProperty(value = "处理状态")
    private String dealStateName;

    /**
     * 告警添加类型（auto-自动 manual-手动）
     */
    @ExcelProperty(value = "告警添加类型")
    private String alarmAddType;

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

    public static DeviceAlarmExcelDTO convertToDTO(AlarmEntity res) {
        return DeviceAlarmExcelDTO.builder()
                .alarmCodeId(res.getAlarmCodeId())
                .alarmDefinitionCode(res.getAlarmDefinitionCode())
                .alarmLevelName(res.getAlarmLevelName())
                .alarmDes(res.getAlarmDes())
                .alarmClassifyName(res.getAlarmClassifyName())
                .alarmReportTime(res.getAlarmReportTime())
                .alarmUpdateTime(res.getAlarmUpdateTime())
                .dealStateName(res.getDealStateName())
                .alarmAddType(res.getAlarmAddType())
                .alarmReportPersonnelNickName(res.getAlarmReportPersonnelNickName())
                .dealNickName(res.getDealNickName())
                .build();
    }
}
