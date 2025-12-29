package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 
 * @author liangyurong
 * @date 2022-9-28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OrderTraceGroupVO {
    /**
     * 单据类型
     */
    private List<OrderTraceVO> upstreamOrders;
    private List<OrderTraceVO> downstreamOrders;


}
