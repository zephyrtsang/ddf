package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 告警实体类
 * @author: zengfu
 * @create: 2020-06-17 11:29
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryDTO {


    /**
     * 日期
     */
    private String date;
    /**
     * 火灾
     */
    private String fireCount;
    /**
     * 告警
     */
    private String alarmCount;
    /**
     * 故障
     */
    private String faultCount;
    /**
     * 离线
     */
    private String offlineCount;
    /**
     * 测试
     */
    private String testCount;
    /**
     * 红外告警
     */
    private String infraredCount;


}

