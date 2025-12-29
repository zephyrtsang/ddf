package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderLineDayCountDTO {

    /**
     * 产线ID
     */
    private Integer lineId;

    /**
     * 投入数
     */
    private Double input;

    /**
     * 完成数量
     */
    private Double count;

    /**
     * 不合格数量
     */
    private Double unqualified;

}
