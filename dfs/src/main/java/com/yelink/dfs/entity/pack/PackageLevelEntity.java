package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 包装层级
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_package_level")
public class PackageLevelEntity extends Model<PackageLevelEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 层级
     */
    @Schema(description = "层级")
    @TableField(value = "level")
    private Integer level;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    @TableField(value = "scheme_code")
    private String schemeCode;

    /**
     * 包装物料编码
     */
    @Schema(description = "包装物料编码")
    @TableField(value = "package_material_code")
    private String packageMaterialCode;

    /**
     * 包装物料名称
     */
    @Schema(description = "包装物料名称")
    @TableField(exist = false)
    private String containerName;

    /**
     * 包装单位
     */
    @Schema(description = "包装单位")
    @TableField(exist = false)
    private String unit;

    /**
     * 包装系数
     */
    @Schema(description = "包装系数")
    @TableField(value = "package_factor")
    private Double packageFactor;

    /**
     * 被包装物料编码
     */
    @Schema(description = "被包装物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 被包装物料名称
     */
    @Schema(description = "被包装物料名称")
    @TableField(exist = false)
    private String materialName;

    /**
     * 包装物料字段
     */
    @Schema(description = "包装物料字段")
    @TableField(exist = false)
    private MaterialEntity packageMaterialFields;

    /**
     * 被包装物料字段
     */
    @Schema(description = "被包装物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 同层的被包装物料序号
     */
    @Schema(description = "同层的被包装物料序号")
    @TableField(value = "seq")
    private Integer seq;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
