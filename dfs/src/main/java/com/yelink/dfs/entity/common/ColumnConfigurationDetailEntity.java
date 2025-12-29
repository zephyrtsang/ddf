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
 * @description: 列配置方案详情表
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_column_configuration_detail")
public class ColumnConfigurationDetailEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 列配置方案id
     */
    @TableField(value = "column_configuration_id")
    private Integer columnConfigurationId;


    /**
     * 列配置方案名称
     */
    @TableField(value = "configuration_name")
    private String configurationName;

    /**
     * 列配置列展示信息
     */
    @TableField(value = "column_information")
    private String columnInformation;

    /**
     * 列配置查询信息
     */
    @TableField(value = "column_search_information")
    private String columnSearchInformation;

    /**
     * 筛选信息
     */
    @TableField(value = "filter_information")
    private String filterInformation;

    /**
     * 是否使用，0不使用，1使用
     */
    @TableField(value = "is_user")
    private Integer isUser;


}
