package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsValuationCalEntity;
import com.yelink.dfs.entity.valuation.ValuationConfigEntity;
import com.yelink.dfs.entity.valuation.dto.ValuationCalReportSelectDTO;
import com.yelink.dfs.entity.valuation.vo.ValuationReportUserVO;
import com.yelink.dfs.entity.valuation.vo.ValuationReportWorkCenterVO;
import org.apache.ibatis.annotations.Param;


/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface MetricsValuationCalMapper extends BaseMapper<MetricsValuationCalEntity> {

    /**
     * 报表分页： 人员维度
     * @param page 分页入参
     * @param dto 查询入参
     * @return  分页列表
     */
    Page<ValuationReportUserVO> reportUserPage(Page<ValuationReportUserVO> page, @Param("dto") ValuationCalReportSelectDTO dto);

    /**
     * 报表分页： 工作中心维度
     * @param page 分页入参
     * @param dto 查询入参
     * @return  分页列表
     */
    Page<ValuationReportWorkCenterVO> reportWorkCenterPage(Page<ValuationReportWorkCenterVO> page, @Param("dto") ValuationCalReportSelectDTO dto);

    Page<MetricsValuationCalEntity> pageV2(String sql, Page<Object> page);
}
