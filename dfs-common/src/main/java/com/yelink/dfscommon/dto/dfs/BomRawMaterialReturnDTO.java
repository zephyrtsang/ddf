package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.RationalDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author sunwu
 * @Date 2023/2/1 10:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialReturnDTO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 成品ID
     */
    @Schema(description = "成品ID")
    private Integer bomId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 用量：分母
     */
    @Schema(description = "分子")
    private BigDecimal num;

    /**
     * 用量：分母
     */
    @Schema(description = "用量：分母")
    private BigDecimal number;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

    /**
     * bom子项类型
     */
    @Schema(description = "bom子项类型")
    private String bomType;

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
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object extendOne;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planNum;

    /**
     * 通过父BOM的系数与该层系数换算而来的新的系数
     */
    private RationalDTO rational;

    /**
     * 预估损耗率
     */
    @Schema(description = "预估损耗率")
    private Double lossRate;


}
