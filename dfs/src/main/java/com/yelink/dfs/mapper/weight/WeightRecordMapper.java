package com.yelink.dfs.mapper.weight;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.controller.weight.dto.WeightRecordPageDto;
import com.yelink.dfs.entity.weight.WeightRecordEntity;
import com.yelink.dfs.entity.weight.WeightRecordExtendEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @description: 称重记录
 * @author: shuang
 * @time: 2022/7/14
 */
public interface WeightRecordMapper extends BaseMapper<WeightRecordEntity> {


    /**
     * 分页查询称重记录和关联的工单列表
     *
     * @param page
     * @param weightRecordPageDto
     * @return
     */
    Page<WeightRecordExtendEntity> pageBy(Page<WeightRecordExtendEntity> page, @Param("weightRecordPageDto") WeightRecordPageDto weightRecordPageDto);

}
