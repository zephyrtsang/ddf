package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @date 2021/6/21 17:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UnqualifiedFinishDTO {
    private Double finishCount;
    private Double unqualified;
    private Double qualified;
    private String gridName;
}
