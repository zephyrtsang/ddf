package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * RecordDevicePauseMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
@Repository
public interface RecordDevicePauseMapper extends BaseMapper<RecordDevicePauseEntity> {

    /**
     * 获取当天暂停时长记录
     *
     * @param deviceId
     * @return
     */
    List<RecordDevicePauseEntity> getPauseState(Integer deviceId, Date currentDate );

}
