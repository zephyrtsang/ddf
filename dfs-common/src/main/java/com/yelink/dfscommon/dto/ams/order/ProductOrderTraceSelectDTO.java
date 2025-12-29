package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 生产工单追溯生产订单dto
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOrderTraceSelectDTO {
    /**
     * 生产工单号
     */
    private String workOrderNumber;
    /**
     * 状态
     */
    private List<Integer> states;

}
