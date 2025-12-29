package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordLineBeatEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-08 20:11
 */
public interface RecordLineBeatService extends IService<RecordLineBeatEntity> {

    List<RecordLineBeatEntity> getLineBeat(Integer lineId, String start, String end);

    /**
     * 获取最新的节拍记录
     *
     * @param lineId
     * @return
     */
    RecordLineBeatEntity getLastByLineId(Integer lineId);
}
