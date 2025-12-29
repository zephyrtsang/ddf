package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yejiarun
 * @description: 调机记录
 * @time 2022/1/17 12:09
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DebugMachineRecordEntityDTO {


    /**
     * 主键id
     */
    private Integer id;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单名称
     */
    private String workOrderName;

    /**
     * 调机开始时间
     */
    private Date startTime;

    /**
     * 调机结束时间
     */
    private Date endTime;

}
