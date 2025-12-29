package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Zhuangwq
 * @description
 * @Date 2024/11/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseMsgResponseDTO {

    /**
     * 出入库类型
     */
    private String inOrOutType;

    /**
     * 关联单据类型
     */
    private String relateType;
    /**
     * 关联单据号
     */
    private String relateOrder;
    /**
     * 仓库物料行信息
     */
    private List<WarehouseMaterialDTO> maters;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WarehouseMaterialDTO {
        /**
         * 关联单据物料行id
         */
        private Integer relateRowIndex;
        private String materialCode;
        private Integer skuId;
        /**
         * wms所有关联这个上游单据的数量之和
         */
        private Double relateActualAmount;

        /**
         * 批次
         */
        private String barCode;
        /**
         * 该批次入库数量之和
         */
        private Double barCodeAmount;

    }

}

