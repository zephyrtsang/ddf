package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 业务配置-采购订单配置
 *
 * @author 
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderConfigDTO implements Serializable {

    /**
     * 是否允许采购数量大于需求数量
     */
    private Boolean enablePurchaseDemandQuantityConfig;

}
