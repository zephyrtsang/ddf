package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderHourEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-10-19 14:24
 */
public interface RecordLineInputOutputOrderHourService extends IService<RecordLineInputOutputOrderHourEntity> {

    /**
     * 查询产线时间段内的记录
     *
     * @param lineId
     * @param lineIds
     * @param startHour
     * @param endHour
     * @return
     */
    List<RecordLineInputOutputOrderHourEntity> getInputOutput(Integer lineId, List<Integer> lineIds, Date startHour, Date endHour);
}
