package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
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
@TableName("dfs_replace_scheme_material")
public class ReplaceSchemeMaterialEntity extends Model<ReplaceSchemeMaterialEntity> {

    private static final long serialVersionUID = 1L;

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
    @OpLogField(name = "方案编码", isKey = true)
    private String schemeCode;

    /**
     * 替代物料编码
     */
    @Schema(description = "替代物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "replace_material_code")
    @OpLogField(name = "替代物料编码", isKey = true)
    private String replaceMaterialCode;

    /**
     * 替代bom子项类型（1001-标准件 1002-替代件）
     */
    @Schema(description = "主bom子项类型（1001-标准件 1002-替代件）")
    @TableField(value = "replace_bom_type")
    private Integer replaceBomType;

    /**
     * 替代用量：分子
     */
    @Schema(description = "替代用量：分子")
    @TableField(value = "replace_molecule")
    @OpLogField(name = "替代用量：分子")
    private Double replaceMolecule;

    /**
     * 替代用量：分母
     */
    @Schema(description = "替代用量：分母")
    @TableField(value = "replace_denominator")
    @OpLogField(name = "替代用量：分母")
    private Double replaceDenominator;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    @TableField(value = "priority")
    @OpLogField(name = "优先级")
    private Integer priority;

    /**
     * 替代物备注
     * @param
     * @return
     */
    @Schema(description = "替代物备注")
    @TableField(value = "remark")
    @OpLogField(name = "替代物备注")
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

    /**
     * 物料当前库存
     */
    @Schema(description = "物料当前库存")
    @TableField(exist = false)
    private Double stockQuantity;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
