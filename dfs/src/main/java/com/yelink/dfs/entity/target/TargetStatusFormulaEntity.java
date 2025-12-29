package com.yelink.dfs.entity.target;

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
 * @Description 指标的设备状态公式配置表
 * @author yangyang
 * @Date 2022/1/20 16:03
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_status_formula")
public class TargetStatusFormulaEntity extends Model<TargetStatusFormulaEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 状态公式id
     */
    @TableId(value = "target_status_formula_id", type = IdType.AUTO)
    private Integer targetStatusFormulaId;

    /**
     * 指标id
     */
    @TableField(value = "target_id")
    private Integer targetId;

    /**
     * 指标名称
     */
    @TableField(value = "target_name")
    private String targetName;


    /**
     * 指标对应的设备状态
     */
    @TableField(value = "target_device_status")
    private Integer targetDeviceStatus;

    /**
     * 指标对应的设备状态名称
     */
    @TableField(exist = false)
    private String targetDeviceStatusName;

    /**
     * 状态公式运算符
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 状态公式运算符名称
     */
    @TableField(exist = false)
    private String operatorName;

    /**
     * 状态公式输入值1
     */
    @TableField(value = "target_value_one")
    private String targetValueOne;

    /**
     * 状态公式输入值2
     */
    @TableField(value = "target_value_two")
    private String targetValueTwo;

    /**
     * 两个指标的关联方式
     */
    @TableField(value = "target_relation")
    private String targetRelation;

    /**
     * 两个指标的关联方式名称
     */
    @TableField(exist = false)
    private String targetRelationName;

    /**
     * 模型id
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 是否为true
     */
    @TableField(exist = false)
    private Boolean flag;

    @Override
    public Serializable pkVal() {
        return this.targetStatusFormulaId;
    }
}
