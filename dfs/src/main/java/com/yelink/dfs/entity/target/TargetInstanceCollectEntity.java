package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 14:42
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_instance_collect")
public class TargetInstanceCollectEntity extends Model<TargetInstanceCollectEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "target_instance_collect_id", type = IdType.AUTO)
    private Integer targetInstanceCollectId;

    /**
     * 指标模型关联id
     */
    @NotNull(message = "未关联指标")
    @TableField(value = "target_model_id")
    private Integer targetModelId;

    /**
     * 实例个体id
     */
    @NotNull(message = "未关联实体个体")
    @TableField(value = "instance_id")
    private Integer instanceId;

    /**
     * 实例个体类型
     */
    @NotBlank(message = "未指定实例类型")
    @TableField(value = "model_id")
    private String modelId;

    /**
     * 采集器id
     */
    @TableField(value = "collect_id")
    private Integer collectId;

    /**
     * 采集器名称
     */
    @TableField(value = "collect_name")
    private String collectName;

    /**
     * 采集器编号
     */
    @TableField(value = "collect_code")
    private String collectCode;

    /**
     * 采集器类型
     */
    @TableField(value = "collect_type")
    private String collectType;

    /**
     * 绑定关系Entity，用于前后台数据传送
     */
    @TableField(exist = false)
    List<BindEntity> bindEntities;


    @Override
    public Serializable pkVal() {
        return this.targetInstanceCollectId;
    }

}
