package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.target.OperatorEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 指标告警配置规则表
 * @author shiqidi
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_alarm_rule")
public class TargetAlarmRuleEntity extends Model<TargetAlarmRuleEntity> {


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标告警id
     */
    @TableField(value = "target_alarm_id")
    private Integer targetAlarmId;

    /**
     * 表字段
     */
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 操作符枚举: GT-大于, GE-大于等于, LT-小于，LE-小于等于，NE-不等于，EQ-等于
     */
    @TableField(value = "operator")
    private OperatorEnum operator;

    /**
     * 对比内容
     */
    @TableField(value = "compare_value")
    private String compareValue;


}
