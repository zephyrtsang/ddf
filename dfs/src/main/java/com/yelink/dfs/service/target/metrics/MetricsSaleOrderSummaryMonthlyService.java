package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderSummaryMonthlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderSummaryMonthlySelectDTO;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsSaleOrderSummaryMonthlyService extends IService<MetricsSaleOrderSummaryMonthlyEntity> {


    /**
     * 通过唯一束缚 更新或新增
     * @param results 数据
     */
    void saveOrUpdateBatchByUnique(List<MetricsSaleOrderSummaryMonthlyEntity> results);

    /**
     * pageList
     *
     * @param selectDTO
     * @return
     */
    Page<MetricsSaleOrderSummaryMonthlyEntity> pageList(MetricsSaleOrderSummaryMonthlySelectDTO selectDTO);

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    List<MetricsSaleOrderSummaryMonthlyExportDTO> convertToExportDTO(List<MetricsSaleOrderSummaryMonthlyEntity> records);
}
