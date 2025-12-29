package com.yelink.dfs.vo.rule;

import lombok.Data;

import java.util.List;

/**
 * 编码规则类型树形结构VO
 */
@Data
public class RuleTypeTreeVO {
    
    /**
     * 类型编码
     */
    private String type;
    
    /**
     * 模块名称
     */
    private String name;
    
    /**
     * 子节点列表
     */
    private List<RuleTypeTreeVO> children;
    
    /**
     * 是否为父节点
     */
    private Boolean isParent;

    private String remark;
} 