package com.yelink.dfscommon.entity.dfs.material;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @Description 物料可配置字段表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_inspect_method")
public class MaterialInspectMethodEntity extends Model<MaterialInspectMethodEntity> {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 检验类型编号
     */
    @TableField(value = "inspect_type_code")
    private Integer inspectTypeCode;

    /**
     * 检验类型名称
     */
    @TableField(value = "inspect_type_name")
    private String inspectTypeName;

    /**
     * 检验方式编号
     */
    @TableField(value = "inspect_method_code")
    private String inspectMethodCode;

    /**
     * 检验方式名称
     */
    @TableField(value = "inspect_method_name")
    private String inspectMethodName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
