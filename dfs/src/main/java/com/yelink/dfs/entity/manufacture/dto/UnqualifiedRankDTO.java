package com.yelink.dfs.entity.manufacture.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiong
 * @Date 2021/6/15 21:03
 */
@Data
@Builder
@AllArgsConstructor
public class UnqualifiedRankDTO {
    /**
     * 批次号
     */
    private Integer count;

    /**
     * 参考值
     */
    private String abnormalName;

}
