package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.statement.dto.SaleOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByCustomerVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsBySalesmanCustomerVO;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialDailyEntity;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenSelectDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;


/**
 *
 * @author shiqidi
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsSaleOrderMaterialDailyMapper extends BaseMapper<MetricsSaleOrderMaterialDailyEntity> {


    Page<MetricsSaleOrderMaterialDailyEntity> getSaleMonthProductionProgress(Page<MetricsSaleOrderMaterialDailyEntity> page, @Param("selectDTO") WorkOrderScreenSelectDTO selectDTO);

    Page<SaleOrderTotalStatisticsByMaterialVO> listGroupMaterial(Page<SaleOrderTotalStatisticsByMaterialVO> page, @Param("params") SaleOrderTotalStatisticsSelectDTO params);

    Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> listGroupSalesmanCustomer(Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> page, @Param("params") SaleOrderTotalStatisticsSelectDTO params);

    Page<SaleOrderTotalStatisticsByCustomerVO> listGroupCustomer(Page<SaleOrderTotalStatisticsByCustomerVO> page, @Param("params") SaleOrderTotalStatisticsSelectDTO params);

}
