package com.yelink.dfs.entity.order.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitInsertDTO;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitRelationInsertDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @description: 拆分工单创建数据实体类
 * @author: shuang
 * @time: 2024/3/29
 */
@Data
@NoArgsConstructor
public class WorkOrderCreateDTO {

    /**
     * 原工单 *
     */
    @NotBlank(message = "原工单不能为空")
    private String fromWorkOrderNumber;

    /**
     * 工单编号*
     */
//    @NotBlank(message = "工单编号不能为空")
    private String workOrderNumber;


    /**
     * 工单名称*
     */
    private String workOrderName;

    /**
     * 计划数量*
     */
    @NotNull(message = "id不能为空")
    private Double planQuantity;

    /**
     * 工作中心id*
     */
    @NotNull(message = "工作中心id不能为空")
    private Integer workCenterId;

    /**
     * 工作中心名称*
     */
    @NotNull(message = "工作中心名称不能为空")
    private String workCenterName;

    /**
     * 关联的生产基本单元列表
     */
    private List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits;

//    /**
//     * 生产基本单元：设备id*
//     */
//    private Integer deviceId;
//
    /**
     * 生产基本单元：产线id*
     */
    private Integer lineId;
//
//
//    /**
//     * 生产基本单元：班组id*
//     */
//    private Integer teamId;

    /**
     * 工单关联设备id
     */
    private List<Integer> relevanceDeviceIds;

    /**
     * 工单关联班组id
     */
    @TableField(exist = false)
    private List<Integer> relevanceTeamIds;

    /**
     * 工单关联制造单元id
     */
    @TableField(exist = false)
    private List<Integer> relevanceLineIds;


    /**
     * 计划开始时间*
     */
    @NotNull(message = "计划开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;
    /**
     * 计划完成时间*
     */
    @NotNull(message = "计划完成时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    /**
     * 序号
     */
    private Integer seq;

    /**
     * 排程状态
     */
    @Schema(description = "排程状态")
    private Integer schedulingState;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    private Integer numberRuleId;

}
