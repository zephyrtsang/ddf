package com.yelink.dfs.service.impl.order;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.vo.WorkOrderBatchEditVO;
import com.yelink.dfs.filter.search.impl.WorkOrderSearchHandler;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.OrderStateVerificationService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.entity.dfs.dto.OrderSelectReq;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 订单状态验证服务实现
 * 
 * @author system
 * @date 2025/8/28
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStateVerificationServiceImpl implements OrderStateVerificationService {

    private final WorkOrderSearchHandler workOrderSearchHandler;

    @Override
    public List<WorkOrderBatchEditVO> orderStatesVerify(OrderSelectReq dto) {
        dto.setSize(1000000);
//        dto.setSize(1000);
        return handleOrderTypeVerification(dto);
    }
    
    /**
     * 处理订单类型的验证
     */
    private List<WorkOrderBatchEditVO> handleOrderTypeVerification(OrderSelectReq dto) {
        // 改方法仅需要查询工单最基础的信息
        dto.setQueryAddition(List.of("onlySimpleWorkOrderData"));
        WebPageResult<WorkOrderDetailVO> result = workOrderSearchHandler.webSearchRead(dto);
        List<WorkOrderDetailVO> orders = result.getRecords();
        
        validateSameState(orders.stream().map(WorkOrderDetailVO::getState));

        return orders.stream().map(o -> WorkOrderBatchEditVO.builder()
                .workOrderId(o.getWorkOrderId())
                .workOrderNumber(o.getWorkOrderNumber())
                .workCenterType(o.getWorkCenterType())
                .workCenterId(o.getWorkCenterId())
                .build()).collect(Collectors.toList());
    }

    /**
     * 验证所有状态是否相同
     */
    private void validateSameState(Stream<Integer> stateStream) {
        List<Integer> distinctStates = stateStream.distinct().toList();
        if (distinctStates.size() != 1) {
            throw new ResponseException(RespCodeEnum.MUST_BE_IN_THE_SAME_STATE_TO_MODIFY);
        }
    }
}
