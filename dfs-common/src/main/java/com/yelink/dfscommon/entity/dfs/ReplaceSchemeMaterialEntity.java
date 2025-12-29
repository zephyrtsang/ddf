package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 物料替代方案关联的物料
 *
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeMaterialEntity extends Model<ReplaceSchemeMaterialEntity> {


    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 方案编码
     */
    @Schema(description = "方案编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "scheme_code")
    private String schemeCode;

    /**
     * 替代物料编码
     */
    @Schema(description = "替代物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "replace_material_code")
    private String replaceMaterialCode;

    /**
     * 替代bom子项类型（1001-标准件 1002-替代件）
     */
    @Schema(description = "替代bom子项类型（1001-标准件 1002-替代件）")
    @TableField(value = "replace_bom_type")
    private Integer replaceBomType;

    /**
     * 替代用量：分子
     */
    @Schema(description = "替代用量：分子")
    @TableField(value = "replace_molecule")
    private Double replaceMolecule;

    /**
     * 替代用量：分母
     */
    @Schema(description = "替代用量：分母")
    @TableField(value = "replace_denominator")
    private Double replaceDenominator;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    @TableField(value = "priority")
    private Integer priority;

    /**
     * 替代物备注
     * @param
     * @return
     */
    @Schema(description = "替代物备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段（无需填写）")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
