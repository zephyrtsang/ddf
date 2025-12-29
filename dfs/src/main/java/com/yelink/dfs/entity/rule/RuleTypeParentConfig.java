package com.yelink.dfs.entity.rule;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 编码规则父级类型实体类
 */
@Data
@TableName("dfs_rule_type_parent_config")
public class RuleTypeParentConfig {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 类型编码
     */
    private String type;

    /**
     * 模块名称
     */
    private String name;
}