package com.yelink.dfs.service.impl.receipt;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.receipt.ReceiptProjectContractEntity;
import com.yelink.dfs.mapper.receipt.ReceiptProjectContractMapper;
import com.yelink.dfs.open.v1.receipt.dto.ReceiptProjectContractDTO;
import com.yelink.dfs.service.receipt.ReceiptProjectContractService;
import com.yelink.dfscommon.api.pms.ProjectTaskOrderInterface;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelect2DTO;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelectDTO;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @author ：wuzhipan
 * @date ：Created in 2023/10/11 13:52
 * @description：project define
 * @modified By：
 * @version: 1.0$
 */
@Service
@Slf4j
public class ReceiptProjectContractServiceImpl extends ServiceImpl<ReceiptProjectContractMapper, ReceiptProjectContractEntity> implements ReceiptProjectContractService {

    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private ProjectTaskOrderInterface projectTaskOrderInterface;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean saveRPC(ReceiptProjectContractEntity entity) {
        // 发布kafka消息
        //messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, PmsEventTypeEnum.UPSERT_ORDER_RELATION);
        return true;
    }

    @Override
    public List<ReceiptProjectContractEntity> openList(ReceiptProjectContractDTO params) {

        LambdaQueryWrapper<ReceiptProjectContractEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotEmpty(params.getProjectDefineId()), ReceiptProjectContractEntity::getProjectDefineId, params.getProjectDefineId());
        return list(wrapper);
    }

    @Override
    public void delete(String type, String relationNumber) {
        ReceiptProjectContractEntity entity = ReceiptProjectContractEntity.builder()
                .type(type)
                .relationNumber(relationNumber)
                .build();
        // 发布kafka消息
        //messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, PmsEventTypeEnum.DELETE_ORDER_RELATION);
    }

    @Override
    @CircuitBreaker(name = "pms-service", fallbackMethod = "getListByOrderFallback")
    public List<ReceiptProjectContractEntity> getListByOrder(ProjectOrderSelectDTO dto) {
        return JacksonUtil.getResponseArray(projectTaskOrderInterface.getListByOrder(dto), ReceiptProjectContractEntity.class);
    }

    /**
     * getListByOrder的降级方法
     */
    public List<ReceiptProjectContractEntity> getListByOrderFallback(ProjectOrderSelectDTO dto, Exception ex) {
        log.warn("PMS服务熔断降级，原因: {}，返回空列表", ex.getMessage());
        return Collections.emptyList();
    }

    @Override
    @CircuitBreaker(name = "pms-service", fallbackMethod = "getListByProjectFallback")
    public List<String> getListByProject(ProjectOrderSelect2DTO dto) {
        return JacksonUtil.getResponseArray(projectTaskOrderInterface.getListByProject(dto), String.class);
    }

    /**
     * getListByProject 的降级方法
     */
    public List<String> getListByProjectFallback(ProjectOrderSelect2DTO dto, Exception ex) {
        log.warn("PMS服务熔断降级，原因: {}，返回空列表", ex.getMessage());
        return Collections.emptyList();
    }

}
