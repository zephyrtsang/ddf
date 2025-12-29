package com.yelink.dfs.entity.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 工单任务
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderTaskDTO {

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 操作日志
     */
    private String log;

    /**
     * 报工人
     */
    private String reporter;

    /**
     * 批次创建人
     */
    private String barCodeCreateBy;

    /**
     * 流水码创建人
     */
    private String flowCodeCreateBy;

    /**
     * 关联类型
     */
    private String relateType;

    /**
     * 关联id
     */
    private String relateId;

}
