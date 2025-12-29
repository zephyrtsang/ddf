package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderLineDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 工单展示实体
 * @time 2021/7/20 11:35
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 父工单
     */
    private WorkOrderLineDTO workOrderEntity;
    /**
     * 产线模型id
     */
    private Integer lineModelId;
    /**
     * 产线模型名称
     */
    private String lineModelName;
    /**
     * 子工单列表
     */
    private List<WorkOrderLineDTO> sonWorkOrderDTOS;
    /**
     * 工单下的物料对象
     */
    private MaterialEntity materialEntity;
    /**
     * 工单下的物料对象
     */
    private WorkOrderEntity workOrder;


}
