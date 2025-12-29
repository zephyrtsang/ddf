package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-生产工单派工配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderBatchConfigDTO implements Serializable {

    /**
     * 生成批次时的订单状态
     */
    private List<Integer> productOrderStates;

    /**
     * 批次管理物料是否必填
     */
    private Boolean batchMngMaterialIsRequired;

}
