package com.yelink.dfs.mapper.defect;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.defect.DefectRecordEntity;

import java.util.List;

/**
 * DefectRecordMapper
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
public interface DefectRecordMapper extends BaseMapper<DefectRecordEntity> {
    /**
     * 获取工位近一周的闪报数据
     *
     * @param fids
     * @return
     */
    List<DefectRecordEntity> getWeekDefectRecordForFac(Integer[] fids);
}
