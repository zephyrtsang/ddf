package com.yelink.dfs.entity.target.record;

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
 * @author zhuangweiqin
 * @Date 2021-07-16 11:14
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sterilization_limit_setting")
public class SterilizationLimitSettingEntity extends Model<SterilizationLimitSettingEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标中文名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 批次
     */
    @TableField(value = "batch")
    private String batch;

    /**
     * 参考值
     */
    @TableField(value = "reference")
    private Double reference;

    /**
     * 上限
     */
    @TableField(value = "upper")
    private Double upper;

    /**
     * 下限
     */
    @TableField(value = "lower")
    private Double lower;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
