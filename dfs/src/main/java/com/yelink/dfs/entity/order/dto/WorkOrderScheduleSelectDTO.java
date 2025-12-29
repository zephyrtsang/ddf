package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/8/15 9:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderScheduleSelectDTO {
    private List<Integer> states;
    private List<Integer> schedulingState;
    private Integer workCenterId;

    /**
     * 生产基本单元id
     */
    private Integer productionBasicUnitId;
    /**
     * 区间开始时间
     */
    private String intervalStartTime;
    /**
     * 区间结束时间
     */
    private String intervalEndTime;

    /**
     * 多个工单编号
     */
    private List<String> workOrderNumbers;

    /**
     * 多个工单编号
     */
    private List<Integer> workOrderIds;
    
    /**
     * 工作中心关联资源类型
     */
    private String workCenterRelevanceType;
    
    private Integer current;

    private Integer size;
    
    /**
     * 待排产数量
     */
    private Double pendentQuantity;
}
