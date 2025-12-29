package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * RecordDeviceRunMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
@Repository
public interface RecordDeviceRunMapper extends BaseMapper<RecordDeviceRunEntity> {

    /**
     * 获取某个设备的某但时间的运行记录
     *
     * @param deviceId
     * @param currentDate
     * @return
     */
    List<RecordDeviceRunEntity> getRunningState(Integer deviceId, Date currentDate);

}
