package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrder10minEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minDeltaDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minSelectDTO;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsWorkOrder10minService extends IService<MetricsWorkOrder10minEntity> {

    /**
     * pageList
     *
     * @param selectDTO
     * @return
     */
    Page<MetricsWorkOrder10minEntity> pageList(MetricsWorkOrder10minSelectDTO selectDTO);

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    List<MetricsWorkOrder10minExportDTO> convertToExportDTO(List<MetricsWorkOrder10minEntity> records);

    /**
     * 根据差值更新历史数据
     * @param dto 差值入参
     */
    void updateDelta(MetricsWorkOrder10minDeltaDTO dto);


    void saveOrUpdateBatchByUnique(List<MetricsWorkOrder10minEntity> results, Date recordeTime);
}
