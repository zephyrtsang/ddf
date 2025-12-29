package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.constant.product.BomTypeEnum;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author zhuangweiqin
 * @Date 2021-04-10 13:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialUpdateInsertDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
//    @UnitColumn
    @NotBlank(message = "bom子物料编码不能为空")
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * bom子项类型
     */
    @Schema(description = "bom子项类型,1001-普通件 1002-替代件  1003-返还件  1004-联产品  1005-副产品", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer bomType = BomItemTypeEnum.ORDINARY_PARTS.getCode();

    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    private String procedureCode;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    private String version;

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
     * 所需物料数量
     */
    @Schema(description = "分子")
//    @UnitFormatColumn
    private BigDecimal num = BigDecimal.ONE;

    /**
     * 用量：分母
     */
    @Schema(description = "用量：分母")
//    @UnitFormatColumn
    private BigDecimal number = BigDecimal.ONE;

    /**
     * 替代物id（多个则按逗号分隔）
     */
    @Schema(description = "替代物id（多个则按逗号分隔）")
    @FieldValueValidate(regex = "\\d+")
    private String replaceMaterialId;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 扩展字段1
     */
    private Object extendOne;

}
