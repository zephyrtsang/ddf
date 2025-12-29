package com.yelink.dfs.service.statement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.metrics.dto.StaffWorkOrderPageDTO;
import com.yelink.dfs.entity.metrics.vo.StaffWorkOrderVO;

/**
 * Service
 * @author idea
 */
public interface MetricsCenterService {

    /**
     * 人员工单指标
     * @param dto 入参
     * @return 指标
     */
    Page<StaffWorkOrderVO> staffWorkOrderPage(StaffWorkOrderPageDTO dto);
}
