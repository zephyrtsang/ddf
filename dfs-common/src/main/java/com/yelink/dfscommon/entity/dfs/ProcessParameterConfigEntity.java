package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @author
 * @Description 工艺参数配置表
 * @Date 2021-12-15 19:25
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_process_parameter_config")
public class ProcessParameterConfigEntity extends Model<ProcessParameterConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工艺id
     */
    @TableField(value = "craft_id")
    private String craftId;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    private String craftProcedureId;

    /**
     * 参数编码
     */
    @TableField(value = "parameter_coding")
    private String parameterCoding;

    /**
     * 参数名称
     */
    @TableField(value = "parameter_name")
    private String parameterName;

    /**
     * 参数值
     */
    @TableField(value = "parameter_value")
    private String parameterValue;

    /**
     * 单位
     */
    @TableField(value = "unit")
    private String unit;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 排序
     */
    @TableField(value = "sort")
    private Integer sort;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
