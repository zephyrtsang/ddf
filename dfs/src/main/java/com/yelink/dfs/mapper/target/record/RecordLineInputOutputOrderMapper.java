package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderEntity;
import com.yelink.dfs.entity.target.record.dto.TodayInputAndOutputDTO;

import java.util.List;

/**
 * RecordLineInputOutputOrderMapper
 *
 * @author xiong
 * @Date 2021-10-19 14:24
 */
public interface RecordLineInputOutputOrderMapper extends BaseMapper<RecordLineInputOutputOrderEntity> {
    /**
     * 求和统一工单产线的产出数
     * @param orderNumber
     * @param lineId
     * @return
     */
    Double sumOfInputs(String orderNumber, Integer lineId);

    /**
     * 求和统一工单产线的投入数
     * @param orderNumber
     * @param lineId
     * @return
     */
    Double sumOfIns(String orderNumber,Integer lineId);

    /**
     * 查询某产线当天每小时的投入数和产出数
     * @param lineId
     * @return
     */
    List<TodayInputAndOutputDTO> getTodayInputAndOutput(Integer lineId);
}
