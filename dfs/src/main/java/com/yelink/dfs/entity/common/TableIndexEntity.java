package com.yelink.dfs.entity.common;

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
 * @description: 表设计定义对象
 * @author: zengfu
 * @create: 2020-06-13 10:41
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_table_index_config")
public class TableIndexEntity extends Model<TableIndexEntity> {

    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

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

    /**
     * 索引名称
     */
    @TableField(value = "index_name")
    private String indexName;

    /**
     * 索引字段(多个按英文逗号分隔)
     */
    @TableField(value = "index_field")
    private String indexField;

    /**
     * 索引类型
     */
    @TableField(value = "index_type")
    private String indexType;

}
