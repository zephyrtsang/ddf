package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfscommon.common.validate.FieldValueValidate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author shenzm
 * @Date 2022-10-12 13:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialOpenEntityDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
//    @UnitColumn
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 分子
     */
    @Schema(description = "分子", requiredMode = Schema.RequiredMode.REQUIRED)
//    @UnitFormatColumn
    private BigDecimal num;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * bom子项类型
     */
    @Schema(description = "bom子项类型")
    private String bomType;

    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    private String procedureCode;

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    private String bomNum;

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
     * 用量：分母
     */
    @Schema(description = "用量：分母", requiredMode = Schema.RequiredMode.REQUIRED)
//    @UnitFormatColumn
    private BigDecimal number;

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

}
