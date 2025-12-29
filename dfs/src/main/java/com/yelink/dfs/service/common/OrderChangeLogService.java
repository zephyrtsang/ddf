package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.OrderChangeLogEntity;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;


/**
 * Service
 *
 * @author Chensn
 * @Date 2022-07-07 16:23
 */
public interface OrderChangeLogService extends IService<OrderChangeLogEntity> {


    /**
     * 生成单据操作记录
     *
     * @param oldValue
     * @param newValue
     * @return
     */
    boolean saveOrderChangeLog(OperationLogEntity logEntity, Object oldValue, Object newValue, Object proceed);

    /**
     * 操作历史列表
     *
     * @param orderNum 单据编号
     * @param title
     * @param module
     * @param current
     * @param size
     * @return
     */
    Page<OrderChangeLogEntity> changeLogList(String orderNum, String title, String module, Integer current, Integer size);

    /**
     * 产线报工日志记录
     *
     * @param logEntity
     * @param proceed
     */
    void saveLineReportLog(OperationLogEntity logEntity, Object proceed);

    /**
     * 工单状态变更日志记录
     * @param logEntity
     * @param proceed
     */
    void saveOrderStateChangeLog(OperationLogEntity logEntity, Object proceed);

}
