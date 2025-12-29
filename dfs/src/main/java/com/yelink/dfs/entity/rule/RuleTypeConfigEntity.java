package com.yelink.dfs.entity.rule;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 编码规则类型配置实体
 */
@Data
@Accessors(chain = true)
@TableName("dfs_rule_type_config")
public class RuleTypeConfigEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 类型编码
     */
    private String type;

    /**
     * 模块名称
     */
    private String moduleName;

    /**
     * 父级类型编码
     */
    private String parentTypeCode;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private String remark;

    /**
     * `类型编码`字段
     * 1、用于判断编码规则是否加1使用
     * 2、用来解释历史类型编码type所代表的含义
     */
    private String typeCode;
}