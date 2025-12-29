package com.yelink.dfs.service.target.record;

import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.entity.target.record.RecordYzjSpecialTargetEntity;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 计算各个模块的特殊指标
 * @time 2021/7/5 10:25
 */
public interface ModelSpecialService {

    /**
     * 处理特殊指标
     *
     * @param recordYzjSpecialTargetEntity 公共实体，set指标名和值插入
     * @param manualCollectionEntities     同一批次记录
     */
    void deal(RecordYzjSpecialTargetEntity recordYzjSpecialTargetEntity, List<RecordManualCollectionEntity> manualCollectionEntities);
}
