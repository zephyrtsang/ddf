package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/7/1 15:24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MachineSpeedRecordEntityDTO {
    private Integer id;
    /**
     * 工单号
     */
    private String workOrderNumber;
    /**
     * 产线id
     */
    private Integer lineId;
    /**
     * 调机车速,PCS/min
     */
    private Double speed;
    /**
     * 指标采集的有该字段；通过良品数量计算没有
     */
    private Integer deviceId;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;

}
