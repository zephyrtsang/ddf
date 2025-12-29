package com.yelink.dfs.service.order;

import com.yelink.dfs.entity.order.vo.WorkOrderFlowCardVO;

import java.io.File;

public interface WorkOrderExportService {

    /**
     * 生产流水卡
     *
     * @param flowCardVO
     */
    File exportFlowCart(WorkOrderFlowCardVO flowCardVO);
}
