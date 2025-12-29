package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/4 14:59
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPushDownDTO {

    /**
     * 生产工单列表
     */
    private List<WorkOrderEntity> workOrderEntities;

    /**
     * 下推生产工单用料清单时使用到的编码规则id
     */
    private Integer materialListNumberRuleId;

    /**
     * 批量下推生产工单用料清单时，使用到的编码规则Json
     */
    private String materialListJsonDetail;

    /**
     * 下推规则id
     */
    private Integer itemId;

}
