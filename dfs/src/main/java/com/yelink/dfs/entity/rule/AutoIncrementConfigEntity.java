package com.yelink.dfs.entity.rule;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 自增序号配置实体
 */
@Data
@Accessors(chain = true)
@TableName("dfs_rule_auto_increment_config")
public class AutoIncrementConfigEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 允许的规则类型列表，逗号分隔
     */
    private String allowRuleTypes;

    /**
     * 归一时需要的其他组成信息编码，逗号分隔
     */
    private String needOtherRuleCodes;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}