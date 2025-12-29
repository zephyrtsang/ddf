package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfs.constant.product.CraftProcedureMaterialDataSourceEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 工序用料表
 * @author zhuangweiqin
 * @Date 2021-05-25 21:18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "craftProcedureServiceImpl", method = "getById", param = "id")
@TableName("dfs_procedure_material")
public class ProcedureMaterialUsedEntity extends Model<ProcedureMaterialUsedEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID")
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    @TableField(value = "procedure_id")
    @OpLogField(name = "关联的工艺工序id", isKey = true)
    private Integer procedureId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    // @LogTag(name = "物料编码")
    @OpLogField(name = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    // @LogTag(name = "物料名称")
    @OpLogField(name = "物料名称")
    private String materialName;

    /**
     * 用量
     */
    @Schema(description = "用量")
    @TableField(value = "number")
    // @LogTag(name = "用量")
    @OpLogField(name = "用量")
    private Double number;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    private String unit;

    /**
     * 数据来源
     */
    @Schema(description = "数据来源")
    @TableField(value = "data_source")
    @OpLogField(name = "数据来源", enumClass = CraftProcedureMaterialDataSourceEnum.class)
    private String dataSource;

    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    @TableField(exist = false)
    private String craftCode;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String procedureName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @TableField(exist = false)
    private String materialStandard;
    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    @TableField(exist = false)
    private String materialTypeName;
    /**
     * 物料备注
     */
    @Schema(description = "物料备注")
    @TableField(exist = false)
    private String materialRemark;
    /**
     * 物料等级
     */
    @Schema(description = "物料等级")
    @TableField(exist = false)
    private String materialLevel;

    /**
     * 工序用料扩展字段
     */
    @Schema(description = "工序用料扩展字段编码")
    @TableField(value = "extend")
    @OpLogField(name = "工序用料扩展字段编码")
    private String extend;

    /**
     * 工序物料扩展字段
     */
    @Schema(description = "工序用料扩展字段2编码")
    @TableField(value = "extend2")
    @OpLogField(name = "工序用料扩展字段2编码")
    private String extend2;

    @Schema(description = "工序用料扩展字段3编码")
    @TableField(value = "extend3")
    @OpLogField(name = "工序用料扩展字段3编码")
    private String extend3;

    @Schema(description = "工序用料扩展字段4编码")
    @TableField(value = "extend4")
    @OpLogField(name = "工序用料扩展字段4编码")
    private String extend4;

    @Schema(description = "工序用料扩展字段5编码")
    @TableField(value = "extend5")
    @OpLogField(name = "工序用料扩展字段5编码")
    private String extend5;

    @Schema(description = "工序用料扩展字段名称")
    @TableField(exist = false)
    private String extendName;

    @Schema(description = "工序用料扩展字段2名称")
    @TableField(exist = false)
    private String extend2Name;

    @Schema(description = "工序用料扩展字段3名称")
    @TableField(exist = false)
    private String extend3Name;

    @Schema(description = "工序用料扩展字段4名称")
    @TableField(exist = false)
    private String extend4Name;

    @Schema(description = "工序用料扩展字段5名称")
    @TableField(exist = false)
    private String extend5Name;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
