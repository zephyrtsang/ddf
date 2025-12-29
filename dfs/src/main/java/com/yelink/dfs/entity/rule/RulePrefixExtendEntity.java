package com.yelink.dfs.entity.rule;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 编码规则扩展配置实体
 */
@Data
@Accessors(chain = true)
@TableName("dfs_rule_prefix_extend")
public class RulePrefixExtendEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的前缀编码
     * 注意：历史数据为数字，新数据使用有意义的字符串，如：MANUAL_INPUT, CURRENT_DATE等
     */
    private String prefixCode;

    /**
     * 模式
     */
    private String pattern;

    /**
     * 值
     */
    private String value;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}