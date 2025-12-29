package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordWorkOrderStateEntity;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * RecordWorkOrderStateMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-16 20:39
 */
@Repository
public interface RecordWorkOrderStateMapper extends BaseMapper<RecordWorkOrderStateEntity> {

    /**
     * 查询时间段内工作的工单
     *
     * @param code
     * @param startDate
     * @param endDate
     * @return
     */
    //List<String> selectWorkingOrderList(int code, String startDate, String endDate);

    /**
     * 插入状态实时表
     *
     * @param number
     * @param state
     * @param time
     */
    //void insertConstantRecord(String number, Integer state, Date time);
}
