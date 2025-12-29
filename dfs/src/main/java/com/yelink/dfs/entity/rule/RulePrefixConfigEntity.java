package com.yelink.dfs.entity.rule;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 编码规则前缀配置实体
 */
@Data
@Accessors(chain = true)
@TableName("dfs_rule_prefix_config")
public class RulePrefixConfigEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 编码
     * 注意：历史数据为数字，新数据使用有意义的字符串，如：MANUAL_INPUT, CURRENT_DATE等
     */
    private String code;

    /**
     * 名称
     */
    private String type;

    /**
     * 实现方法名
     */
    private String implName;

    /**
     * 是否输入 1：手动输入 0：不需要手动输入
     */
    private Integer input;

    /**
     * 允许的规则类型列表，逗号分隔
     */
    private String allowRuleTypes;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}