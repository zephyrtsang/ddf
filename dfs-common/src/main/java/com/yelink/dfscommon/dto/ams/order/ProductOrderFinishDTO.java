package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 生产订单完成数dto
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOrderFinishDTO {
    /**
     * 生产订单号
     */
    private String productOrderNumber;
    /**
     * 完成数
     */
    private Double finishCount;

    /**
     * 不合格数
     */
    private Double unqualifiedCount;


}
