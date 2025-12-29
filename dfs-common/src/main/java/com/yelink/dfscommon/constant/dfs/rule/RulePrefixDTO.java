package com.yelink.dfs.constant.rule;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Map;

/**
 * @Description: 编码规则(新)
 * @Author: sq
 * @Date: 2021/10/10
 */
@Data
@ToString
@Builder
public class RulePrefixDTO {
    /**
     * 编码类型
     */
    private String type;
    /**
     * 编码
     */
    private String code;
    /**
     * 扩展字段
     */
    private List<Map<String, String>> ruleExtendList;
    /**
     * 实现方法
     */
    private String implName;
    /**
     * 允许在哪些规则类型中展示
     */
    private List<String> allowRuleTypeList;
}