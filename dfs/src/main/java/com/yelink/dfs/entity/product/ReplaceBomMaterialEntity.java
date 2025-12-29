package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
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
 * 物料替代方案
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "replaceSchemeServiceImpl", method = "getById", param = "id")
@TableName("dfs_replace_bom_material")
public class ReplaceBomMaterialEntity extends Model<ReplaceBomMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * BOMid
     */
    @Schema(description = "BOMid")
    @TableField(value = "bom_id")
    private Integer bomId;

    /**
     * BOM子物料id
     */
    @Schema(description = "BOM子物料id")
    @TableField(value = "bom_material_id")
    private Integer bomMaterialId;

    /**
     * 替代料子物料id
     */
    @Schema(description = "替代料子物料id")
    @TableField(value = "replace_material_id")
    private Integer replaceMaterialId;

    /**
     * BOM子物料拓展字段
     */
    @Schema(description = "BOM子物料拓展字段")
    @TableField(value = "extend_one")
    private Object extendOne;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
