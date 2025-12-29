package com.yelink.dfs.open.v1.report.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportCountInsertDTO {

    /**
     * 记录类型，report-报工 auto-自动记录
     */
    @Schema(description = "记录类型，report-报工 auto-自动记录")
    private String type;

    /**
     * 工单号
     */
    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrder;

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    private Double finishCount;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    private Double unqualified;

    /**
     * 账号
     */
    @Schema(description = "账号")
    private String userName;

    /**
     * 报工时间
     */
    @Schema(description = "报工时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 报工结束时间
     */
    @Schema(description = "报工结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportEndTime;

    /**
     * 生产基本单元-设备id
     */
    @Schema(description = "生产基本单元-设备id")
    private Integer deviceId;

    /**
     * 生产基本单元-班组id
     */
    @Schema(description = "生产基本单元-班组id")
    private Integer teamId;

    /**
     * 批次
     */
    @Schema(description = "批次")
    private String batch;

    /**
     * 批次备注
     */
    @Schema(description = "批次备注")
    private String batchRemark;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    private Integer shiftId;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    private Double effectiveHours;

    /**
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
    private String deviceCode;

    /**
     * 载具号
     */
    @Schema(description = "载具号")
    private String vehicleCode;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    private String operator;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    private String[] picUrls;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    private String defectDesc;

    /**
     * 人员数量
     */
    @Schema(description = "人员数量")
    private Integer crewSize;

    /**
     * 损耗数量
     */
    @Schema(description = "损耗数量")
    private Double lossQuantity;

    /**
     * 关联资源-班组code
     */
    @Schema(description = "关联资源-班组code")
    private String resourceTeamCode;

    /**
     * 关联资源-产线Code
     */
    @Schema(description = "关联资源-产线Code")
    private String resourceLineCode;

    /**
     * 质量等级
     */
    @Schema(description = "质量等级")
    private String qualityLevel;

    /**
     * 单重
     */
    private Double scaleFactor;

    /**
     * 总重
     */
    private Double totalScale;

    @Schema(description = "报工扩展字段1")
    private Object reportFieldOne;

    @Schema(description = "报工扩展字段2")
    private Object reportFieldTwo;

    @Schema(description = "报工扩展字段3")
    private Object reportFieldThree;

    @Schema(description = "报工扩展字段4")
    private Object reportFieldFour;

    @Schema(description = "报工扩展字段5")
    private Object reportFieldFive;

    @Schema(description = "工单上报类型：普通，委外 common--正常报工  subcontract--委外报工")
    private String orderReportType;

    @Schema(description = "委外供应商编码")
    private String supplierCode;

    @Schema(description = "委外供应商名称")
    private String supplierName;

    @Schema(description = "工装号列表")
    private List<String> processAssemblyList;

    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    @Schema(description = "skuId")
    private Integer skuId;
}
