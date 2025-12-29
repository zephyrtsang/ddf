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
 * @Description: zengzhengfu
 * @Author: zengzhengfu
 * @Date: 2025/4/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_counter_target_config")
public class CounterTargetConfigEntity extends Model<CounterTargetConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联指标
     */
    @TableField(value = "relate_target_name")
    private String relateTargetName;

    /**
     * 模型id
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * targetModelId
     */
    @TableField(value = "target_model_id")
    private Integer targetModelId;

    /**
     * 计数对象
     */
    @TableField(value = "count_object")
    private String countObject;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
