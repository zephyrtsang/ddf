package com.yelink.dfs.open.v2.order.dto;

import com.yelink.dfs.constant.product.BomItemTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单物料更新DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListMaterialUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 生产工单用料清单编号
     */
    @Schema(description = "生产工单用料清单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "生产工单用料清单编号不能为空")
    private String materialListCode;

    /**
     * 物料行
     */
    @Schema(description = "物料行", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "物料行不能为空")
    @Valid
    private List<WorkOrderMaterialListMaterials> materials;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderMaterialListMaterials implements Serializable {

        /**
         * 用料清单关联物料id（更新时必填）
         */
        @Schema(description = "用料清单关联物料id", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "用料清单关联物料id不能为空")
        private Integer id;

        /**
         * 物料编码
         */
        @Schema(description = "物料编码")
        private String materialCode;

        /**
         * 特征参数名称（推荐使用）
         */
        @Schema(description = "特征参数名称，通过skuName找到对应的特征参数skuId进行赋值")
        private String skuName;

        /**
         * 特征参数Id（兼容性保留，建议使用skuName）
         */
        @Schema(description = "特征参数Id（兼容性保留，建议使用skuName）")
        private Integer skuId;

        /**
         * ERP关联物料行id
         */
        @Schema(description = "ERP关联物料行id")
        private String externalMaterialId;

        /**
         * bom分子
         */
        @Schema(description = "bom分子")
        private BigDecimal bomNumerator;

        /**
         * bom分母
         */
        @Schema(description = "bom分母")
        private BigDecimal bomDenominator;

        /**
         * 计划数量
         */
        @Schema(description = "计划数量")
        private BigDecimal planQuantity;

        /**
         * 实际数量
         */
        @Schema(description = "实际数量")
        private BigDecimal actualQuantity;

        /**
         * 参考数量
         */
        @Schema(description = "参考数量")
        private BigDecimal referenceQuantity;

        /**
         * 累计补料出库数
         */
        @Schema(description = "累计补料出库数")
        private BigDecimal totalMaterialIssued;

        /**
         * 退料数量
         */
        @Schema(description = "退料数量")
        private BigDecimal returnQuantity;

        /**
         * 已下推数量
         */
        @Schema(description = "已下推数量")
        private BigDecimal pushDownQuantity;

        /**
         * 子项类型
         */
        @Schema(description = """
                子项类型
                1001-普通件 1002-替代件  1003-返还件  1004-联产品  1005-副产品""")
        private Integer subType;

        /**
         * BOM子物料id
         */
        @Schema(description = "BOM子物料id")
        private Integer bomRawMaterialId;

        /**
         * 生产工单用料清单物料扩展字段1
         */
        @Schema(description = "生产工单用料清单物料扩展字段1")
        private String materialListMaterialExtendFieldOne;

        /**
         * 生产工单用料清单物料扩展字段2
         */
        @Schema(description = "生产工单用料清单物料扩展字段2")
        private String materialListMaterialExtendFieldTwo;

        /**
         * 生产工单用料清单物料扩展字段3
         */
        @Schema(description = "生产工单用料清单物料扩展字段3")
        private String materialListMaterialExtendFieldThree;

        /**
         * 生产工单用料清单物料扩展字段4
         */
        @Schema(description = "生产工单用料清单物料扩展字段4")
        private String materialListMaterialExtendFieldFour;

        /**
         * 生产工单用料清单物料扩展字段5
         */
        @Schema(description = "生产工单用料清单物料扩展字段5")
        private String materialListMaterialExtendFieldFive;

        /**
         * 生产工单用料清单物料扩展字段6
         */
        @Schema(description = "生产工单用料清单物料扩展字段6")
        private String materialListMaterialExtendFieldSix;

        /**
         * 生产工单用料清单物料扩展字段7
         */
        @Schema(description = "生产工单用料清单物料扩展字段7")
        private String materialListMaterialExtendFieldSeven;

        /**
         * 生产工单用料清单物料扩展字段8
         */
        @Schema(description = "生产工单用料清单物料扩展字段8")
        private String materialListMaterialExtendFieldEight;

        /**
         * 生产工单用料清单物料扩展字段9
         */
        @Schema(description = "生产工单用料清单物料扩展字段9")
        private String materialListMaterialExtendFieldNine;

        /**
         * 生产工单用料清单物料扩展字段10
         */
        @Schema(description = "生产工单用料清单物料扩展字段10")
        private String materialListMaterialExtendFieldTen;

    }

}
