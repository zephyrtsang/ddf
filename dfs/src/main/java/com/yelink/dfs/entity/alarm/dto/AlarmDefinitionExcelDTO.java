package com.yelink.dfs.entity.alarm.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2021/11/3 15:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmDefinitionExcelDTO {
    /**
     * 告警定义id
     */
    @ExcelProperty(value = "告警ID", order = 1)
    @Schema(description = "告警ID")
    private String alarmDefinitionCode;

    /**
     * 告警定义名称
     */
    @ExcelProperty(value = "告警名称", order = 2)
    @Schema(description = "告警定义名称")
    private String alarmDefinitionName;

    /**
     * 告警级别名称
     */
    @ExcelProperty(value = "告警级别", order = 3)
    @Schema(description = "告警级别")
    private String alarmLevelName;

    /**
     * 告警类型id
     */
    @ExcelProperty(value = "告警类型id", order = 4)
    @Schema(description = "告警类型id")
    private Integer alarmClassifyId;

    /**
     * 告警分类名称
     */
    @ExcelProperty(value = "告警类型", order = 5)
    @Schema(description = "告警类型")
    private String alarmClassifyName;

    /**
     * 数据来源
     */
    @ExcelProperty(value = "数据来源", order = 6)
    @Schema(description = "数据来源")
    private String dataSourcesName;

    @ExcelProperty(value = "默认处理人", order = 7)
    @Schema(description = "默认处理人")
    private String defaultDealName;

    @ExcelProperty(value = "备注", order = 8)
    @Schema(description = "备注")
    private String remark;

    @ExcelProperty(value = "改善措施", order = 9)
    @Schema(description = "改善措施")
    private String improvementMeasure;

    @ExcelProperty(value = "创建时间", order = 10)
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 原因
     */
    @ExcelIgnore
    @Schema(description = "原因")
    private String importReason;
}
