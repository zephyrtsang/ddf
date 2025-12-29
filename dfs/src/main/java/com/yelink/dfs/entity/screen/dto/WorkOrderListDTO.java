package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.order.dto.WorkOrderLineDTO;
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
public class WorkOrderListDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 工单工单列表(产线大屏用)
     */
    private List<WorkOrderLineDTO> workOrderForLineScreen;
    /**
     * 工单列表
     */
    private List<WorkOrderDTO> workOrderListDTO;
    /**
     * 生产中数量
     */
    private Long inProduction;

    /**
     * 已完成数量
     */
    private Long completed;

    /**
     * 待生产数量
     */
    private Long toBeProduced;

    /**
     * 当前页
     */
    private Long current;

    /**
     * 当前页条数
     */
    private Long size;

    /**
     * 数据总条数
     */
    private Long total;
}
