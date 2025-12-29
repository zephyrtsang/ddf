package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordLineYieldEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * RecordLineYieldMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-12 16:34
 */
public interface RecordLineYieldMapper extends BaseMapper<RecordLineYieldEntity> {
    /**
     * 按月统计合格率
     *
     * @param lineId
     * @return
     */
    List<Map<Integer, Float>> yieldTrend(Integer lineId, Date currentDate);
}
