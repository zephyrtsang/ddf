package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderSummaryMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderSummaryMonthlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderSummaryMonthlySelectDTO;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsProductOrderSummaryMonthlyService extends IService<MetricsProductOrderSummaryMonthlyEntity> {


    /**
     * 根据月份保存或跟新
     * @param result 结果
     */
    void saveOrUpdateByMonth(MetricsProductOrderSummaryMonthlyEntity result);

    /**
     * pageList
     *
     * @param selectDTO
     * @return
     */
    Page<MetricsProductOrderSummaryMonthlyEntity> pageList(MetricsProductOrderSummaryMonthlySelectDTO selectDTO);


    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    List<MetricsProductOrderSummaryMonthlyExportDTO> convertToExportDTO(List<MetricsProductOrderSummaryMonthlyEntity> records);
}
