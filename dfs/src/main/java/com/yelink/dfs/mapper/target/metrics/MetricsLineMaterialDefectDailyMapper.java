package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.defect.statement.DefectStatementSelectDTO;
import com.yelink.dfs.entity.defect.vo.DefectDistributionVO;
import com.yelink.dfs.entity.target.metrics.MetricsLineMaterialDefectDailyEntity;
import org.springframework.stereotype.Repository;

/**
 *
 * @author shiqidi
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsLineMaterialDefectDailyMapper extends BaseMapper<MetricsLineMaterialDefectDailyEntity> {


    /**
     * 不良项分布
     *
     * @param selectDTO
     * @param page
     * @return
     */
    Page<DefectDistributionVO> listDefectDistribution(DefectStatementSelectDTO selectDTO, Page<Object> page);
}
