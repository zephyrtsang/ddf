package com.yelink.dfs.open.v2.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author huangxiaocheng
 * 以工单、日期（天）、工位、班次为维度
 */
@Data
@ToString
public class RecordWorkOrderCountVO {


    @Schema(description = "id")
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    private String workOrderName;

    /**
     * 工位号
     */
    @Schema(description = "工位号")
    private Integer fid;


    /**
     * 记录日期
     */
    @Schema(description = "记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 实际计划数量
     */
    @Schema(description = "实际计划数量")
    private Integer actualQuantity;

    /**
     * 已检查数量
     */
    @Schema(description = "已检查数量")
    private Integer checkedQuantity;

    /**
     * 不良品数量
     */
    @Schema(description = "不良品数量")
    private Integer defectiveQuantity;

    /**
     * 通过率:(已检查数量-不良品数量)/已检查数量
     */
    @Schema(description = "通过率:(已检查数量-不良品数量)/已检查数量")
    private Double passRate;
    /**
     * 班次类型
     */
    @Schema(description = "班次类型")
    private String shiftType;

    /**
     * 产线Id
     */
    @Schema(description = "产线Id")
    private Integer lineId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 良品数
     */
    @Schema(description = "良品数")
    private Integer qualifiedNumber;

    /**
     * 直通率
     */
    @Schema(description = "直通率")
    private Double directRate;

    /**
     * 总不良率
     */
    @Schema(description = "总不良率")
    private Double defectiveRate;

    /**
     * 返修良品数
     */
    @Schema(description = "返修良品数")
    private Integer repairQualifiedNumber;

    /**
     * 最终良品数
     */
    @Schema(description = "最终良品数")
    private Integer finalQualifiedNumber;

    /**
     * 最终良率
     */
    @Schema(description = "最终良率")
    private Double finalQualifiedRate;

    /**
     * 每日维修数量
     */
    @Schema(description = "每日维修数量")
    private Integer maintainQuantity;


}
