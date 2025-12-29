package com.yelink.dfs.mapper.weight;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.controller.weight.dto.WeightTargetPageDto;
import com.yelink.dfs.entity.weight.WeightTargetEntity;
import com.yelink.dfs.entity.weight.WeightTargetExtendEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @description: 称重记录
 * @author: shuang
 * @time: 2022/7/14
 */
public interface WeightTargetMapper extends BaseMapper<WeightTargetEntity> {


    /**
     * 条件分页查询上料统计以及关联的工单信息
     *
     * @param objectPage
     * @param weightTargetPageDto
     * @return
     */
    Page<WeightTargetExtendEntity> pageBy(Page<Object> objectPage, @Param("weightTargetPageDto") WeightTargetPageDto weightTargetPageDto);
}
