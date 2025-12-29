package com.yelink.dfs.open.v1.ocs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LineUnqualifiedSelectDTO {
    /**
     * TimeRangeEnum
     *
     * 周:week、月:month
     */
    private String timeRange;
    /**
     * 产线id
     */
    private String lineIds;
    /**
     * 不良类型
     */
    private String defectTypeCodes;

}

