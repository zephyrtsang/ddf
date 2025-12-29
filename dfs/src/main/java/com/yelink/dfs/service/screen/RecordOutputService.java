package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.RecordOutputEntity;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-21 17:39
 */
public interface RecordOutputService extends IService<RecordOutputEntity> {

    /**
     * 记录产能
     *
     * @param recordOutputEntityToInsert
     */
     void insertRecordOutPut(RecordOutputEntity recordOutputEntityToInsert);
}
