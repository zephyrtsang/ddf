package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-10-19 14:24
 */
public interface RecordLineInputOutputOrderService extends IService<RecordLineInputOutputOrderEntity> {
    /**
     * 获取当天当前产线下记录
     *
     * @param lineId
     * @param start
     * @param end
     * @return
     */
    //List<RecordLineInputOutputOrderEntity> getInputOutput(Integer lineId, List<Integer> lineIds, Date start, Date end);

    /**
     * 每分钟插入一条数据
     *
     * @param now
     * @param lineId
     * @param workOrderNumber
     * @param input
     * @param output
     */
    void insertPerMin(Date now, Integer lineId, String workOrderNumber, Double input, Double output);
}
