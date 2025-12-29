package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomReverseDTO {

    /**
     * Bom信息
     */
    private BomEntity bomEntity;

    /**
     * 物料编码
     */
    private MaterialEntity materialFields;

    /**
     * sku对象
     */
    protected SkuEntity skuEntity;

    /**
     * 孩子节点
     */
    private List<BomReverseDTO> parentDTOs;

}
