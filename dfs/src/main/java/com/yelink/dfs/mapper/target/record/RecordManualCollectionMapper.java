package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * RecordManualCollectionMapper
 *
 * @author xiong
 * @Date 2021-05-21 19:08
 */
@Repository
public interface RecordManualCollectionMapper extends BaseMapper<RecordManualCollectionEntity> {

    /**
     * 查询同个批次号同一设备类型下的设备关联的所有记录
     *
     * @param batch
     * @param deviceIds
     * @return
     */
    List<RecordManualCollectionEntity> getRecordsByBatch(String batch, List<Integer> deviceIds);
}
