package com.yelink.dfs.service.stock;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.stock.StockDeliveryEntity;
import com.yelink.dfs.entity.stock.dto.StockDeliveryDTO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
public interface StockDeliveryService extends IService<StockDeliveryEntity> {

    /**
     * 查询所有发货记录
     *
     * @param stockDeliveryDTO
     * @return
     */
    Page<StockDeliveryEntity> getList(StockDeliveryDTO stockDeliveryDTO);

    /**
     * 查询所有发货记录
     *
     * @param stockDeliveryDTO
     * @return
     */
    Page<StockDeliveryEntity> getSimpleList(StockDeliveryDTO stockDeliveryDTO);

    /**
     * 创建出货单
     *
     * @param entity
     */
    void createSendOrder(StockDeliveryEntity entity);

    /**
     * 新增生效出货单
     *
     * @param entity
     */
    void createReleasedSendOrder(StockDeliveryEntity entity);

    /**
     * 修改发货单
     *
     * @param entity
     */
    void checkStateBeforeUpdate(StockDeliveryEntity entity);

    /**
     * 删除发货单
     *
     * @param deliveryId
     * @return
     */
    StockDeliveryEntity deleteSendOrder(Integer deliveryId);

    /**
     * 查询发货单详情
     *
     * @param deliveryId
     * @return
     */
    StockDeliveryEntity getSendOrderDetail(Integer deliveryId);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);
    /**
     * 发货管理批量编辑
     */
    Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username);
}
