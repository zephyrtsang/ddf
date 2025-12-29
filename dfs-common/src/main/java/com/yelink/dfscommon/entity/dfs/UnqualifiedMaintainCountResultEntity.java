package com.yelink.dfscommon.entity.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 初次不良和待维修数量结果返回
 * @author: shuang
 * @time: 2023/3/15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UnqualifiedMaintainCountResultEntity {

    /**
     * 初次不良数量
     */
    private Double firstUnqualifiedCount;

    /**
     * 待维修数量
     */
    private Double toMaintainCount;

    /**
     * 待维修不良项
     */
    private Double toMaintainDefectCount;
}
