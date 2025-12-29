package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.target.TargetThresholdTriggerTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-05-24 12:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_threshold")
public class TargetThresholdEntity extends Model<TargetThresholdEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模型ID
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 模型类型
     */
    @TableField(value = "model_type")
    private String modelType;

    /**
     * 指标模型ID
     */
    @TableField(value = "target_model_id")
    private Integer targetModelId;

    /**
     * 指标名称
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 阈值上限
     */
    @TableField(value = "upper_limit")
    private Double upperLimit;

    /**
     * 阈值下限
     */
    @TableField(value = "lower_limit")
    private Double lowerLimit;

    /**
     * 参考值
     */
    @TableField(value = "reference_value")
    private Double referenceValue;

    /**
     * 实例ID
     */
    @TableField(value = "instance_id")
    private Integer instanceId;

    /**
     * 是否按实例设置（0-否 1-是）
     */
    @TableField(value = "is_instance_setting")
    private Integer isInstanceSetting;

    /**
     * 告警定义id
     */
    @TableField(value = "alarm_definition_code")
    private String alarmDefinitionCode;

    /**
     * 触发类型
     */
    @TableField(value = "trigger_type")
    private TargetThresholdTriggerTypeEnum triggerType;

    /**
     * 附加接口地址
     */
    @TableField(value = "extra_interface_url")
    private String extraInterfaceUrl;

    @TableField(value = "remark")
    private String remark;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
