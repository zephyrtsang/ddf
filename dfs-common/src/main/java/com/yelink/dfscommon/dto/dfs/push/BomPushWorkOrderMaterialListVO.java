package com.yelink.dfscommon.dto.dfs.push;

import com.yelink.dfscommon.dto.dfs.BomVO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * 按Bom下推工单用料清单的物料行对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class BomPushWorkOrderMaterialListVO extends AbstractPushDTO {

    /**
     * 使用到的编码规则id
     */
    private Integer ruleId;

    /**
     * 目标单据下推物料行信息
     */
    private List<TargetOrderPushMaterialListVO> pushOrderMaterialList;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TargetOrderPushMaterialListVO {

        /**
         * 源单单据物料行id
         */
        private Integer sourceOrderMaterialId;
        /**
         * 源单单据编号
         */
        private String sourceOrderNumber;
        /**
         * 源单据下推数量
         */
        private Double sourceOrderPushDownQuantity;

        /**
         * 源单据类型编码
         */
        private String sourceOrderType;

        /**
         * 目标单据类型编码
         */
        private String targetOrderType;
        /**
         * 编码规则json
         */
        private String prefixDetail;

        /**
         * 关联单据类型
         */
        private String relateType;
        /**
         * 关联单据编号
         */
        private String relateNumber;
        /**
         * 关联单据物料编码
         */
        private String relateMaterialCode;
        /**
         * 关联单据特征参数skuId
         */
        private Integer relateSkuId;
        /**
         * 关联单据数量
         */
        private Double relateQuantity;

        /**
         * 产品名称
         */
        private String materialName;
        /**
         * 产品编码
         */
        private String materialCode;
        /**
         * 物料字段
         */
        private MaterialEntity materialFields;
        /**
         * 特征参数skuId
         */
        private Integer skuId;
        /**
         * 生产工单用料清单计划数量
         */
        private BigDecimal materialListPlanQuantity;

        /**
         * bom对象，用于按BOM下推到各个单据使用
         */
        private BomVO bomVO;
        /**
         * bom分子
         */
        private BigDecimal bomNumerator;
        /**
         * bom分母
         */
        private BigDecimal bomDenominator;
        /**
         * 计划数量
         */
        private BigDecimal planQuantity;
        /**
         * 参考数量
         */
        private BigDecimal referenceQuantity;
        /**
         * 子项类型(1001-标准件  1002-替代件)
         */
        private Integer subType;
        /**
         * 子项类型类型
         */
        private String subTypeName;
        /**
         * BOM子物料id
         */
        private Integer bomRawMaterialId;

        /**
         * 业务主体编码
         */
        private String businessUnitCode;

        /**
         * 业务主体名称
         */
        private String businessUnitName;

        /**
         * 生产工单用料清单扩展字段1
         */
        private String materialListExtendFieldOne;
        /**
         * 生产工单用料清单扩展字段2
         */
        private String materialListExtendFieldTwo;
        /**
         * 生产工单用料清单扩展字段3
         */
        private String materialListExtendFieldThree;
        /**
         * 生产工单用料清单扩展字段4
         */
        private String materialListExtendFieldFour;
        /**
         * 生产工单用料清单扩展字段5
         */
        private String materialListExtendFieldFive;

        /**
         * 生产工单用料清单扩展字段6
         */
        private String materialListExtendFieldSix;
        /**
         * 生产工单用料清单扩展字段7
         */
        private String materialListExtendFieldSeven;
        /**
         * 生产工单用料清单扩展字段8
         */
        private String materialListExtendFieldEight;
        /**
         * 生产工单用料清单扩展字段9
         */
        private String materialListExtendFieldNine;
        /**
         * 生产工单用料清单扩展字段10
         */
        private String materialListExtendFieldTen;

        /**
         * 生产工单用料清单物料扩展字段1
         */
        private String materialListMaterialExtendFieldOne;
        /**
         * 生产工单用料清单物料扩展字段2
         */
        private String materialListMaterialExtendFieldTwo;
        /**
         * 生产工单用料清单物料扩展字段3
         */
        private String materialListMaterialExtendFieldThree;
        /**
         * 生产工单用料清单物料扩展字段4
         */
        private String materialListMaterialExtendFieldFour;
        /**
         * 生产工单用料清单物料扩展字段5
         */
        private String materialListMaterialExtendFieldFive;

        /**
         * 生产工单用料清单物料扩展字段6
         */
        private String materialListMaterialExtendFieldSix;
        /**
         * 生产工单用料清单物料扩展字段7
         */
        private String materialListMaterialExtendFieldSeven;
        /**
         * 生产工单用料清单物料扩展字段8
         */
        private String materialListMaterialExtendFieldEight;
        /**
         * 生产工单用料清单物料扩展字段9
         */
        private String materialListMaterialExtendFieldNine;
        /**
         * 生产工单用料清单物料扩展字段10
         */
        private String materialListMaterialExtendFieldTen;

    }


}
