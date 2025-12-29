package com.yelink.dfs.entity.sensor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author 叶家润
 * @date 2021/1/7 12:29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IntegratedBoardEntity {
    /**
     * 命令ID
     */
    private int commandId;
    /**
     * 消息ID
     */
    private int msgId;
    /**
     * 工位状态
     */
    private int currState;
    /**
     * 当天工作时长
     */
    private int workTimes;
    /**
     * 连续工作时长
     */
    private int continuWorkTimes;
    /**
     * 停机时长
     */
    private int downtime;
    /**
     * 产品加工时长
     */
    private int productProcessTimes;
    /**
     * 产品平均加工时间
     */
    private int averageProductProcessTimes;
    /**
     * 时间利用率
     */
    private double timeUtilization;
    /**
     * 性能利用率
     */
    private double performanceUtilization;

}
