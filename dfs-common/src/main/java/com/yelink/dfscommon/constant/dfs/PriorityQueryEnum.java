package com.yelink.dfscommon.constant.dfs;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优先级类型枚举  -- (数据库存的是中文..)
 *
 * @author xiong
 * @Date 2021/4/25 11:31
 */
@AllArgsConstructor
@Getter
public enum PriorityQueryEnum {
    /**
     * 技能等级
     */
    NORMAL("正常", "正常"),
    FIRST("优先", "优先"),
    URGENT("加急", "加急"),
    EXTRA_URGENT("特急", "特急");

    private String code;
    
    private String name;
    
}
