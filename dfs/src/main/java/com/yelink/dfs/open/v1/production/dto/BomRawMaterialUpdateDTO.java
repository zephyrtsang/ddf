package com.yelink.dfs.open.v1.production.dto;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/3/18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * bom编码
     */
    @Schema(description = "bom编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "bom编码不能为空")
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "bom版本不能为空")
    private String version;

    /**
     * 子物料
     */
    @Schema(description = "子物料", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "bom子物料列表不能为空")
    @Valid
    private List<BomRawMaterials> bomRawMaterials;


    @Data
    @Builder
    public static class BomRawMaterials {

        /**
         * id
         */
        @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "id不能为空")
        private Integer id;

        /**
         * 物料编码
         */
        @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = " bom子物料编码不能为空")
        private String code;

        /**
         * 描述
         */
        @Schema(description = "描述")
        private String bomDescribe;

        /**
         * 用量：分子
         */
        @Schema(description = "用量：分子，默认为1")
        private BigDecimal num;

        /**
         * 用量：分母
         */
        @Schema(description = "用量：分母，默认为1")
        private BigDecimal number;

        /**
         * 备注
         */
        @Schema(description = "备注")
        private String remark;

        /**
         * bom子项类型
         */
        @Schema(description = """
                bom子项类型，默认为普通件
                1001--普通件
                1002--替代件
                1003--返还件
                1004--联产品
                1005--副产品""")
        private String bomType;

        /**
         * 工序编号
         */
        @Schema(description = "工序编号")
        private String procedureCode;

        /**
         * 固定损耗
         */
        @Schema(description = "固定损耗")
        private Double fixedDamage;

        /**
         * 预估损耗率
         */
        @Schema(description = "预估损耗率")
        private Double lossRate;

        /**
         * 特征参数skuId
         */
        @Schema(description = "特征参数Id")
        private Integer skuId;

        /**
         * 特征参数编码
         */
        @Schema(description = "特征参数编码，优先使用特征参数Id，当特征参数Id为空时，该字段有效")
        private String skuCode;

        /**
         * 扩展字段1
         */
        @Schema(description = "扩展字段1")
        private Object extendOne;

    }


}
