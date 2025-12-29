package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordDeviceStopEntity;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * RecordDeviceStopMapper
 *
 * @author zhuangweiqin
 * @Date 2021-07-06 11:48
 */
@Repository
public interface RecordDeviceStopMapper extends BaseMapper<RecordDeviceStopEntity> {

    /**
     * 获取当天的停止记录时长
     *
     * @param deviceId
     * @return
     */
    List<RecordDeviceStopEntity> getStopState(Integer deviceId, Date currentDate);

}
