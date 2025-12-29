package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 辅助计划--物料库存对象
 * @author: zhuang
 * @create:
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialInventoryVO {

    /**
     * 当前库存
     */
    private Double currentInventory;
    /**
     * 可用库存
     */
    private Double availableInventory;

}
