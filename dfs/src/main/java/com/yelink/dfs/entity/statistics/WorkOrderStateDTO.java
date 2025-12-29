package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/3/25 19:08
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderStateDTO {

    /**
     * 工单号
     */
    private String workOrderNumber;
    /**
     * 工单名称
     */
    private String workOrderName;
    /**
     * 进度（完成率）
     */
    private Double progress;
    /**
     * 状态
     */
    private String state;
    /**
     * 状态码
     */
    private Integer stateCode;
}
