package com.yelink.dfscommon.entity.assignment;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.MaterialEntityDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/9/12 20:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationOrderEntity {
    /**
     * 作业工单id
     */
    @Schema(description = "作业工单id")
    private Integer id;

    /**
     * 作业工单编号
     */
    @Schema(description = "作业工单编号")
    private String operationNumber;

    /**
     * 生产工单编号
     */
    @Schema(description = "生产工单编号")
    private String workOrderNum;

    /**
     * 班次类型
     */
    @Schema(description = "班次类型")
    @TableField(value = "shift_type")
    private String shiftType;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    private Integer shiftId;


    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 状态id 1-创建、2-生效、3-投产、4-挂起、5-完成
     */
    @Schema(description = "状态id 1-创建、2-生效、3-投产、4-挂起、5-完成")
    private Integer state;

    /**
     * 状态名称 创建、生效、投产、挂起、完成
     */
    @Schema(description = "状态名称 创建、生效、投产、挂起、完成")
    private String stateName;

    /**
     * 排产数量
     */
    @Schema(description = "排产数量")
    private Double productCount;

    /**
     * 计划开始时间
     */
    @Schema(description = "计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartDate;

    /**
     * 计划结束时间
     */
    @Schema(description = "计划结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndDate;

    /**
     * 优先级1-正常（默认） 2-优先 3-加急 4-特急
     */
    @Schema(description = "优先级1-正常（默认） 2-优先 3-加急 4-特急")
    private Integer priority;

    /**
     * 不良数量
     */
    @Schema(description = "不良数量")
    private Double unqualified;

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    private Double finishCount;

    /**
     * 投入数量
     */
    @Schema(description = "投入数量")
    private Double inputTotal;

    /**
     * 待产数量
     */
    @Schema(description = "待产数量")
    private Double waitProductCount;

    /**
     * 制造单元名称
     */
    @Schema(description = "制造单元名称")
    private String lineName;

    /**
     * 制造单元id
     */
    @Schema(description = "制造单元id")
    private Integer lineId;

    /**
     * 制造单元类型名称
     */
    @Schema(description = "制造单元类型名称")
    private String modelName;
    /**
     * 制造单元类型Id
     */
    @Schema(description = "制造单元类型Id")
    private Integer modelId;

    /**
     * 实际工时
     */
    @Schema(description = "实际工时")
    private Double actualWorkingHours;

    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    /**
     * 实际完成时间
     */
    @Schema(description = "实际完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    /**
     * 创建人账号
     */
    @Schema(description = "创建人账号")
    private String createBy;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    private String createName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    private String updateName;

    /**
     * 修改人账号
     */
    @Schema(description = "修改人账号")
    private String updateBy;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 批次
     */
    @Schema(description = "批次")
    private String batch;

    /**
     * 载具号
     */
    @Schema(description = "载具号")
    private String vehicleCode;

    /**
     * 工装（工装模具、模具编号）
     */
    @Schema(description = "工装（工装模具、模具编号）")
    private String tooling;

    /**
     * 报工系数
     */
    @Schema(description = "报工系数")
    private Integer coefficient;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    private String producer;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 是否自动完工
     */
    @Schema(description = "是否自动完工")
    private Boolean isAutoCompleted;

    /**
     * 班组ID
     */
    @Schema(description = "班组ID")
    private Integer teamId;
    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    private Integer deviceId;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntityDTO materialFields;
}
