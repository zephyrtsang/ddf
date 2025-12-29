package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 列配置方案表
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_column_configuration_default")
public class ColumnConfigurationDefaultEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 列配置所属模块
     */
    @TableField(value = "modular_type")
    private String modularType;

    /**
     * 列配置名称
     */
    @TableField(value = "column_type")
    private String columnType;


    /**
     * 列配置列展示信息
     */
    @TableField(value = "column_information")
    private String columnInformation;

}
