package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 生产订单用料清单物料相关数量实体类
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOrderMaterialListMaterialQuantityDTO {

    /**
     * 生产订单用料清单物料行ID
     */
    private Integer materialListMaterialId;

    /**
     * 实际数量
     */
    private Double actualQuantity;
    /**
     * 累计补领数量
     */
    private Double takeOutQuantity;
    /**
     * 退料数量
     */
    private Double returnQuantity;

}
