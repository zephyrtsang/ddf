package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.CombineTargetRecordEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-01 15:10
 */
public interface CombineTargetRecordService extends IService<CombineTargetRecordEntity> {


    /**
     * 查询组合指标的历史记录
     *
     * @param entity
     * @return
     */
    Page<CombineTargetRecordEntity> getCombineHistory(CombineTargetRecordEntity entity);

}
