package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 包装方案
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag()
@TableName("dfs_package_scheme_material")
public class PackageSchemeMaterialEntity extends Model<PackageSchemeMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    @TableField(value = "scheme_code")
    // @LogTag(name = "包装方案编码")
    @OpLogField(name = "包装方案编码")
    private String schemeCode;

    /**
     * 包装方案名称
     */
    @Schema(description = "包装方案名称")
    @TableField(value = "scheme_name")
    private String schemeName;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
