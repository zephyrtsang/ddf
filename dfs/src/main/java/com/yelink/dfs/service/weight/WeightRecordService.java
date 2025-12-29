package com.yelink.dfs.service.weight;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.controller.weight.dto.WeightRecordPageDto;
import com.yelink.dfs.entity.PullDownSelectorGeneralEntity;
import com.yelink.dfs.entity.weight.WeightRecordEntity;
import com.yelink.dfs.entity.weight.WeightRecordExtendEntity;

import java.util.List;

/**
 * @description: 称重记录
 * @author: shuang
 * @time: 2022/7/14
 */
public interface WeightRecordService extends IService<WeightRecordEntity> {


    /**
     * 条件分页查询上料记录以及关联的工单信息
     *
     * @param weightRecordPageDto
     * @return
     */
    Page<WeightRecordExtendEntity> pageBy(WeightRecordPageDto weightRecordPageDto);


    /**
     * 通过id查询详情信息
     *
     * @param id
     * @return
     */
    WeightRecordExtendEntity detailById(Integer id);

    /**
     * 保存称重记录，并且更新称重统计数据
     *
     * @param weightRecordEntity
     */
    void saveCalculationWeightRecordEntity(WeightRecordEntity weightRecordEntity);

    /**
     * 获取下拉称重类型选择列表
     *
     * @return
     */
    List<PullDownSelectorGeneralEntity> weightTypeList();
}
