package com.yelink.dfs.entity.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 任务总览统计DTO
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskOverviewCountDTO {

    /**
     * 总任务数
     */
    private Integer total;

    /**
     * 进行中的任务数
     */
    private Long progressCount;

    /**
     * 已完成的任务数
     */
    private Long completeCount;

}
