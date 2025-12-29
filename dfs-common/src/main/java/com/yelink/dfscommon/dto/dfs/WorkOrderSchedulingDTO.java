package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description: 工单排程修改工单信息
 * @Author: zengzhengfu
 * @Date: 2022/11/18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSchedulingDTO {

    /**
     * 工单
     */
    private String workOrderNumber;

    /**
     * 排程顺序
     */
    private Integer schedulingSequence;

    /**
     * 排程数量
     */
    private Double schedulingCount;

    /**
     * 开始时间
     */
    private Date startDate;

    /**
     * 截止时间
     */
    private Date endDate;
}
