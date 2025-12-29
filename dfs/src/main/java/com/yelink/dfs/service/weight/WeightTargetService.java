package com.yelink.dfs.service.weight;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.controller.weight.dto.WeightTargetPageDto;
import com.yelink.dfs.entity.weight.WeightRecordEntity;
import com.yelink.dfs.entity.weight.WeightTargetEntity;
import com.yelink.dfs.entity.weight.WeightTargetExtendEntity;

/**
 * @description: 称重记录统计
 * @author: shuang
 * @time: 2022/7/14
 */
public interface WeightTargetService extends IService<WeightTargetEntity> {


    /**
     * 条件分页查询上料统计以及关联的工单信息
     * @param weightTargetPageDto
     * @return
     */
    Page<WeightTargetExtendEntity> pageBy(WeightTargetPageDto weightTargetPageDto) ;

    /**
     * 计算称重记录指标
     * @param weightRecordEntity
     */
    void calculationWeightTarget(WeightRecordEntity weightRecordEntity);

    /**
     * 查询这个工单的上料记录统计和工单信息
     *
     * @param workOrderCode workOrderCode
     * @return WeightTargetExtendEntity
     */
    WeightTargetExtendEntity workOrderTargetDetail(String workOrderCode);
}
