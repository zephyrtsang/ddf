package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.defect.statement.DefectStatementSelectDTO;
import com.yelink.dfs.entity.defect.vo.DefectDistributionVO;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDefectDailyEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface DefectStatementService {


    /**
     * 查询数据
     *
     * @param selectDTO
     * @return
     */
    Page<MetricsQualityLineMaterialDefectDailyEntity> listByType(DefectStatementSelectDTO selectDTO);

    /**
     * 质量看板-不良项分布
     *
     * @param selectDTO
     * @return
     */
    Page<DefectDistributionVO> listDefectDistribution(DefectStatementSelectDTO selectDTO);
}
