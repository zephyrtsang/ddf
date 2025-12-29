package com.yelink.dfs.entity.event.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 事件导出
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventExcelDTO {


    /**
     * 流水号
     */
    @Schema(description = "流水号")
    @ExcelProperty(value = "流水号")
    private String eventCodeId;

    /**
     * 事件定义id
     */
    @Schema(description = "事件id")
    @ExcelProperty(value = "事件id")
    private String eventDefinitionCode;

    /**
     * 事件定义名称
     */
    @Schema(description = "事件定义名称")
    @ExcelProperty(value = "事件定义名称")
    private String eventDefinitionName;

    /**
     * 事件分类名称
     */
    @ExcelProperty(value = "事件类型")
    private String eventClassifyName;


    /**
     * 事件说明
     */
    @ExcelProperty(value = "事件说明")
    private String eventExplain;

    /**
     * 上报人
     */
    @ExcelProperty(value = "上报人")
    private String eventReportPersonnelName;

    /**
     * 事件上报时间
     */
    @ExcelProperty(value = "事件上报时间")
    private Date time;

    /**
     * 工单编号
     */
    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;

    @ExcelProperty(value = "异常工时")
    private Double influenceWorkHour;

    @ExcelProperty(value = "生产订单号")
    private String productOrderNumber;

    @ExcelProperty(value = "工序")
    private String procedureName;

    @ExcelProperty(value = "工作中心")
    private String workCenterName;

    @ExcelProperty(value = "设备")
    private String deviceName;

    @ExcelProperty(value = "产线")
    private String lineName;

    @ExcelProperty(value = "班组")
    private String teamName;

    @ExcelProperty(value = "备注")
    private String remark;
}
