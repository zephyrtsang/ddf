package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @author
 * @Description 工序工艺参数
 * @Date 2021-12-15 19:25
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_process_parameter")
public class ProcedureProcessParameterEntity extends Model<ProcedureProcessParameterEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工序编码
     */
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序编码", isKey = true)
    private String procedureCode;

    /**
     * 参数编码
     */
    @TableField(value = "parameter_coding")
    @OpLogField(name = "参数编码")
    private String parameterCoding;

    /**
     * 参数名称
     */
    @TableField(value = "parameter_name")
    @OpLogField(name = "参数名称")
    private String parameterName;

    /**
     * 类型 (字符 数值 表格？)
     */
    @TableField(value = "type")
    @OpLogField(name = "类型")
    private String type;

    /**
     * 类型名称 (字符 数值 表格？)
     */
    @TableField(exist = false)
    @OpLogField(name = "类型名称")
    private String typeName;

    /**
     * 单位
     */
    @TableField(value = "unit")
    @OpLogField(name = "单位")
    private String unit;

    /**
     * 输入方式
     */
    @TableField(value = "input_mode")
    @OpLogField(name = "输入方式")
    private String inputMode;

    /**
     * 输入方式 名称
     */
    @TableField(exist = false)
    @OpLogField(name = "输入方式名称")
    private String inputModeName;

    /**
     * 可选值 （输入方式为下拉选 多个逗号隔开）
     */
    @TableField(value = "optional_value")
    @OpLogField(name = "可选值")
    private String optionalValue;

    /**
     * 计算方法
     */
    @TableField(value = "computing_method")
    @OpLogField(name = "计算方法")
    private String computingMethod;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 排序
     */
    @TableField(value = "sort")
    @OpLogField(name = "排序")
    private Integer sort;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
