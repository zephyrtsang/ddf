package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 指标限制配置
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_target_limit_config")
public class TargetLimitConfigEntity extends Model<TargetLimitConfigEntity> {


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联模型
     */
    @TableField(value = "type")
    private TargetLimitTypeEnum type;

    /**
     * 未更新时长, 单位: s
     */
    @TableField(value = "last_duration_s")
    private Long lastDurationS;

    /**
     * 计算频率, 单位: s
     */
    @TableField(value = "cal_frequency_s")
    private Long calFrequencyS;

}
