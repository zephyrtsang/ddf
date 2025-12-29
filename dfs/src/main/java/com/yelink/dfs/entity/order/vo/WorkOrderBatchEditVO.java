package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 标签打印的数据源单据
 * @author: zhuangwq
 * @create: 2024-02-27 10:49
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBatchEditVO {

    private Integer workOrderId;

    private String workOrderNumber;

    private String workCenterType;

    private Integer workCenterId;

}
