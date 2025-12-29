package com.yelink.dfs.service.stock;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.dto.SalePushDeliveryApplicationOrderDTO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.BillVo;
import com.yelink.dfscommon.dto.dfs.OrderMaterialListDTO;
import com.yelink.dfscommon.dto.dfs.push.AbstractPushDTO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.vo.pushdown.DeliveryApplicationMaterialListVO;
import com.yelink.dfscommon.vo.pushdown.OrderMaterialListVO;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
public interface DeliveryApplicationService extends IService<DeliveryApplicationEntity> {


    /**
     * 创建销售出货单
     *
     * @param entity
     */
    void createDeliveryApplication(DeliveryApplicationEntity entity);

    /**
     * 新增生效单据
     *
     * @param entity
     */
    void createReleasedDeliveryApplication(DeliveryApplicationEntity entity);

    /**
     * 修改发货单
     *
     * @param entity
     */
    void checkStateBeforeUpdate(DeliveryApplicationEntity entity);

    /**
     * 删除销售出货单
     *
     * @param id
     * @return
     */
    DeliveryApplicationEntity deleteDeliveryApplication(Integer id);

    /**
     * 查询销售出货单详情
     *
     * @param applicationId
     * @return
     */
    DeliveryApplicationEntity getDeliveryApplicationDetail(Integer applicationId);

    /**
     * 通过单号查询销售出货单详情
     *
     * @param applicationNum
     * @return
     */
    DeliveryApplicationEntity getDetailByApplicationNum(String applicationNum);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 通过销售出货单号获取销售订单号
     *
     * @param applicationNum
     * @return
     */
    DeliveryApplicationEntity getSimpleEntityByApplicationNum(String applicationNum);

    /**
     * 新增销售出货单时，判断销售订单关联的销售出货单的数量之和(包括当前的销售出货单) > 销售订单的计划数量
     *
     * @param
     * @return
     */
    List<BillVo> judgeBeforeInsert(DeliveryApplicationEntity entity);

    /**
     * 通过销售订单号获取非取消状态的出货申请对象
     *
     * @param orderNumber
     * @return
     */
    List<DeliveryApplicationEntity> getEntityListBySaleOrder(String orderNumber);

    /**
     * 发货申请批量编辑
     */
    void batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username);

    void setNameForList(List<DeliveryApplicationEntity> records);

    /**
     * 销售订单下推出货申请单（即销售出货单）：获取下推物料行列表
     */
    List<SalePushDeliveryApplicationOrderDTO.PushMaterialListVO> getSalePushMaterialList(AbstractPushDTO pushDown);

    /**
     * 销售订单下推出货申请单（即销售出货单）：生成出货申请单
     *
     * @param pushDown 下推数据
     * @param username 操作人
     * @param code 此次下推的唯一标识
     * @param context 请求上下文（用于异步方法中记录操作日志）
     */
    void salePushDeliveryApplicationOrder(SalePushDeliveryApplicationOrderDTO.PushOrderReq pushDown, String username, String code,
                                         com.yelink.oplog.context.RequestContextHelper.RequestContext context);
    /**
     * 源单据：获取销售出货单物料行列表
     *
     * @return
     */
    List<DeliveryApplicationMaterialListVO> getPushDownMaterialList(OrderMaterialListDTO dto);


    void orderApprove(DeliveryApplicationEntity entity, boolean toApproved);

    List<DeliveryApplicationEntity> getListByCodes(List<String> orderNumberList);

    void pushToTask(boolean register, DeliveryApplicationEntity o);
}
