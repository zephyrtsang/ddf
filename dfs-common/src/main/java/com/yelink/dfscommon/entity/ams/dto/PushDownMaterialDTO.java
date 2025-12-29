package com.yelink.dfscommon.entity.ams.dto;

import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Chensn
 * @Date 2022/8/31 12:23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PushDownMaterialDTO {

    /**
     * BOM编码
     */
    private String bomNum;
    /**
     * BOM编码
     */
    private String bomVersion;

    /**
     * 产品名称
     */
    private String materialName;

    /**
     * 产品编码
     */
    private String materialCode;

    /**
     * 产品类型
     */
    private Integer materialType;

    /**
     * 下推数量
     */
    private Double pushNum;

    /**
     * 当前库存
     */
    private Double inventoryQuantity;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    /**
     * 通过编码规则生成的编号配置（JSON）
     */
    private String prefixDetail;

    /**
     * 特征参数skuId
     */
    private Integer skuId;

}

