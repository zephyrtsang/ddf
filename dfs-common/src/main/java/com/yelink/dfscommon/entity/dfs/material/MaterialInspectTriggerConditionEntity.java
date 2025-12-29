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
 * @Description 物料检验触发条件表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_inspect_trigger_condition")
public class MaterialInspectTriggerConditionEntity extends Model<MaterialInspectTriggerConditionEntity> {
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
     * 检验触发条件编号
     */
    @TableField(value = "inspect_trigger_condition_code")
    private String inspectTriggerConditionCode;

    /**
     * 检验触发条件名称
     */
    @TableField(value = "inspect_trigger_condition_name")
    private String inspectTriggerConditionName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
