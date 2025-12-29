package com.yelink.dfs.mapper.statistics;


import com.yelink.dfs.entity.manufacture.dto.UnqualifiedRankDTO;
import com.yelink.dfs.entity.statistics.SummaryDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description: 该模块统计接口
 * @author: shuang
 * @time: 2020/6/30
 */
public interface StatisticsMapper {


    /**
     * 按照月份和告警类型分组查询近一年告警趋势
     *
     * @param alarmCode   告警code
     * @param faultCode   故障code
     * @param offlineCode 离线code
     * @return
     */
    List<SummaryDTO> alarmTrendSummary(String alarmCode, String faultCode, String offlineCode, Date currentDate  );

    /**
     * 按月份统计全厂及时完成率
     *
     * @return
     */
    List<Map> getFinishRate(Date currentDate);

    /**
     * 按月份统计全厂oee
     *
     * @return
     */
    List<Map> getOee(Date currentDate);

    /**
     * 按月份统计全厂产量
     *
     * @return
     */
    List<Map> getOutput(Date currentDate);

    /**
     * 统计近七天及时完成率
     *
     * @return
     */
    List<Map> getFinishRateWeekly(Date currentDate);

    /**
     * 统计近七天OEE
     *
     * @return
     */
    List<Map> getOeeWeekly(Date currentDate );

    /**
     * 统计近七天产量
     *
     * @return
     */
    List<Map> getOutputWeekly(Date currentDate);

    /**
     * 获取不合格数量的原因前五条
     *
     * @param fid
     * @return
     */
    List<UnqualifiedRankDTO> getUnqualifiedRank(Integer fid);
}
