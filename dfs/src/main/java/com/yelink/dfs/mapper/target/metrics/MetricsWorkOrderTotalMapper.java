package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderTotalEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author shiqidi
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsWorkOrderTotalMapper extends BaseMapper<MetricsWorkOrderTotalEntity> {

    Page<WorkOrderTotalStatisticsByUnitMaterialVO> listGroupUnitMaterial(Page<WorkOrderTotalStatisticsByUnitMaterialVO> page, @Param("params") WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByMaterialVO> listGroupMaterial(Page<WorkOrderTotalStatisticsByMaterialVO> page, @Param("params") WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByCenterMaterialVO> listGroupCenterMaterial(Page<WorkOrderTotalStatisticsByCenterMaterialVO> page, @Param("params") WorkOrderTotalStatisticsSelectDTO params);

}
