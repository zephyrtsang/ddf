package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;

/**
 * 工单更新的入参
 * 默认全部都要。不需要时，手动设置为false
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSmartUpdateDTO {
    private static final boolean DEFAULT_IS = true;

    private WorkOrderEntity workOrder;

    private String username;

    /**
     * 是否更新关联订单数据
     */
    private Boolean isUpdateRelateOrder;

    /**
     * 是否自动创建流水码
     */
    private Boolean isAutoGenerate;

    /**
     * 是否计算计划工时
     */
    private Boolean isCalPlannedWorkHours;

    /**
     * 是否维护 项目和合同 的关系
     */
    private Boolean isUpdateProjectContract;

    /**
     * 是否更新 工单计划
     */
    private Boolean isUpdateWorkOrderPlan;

    /**
     * 是否更新 计划数量对应得重量记录
     */
    private Boolean isUpdateMaterialPlan;

    /**
     * 是否维护 附件
     */
    private Boolean isUpdateFile;

    /**
     * 是否维护 工单投产班组成员信息
     */
    private Boolean isUpdateWorkOrderTeam;

    /**
     * 是否更新 与工艺工序的关系
     */
    private Boolean isUpdateProcedureRelation;

    /**
     * 是否更新 工单关联资源
     */
    private Boolean isUpdateRelevanceResource;

    /**
     * 是否更新 工单-生产基本单元
     */
    private Boolean isUpdateProductBasicUnitRelation;

    /**
     * 是否更新 工单投产排序表
     */
    private Boolean isUpdateOrderExecuteSeq;

    /**
     * 是否更新 工单每日完成数、不合格数
     */
    private Boolean isUpdateDayCount;

    public Boolean getIsAutoGenerate() {
        return Optional.ofNullable(isAutoGenerate).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateRelateOrder() {
        return Optional.ofNullable(isUpdateRelateOrder).orElse(DEFAULT_IS);
    }

    public Boolean getIsCalPlannedWorkHours() {
        return Optional.ofNullable(isCalPlannedWorkHours).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateProjectContract() {
        return Optional.ofNullable(isUpdateProjectContract).orElse(DEFAULT_IS);
    }

//    public Boolean getIsUpdateWorkOrderPlan() {
//        return Optional.ofNullable(isUpdateWorkOrderPlan).orElse(DEFAULT_IS);
//    }

    public Boolean getIsUpdateMaterialPlan() {
        return Optional.ofNullable(isUpdateMaterialPlan).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateFile() {
        return Optional.ofNullable(isUpdateFile).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateWorkOrderTeam() {
        return Optional.ofNullable(isUpdateWorkOrderTeam).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateProcedureRelation() {
        return Optional.ofNullable(isUpdateProcedureRelation).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateRelevanceResource() {
        return Optional.ofNullable(isUpdateRelevanceResource).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateProductBasicUnitRelation() {
        return Optional.ofNullable(isUpdateProductBasicUnitRelation).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateOrderExecuteSeq() {
        return Optional.ofNullable(isUpdateOrderExecuteSeq).orElse(DEFAULT_IS);
    }

    public Boolean getIsUpdateDayCount() {
        return Optional.ofNullable(isUpdateDayCount).orElse(DEFAULT_IS);
    }

    public static WorkOrderSmartUpdateDTO onlyState(WorkOrderEntity workOrder, String username) {
        return WorkOrderSmartUpdateDTO.builder()
                .workOrder(workOrder)
                .username(username)
                .isUpdateRelateOrder(false)
                .isCalPlannedWorkHours(false)
                .isUpdateProjectContract(false)
//                .isUpdateWorkOrderPlan(false)
                .isUpdateMaterialPlan(false)
                .isUpdateFile(false)
                .isUpdateWorkOrderTeam(false)
                .isUpdateProcedureRelation(false)
                .isUpdateRelevanceResource(false)
                .isUpdateProductBasicUnitRelation(false)
                .isUpdateDayCount(false)
                .build();
    }

    public static WorkOrderSmartUpdateDTO common(WorkOrderEntity workOrder, String username) {
        return WorkOrderSmartUpdateDTO.builder()
                .workOrder(workOrder)
                .username(username)
                .build();
    }

}
