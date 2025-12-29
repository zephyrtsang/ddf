package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:返回生成规则实体类
 * @Author: SQ
 * @Date: 2022/4/21 12:07
 * @Version:1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NumberRuleCodeDTO {
    /**
     * 类型 2：不显示 1：手输 0：系统
     */
    private Integer type;
    /**
     * 编码
     */
    private Integer code;
    /**
     * 名称
     */
    private String name;

    /**
     * 规则
     */
    private String rule;
    /**
     * 值
     */
    private String value;
    /**
     * 自增序列的值
     */
    private Integer seq;

}
