package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 前端传工单信息实体类
 * @author: zhuangwq
 * @create: 2021-07-20 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderInfoDTO {

    private List<ProductOrderEntity> orderEntities;
    private WorkOrderEntity workOrderEntity;

}
