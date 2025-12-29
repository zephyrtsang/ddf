package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.target.TargetAlarmRuleTypeEnum;
import com.yelink.dfs.constant.target.TargetAlarmTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 指标告警配置表
 * @author shiqidi
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_alarm")
public class TargetAlarmEntity extends Model<TargetAlarmEntity> {


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标模型名称
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 告警定义
     */
    @TableField(value = "alarm_definition_code")
    private String alarmDefinitionCode;

    /**
     * 类型枚举: SCRIPT-脚本, RULE-规则
     */
    @TableField(value = "type")
    private TargetAlarmTypeEnum type;

    /**
     * RULE类型枚举: OR-或, AND-且
     */
    @TableField(value = "rule_type", updateStrategy = FieldStrategy.ALWAYS)
    private TargetAlarmRuleTypeEnum ruleType;


    /**
     * js脚本内容
     * 形式如: function transform(data) { return true}
     * 入参必须为object - 对应指标库表的某一条数据, 返回值为boolean
     */
    @TableField(value = "script", updateStrategy = FieldStrategy.ALWAYS)
    private String script;

     /**
     * 告警相关信息
     */
    @TableField(value = "alarm_details", updateStrategy = FieldStrategy.ALWAYS)
    private String alarmDetails;



}
