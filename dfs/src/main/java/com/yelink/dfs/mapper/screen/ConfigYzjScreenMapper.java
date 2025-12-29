package com.yelink.dfs.mapper.screen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.screen.ConfigYzjScreenEntity;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;

import java.util.Date;
import java.util.List;

/**
 * ConfigYzjScreenMapper
 *
 * @author huangxiaocheng
 * @Date 2021-06-03 11:57
 */
public interface ConfigYzjScreenMapper extends BaseMapper<ConfigYzjScreenEntity> {
    /**
     * 根据最后一台设备，获取今年数据
     */
    List<RecordManualCollectionEntity> getFinishCountInThisYear(List<Integer> instanceIdList,Date currentDate);

    /**
     * 获取设备手动采集指标的当天数据
     *
     */
    List<RecordManualCollectionEntity> getManualCollectionOnDay(Date date, List<Integer> instanceIdList);

    /**
     * 获取父工单的当天数据
     */
    List<RecordWorkOrderDayCountEntity> getParentWorkOrderOnDay(Date date, List<String> instanceNumList);
}
