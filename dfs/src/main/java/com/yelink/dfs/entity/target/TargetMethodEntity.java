package com.yelink.dfs.entity.target;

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
 * @author zengzhengfu
 * @Date 2021-03-17 16:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_method")
public class TargetMethodEntity extends Model<TargetMethodEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 指标方法表主键
     */
    @TableId(value = "target_method_id", type = IdType.AUTO)
    private Integer targetMethodId;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 模型类型
     */
    @TableField(value = "model_type")
    private String modelType;

    /**
     * 方法名
     */
    @TableField(value = "method_name")
    private String methodName;

    /**
     * 方法中文名
     */
    @TableField(value = "method_cname")
    private String methodCname;

    /**
     * 是否需要设置频率   0-不用设置频率   1-需要设置频率
     */
    @TableField(value = "has_frequency")
    private Boolean hasFrequency;

    /**
     * 采集器是否单选：0，多选：1
     */
    @TableField(value = "multiple_choice")
    private Integer multipleChoice;


    @Override
    public Serializable pkVal() {
        return this.targetMethodId;
    }

}
