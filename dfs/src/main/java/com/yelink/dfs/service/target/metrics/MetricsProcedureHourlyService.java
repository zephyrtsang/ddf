package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsProcedureHourlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProcedureHourlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProcedureHourlySelectDTO;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsProcedureHourlyService extends IService<MetricsProcedureHourlyEntity> {

    /**
     * 通过唯一束缚 更新或新增
     * @param results 数据集
     * @param recordTime 记录时间
     */
    void saveOrUpdateBatchByUnique(List<MetricsProcedureHourlyEntity> results, Date recordTime);

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    Page<MetricsProcedureHourlyEntity> pageList(MetricsProcedureHourlySelectDTO selectDTO);

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    List<MetricsProcedureHourlyExportDTO> convertToExportDTO(List<MetricsProcedureHourlyEntity> records);
}
