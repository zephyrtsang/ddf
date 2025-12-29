package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 指标模型与表的关联表
 * @author: zengfu
 * @create: 2020-06-13 10:41
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_target_model_table_relate")
public class TargetModelTableRelatedEntity extends Model<TargetModelTableRelatedEntity> {

    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 模型id
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 数据库
     */
    @TableField(value = "table_schema")
    private String tableSchema;

    /**
     * 表名
     */
    @TableField(value = "table_name")
    private String tableName;

    public String buildTargetUniCode() {
        return this.targetName + "_" + this.modelId;
    }

}
