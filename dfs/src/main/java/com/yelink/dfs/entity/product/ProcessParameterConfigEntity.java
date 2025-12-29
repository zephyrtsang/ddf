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
    private Integer craftId;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    @OpLogField(name = "工艺工序id", isKey = true)
    private Integer craftProcedureId;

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
     * 参数值
     */
    @TableField(value = "parameter_value")
    @OpLogField(name = "参数值")
    private String parameterValue;

    /**
     * 参考值上限
     */
    @TableField(value = "reference_upper")
    @OpLogField(name = "参考值上限")
    private Double referenceUpper;

    /**
     * 参考值下限
     */
    @TableField(value = "reference_lower")
    @OpLogField(name = "参考值下限")
    private Double referenceLower;

    /**
     * 设备模型id
     */
    @TableField(value = "device_model_id")
    private Integer deviceModelId;
    @TableField(exist = false)
    @OpLogField(name = "设备模型名称")
    private String deviceModelName;

    /**
     * 单位
     */
    @TableField(value = "unit")
    @OpLogField(name = "单位")
    private String unit;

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
