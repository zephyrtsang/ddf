package com.yelink.dfs.entity.event.dto;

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
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventDefinitionExcelDTO {
    /**
     * 事件定义id
     */
    @ExcelProperty(value = "事件ID", order = 1)
    @Schema(description = "事件ID")
    private String eventDefinitionCode;

    /**
     * 事件定义名称
     */
    @ExcelProperty(value = "事件名称", order = 2)
    @Schema(description = "事件定义名称")
    private String eventDefinitionName;


    /**
     * 告警类型id
     */
    @ExcelProperty(value = "事件类型id", order = 3)
    @Schema(description = "事件类型id")
    private Integer eventClassifyId;

    /**
     * 告警分类名称
     */
    @ExcelProperty(value = "事件类型", order = 4)
    @Schema(description = "事件类型")
    private String eventClassifyName;


    @ExcelProperty(value = "备注", order = 5)
    @Schema(description = "备注")
    private String remark;

    @ExcelProperty(value = "改善措施", order = 6)
    @Schema(description = "改善措施")
    private String improvementMeasure;

    @ExcelProperty(value = "数据来源")
    private String dataSourcesName;

    @ExcelProperty(value = "创建人")
    private String createByName;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "更新人")
    private String updateByName;

    @ExcelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 原因
     */
    @ExcelIgnore
    @Schema(description = "原因")
    private String importReason;
}
