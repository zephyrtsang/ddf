package com.yelink.inner.listen.manager.impl;


import com.yelink.dfs.constant.ValueChainKafkaMessageConstants;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.service.stock.DeliveryApplicationService;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.inner.listen.manager.ApproveMessageService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author shiqidi
 */
@Slf4j
@Service(ValueChainKafkaMessageConstants.DELIVERY_APPLICATION_MSG_SERVICE)
public class DeliveryApplicationMsgServiceImpl implements  ApproveMessageService {


    @Resource
    private DeliveryApplicationService deliveryApplicationService;


    @Override
    @Async
    public void dealApprove(ApproveRecordEntity recordEntity) {
        // 生效审批
        if (ApproveModuleEnum.DELIVERY_APPLICATION.getReleasedCode().equals(recordEntity.getFullPathCode())) {
            DeliveryApplicationEntity entity = deliveryApplicationService.lambdaQuery()
                    .eq(DeliveryApplicationEntity::getApplicationNum, recordEntity.getOrderNumber())
                    .one();
            if (entity == null) {
                log.error("未找到对应的销售出货单，单号：{}", recordEntity.getOrderNumber());
                return;
            }
            if (!WorkOrderStateEnum.CREATED.getCode().equals(entity.getState()) || ApprovalStatusEnum.TO_BE_APPROVAL.getCode() != entity.getApprovalStatus()) {
                log.error("销售出货单审批错误，不是创建待审批，单号：{}，状态：{}，审批状态：{}", entity.getApplicationNum(),
                        WorkOrderStateEnum.getNameByCode(entity.getState()), ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
                return;
            }
            Integer approvalStatus = recordEntity.getApprovalStatus();
            // 已通过
            boolean toApproved = ApprovalStatusEnum.APPROVED.getWechatCode().equals(approvalStatus);
            // 已驳回
            boolean toReject = ApprovalStatusEnum.REJECTED.getWechatCode().equals(approvalStatus);
            if (toApproved || toReject) {
                entity.setApprovalStatus(ApprovalStatusEnum.getCodeByWechatCode(approvalStatus));
                entity.setApprovalSuggestion(recordEntity.getApprovalSuggestion());
                entity.setActualApprover(recordEntity.getApprover());
                entity.setApprovalTime(recordEntity.getApprovalTime());
                // 单据审批更新
                deliveryApplicationService.orderApprove(entity, toApproved);
            }
        }
    }
}
