package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.target.ModelStatConfigItemSchemeEnum;
import com.yelink.dfs.constant.target.ModelStatConfigSchemeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 模型统计的配置
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_model_stat_config")
public class ModelStatConfigEntity extends Model<ModelStatConfigEntity> {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模型id 唯一的
     */
    @TableField(value = "model_id")
    private Integer modelId;


    /**
     *  @see ModelStatConfigSchemeEnum
     * 配置方案
     */
    @TableField(value = "scheme")
    private String scheme;

    /**
     *  @see ModelStatConfigItemSchemeEnum
     * 产出数方案
     */
    @TableField(value = "produce_scheme")
    private String produceScheme;

    /**
     * @see ModelStatConfigItemSchemeEnum
     * 不良数方案
     */
    @TableField(value = "unqualified_scheme")
    private String unqualifiedScheme;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;


}
