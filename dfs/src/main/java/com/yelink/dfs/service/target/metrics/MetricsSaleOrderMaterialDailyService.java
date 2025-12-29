package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.statement.dto.SaleOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByCustomerVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsBySalesmanCustomerVO;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialDailyEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsSaleOrderMaterialDailyService extends IService<MetricsSaleOrderMaterialDailyEntity> {

    /**
     * 通过唯一束缚 更新或新增
     * @param results 数据集
     * @param recordDate 记录时间
     */
    void saveOrUpdateBatchByUnique(List<MetricsSaleOrderMaterialDailyEntity> results, Date recordDate);



    Page<SaleOrderTotalStatisticsByMaterialVO> listSaleOrderStatisticsByMaterial(SaleOrderTotalStatisticsSelectDTO selectDTO);

    Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> listSaleOrderStatisticsBySalesmanCustomer(SaleOrderTotalStatisticsSelectDTO selectDTO);

    Page<SaleOrderTotalStatisticsByCustomerVO> listSaleOrderStatisticsByCustomer(SaleOrderTotalStatisticsSelectDTO selectDTO);
}
