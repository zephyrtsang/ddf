package com.yelink.dfs.entity.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitRelationInsertDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zhuang
 * @Date 2022/4/22 10:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchUpdateWorkOrderDTO {
    @NotEmpty
    private List<Integer> list;
    /**
     * 状态
     * 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消
     */
    @Schema(description = "状态 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消")
    @NotNull
    private Integer state;
    /**
     * 派工状态
     */
    @Schema(description = "派工状态 toBeAssigned-待派工、assigned-已派工")
    private String assignmentState;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planQuantity;

    /**
     * 计划开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划开始时间")
    private Date startDate;

    /**
     * 计划结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "计划结束时间")
    private Date endDate;

    /**
     * 工作中心类型：device, line, team
     *
     * @see com.yelink.dfscommon.constant.model.WorkCenterTypeEnum
     */
    @Schema(description = "工作中心类型")
    private String workCenterType;

//    /**
//     * 根据中作中心类型选择，lineId, teamId，deviceId对应的值
//     */
//    @Schema(description = "生产基本单元id")
//    private Integer productionBasicUnitId;

    /**
     * 上料防错类型
     */
    @Schema(description = "上料防错类型")
    private String materialCheckType;

    /**
     * 领料状态名称
     */
    @Schema(description = "领料状态名称")
    private String pickingStateName;

    /**
     * 多个用逗号隔开
     */
    @Schema(description = "生产订单号")
    private String productOrderNumbers;

    /**
     * 是否允许自动新增报工记录
     * 条件：符合`完工自动报工`的配置条件下，完工时检查有无报工记录，如无报工记录，自动补充等于计划数的报工记录
     */
    @Schema(description = "是否允许自动新增报工记录")
    private Boolean isAutoReport;

    /**
     * 投产检查结果（true--通过  false--不通过  null--空）
     */
    @Schema(description = "投产检查结果（true--通过  false--不通过  null--空）")
    private Boolean investCheckResult;

    /**
     * 关联的生产基本单元列表
     */
    @Schema(description = "关联的生产基本单元列表")
    private List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits;

}
