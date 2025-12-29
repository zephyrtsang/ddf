package com.yelink.inner.service.impl.kafka.order;

import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfs.service.stock.DeliveryApplicationMaterialService;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.dto.ams.order.OrderMaterialQuantityDTO;
import com.yelink.dfscommon.entity.DfsStandardMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.service.OrderDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Slf4j
@AllArgsConstructor
@Service("warehouse_deliveryApplicationWriteBackService")
public class DeliveryApplicationWriteBackServiceImpl implements OrderDataByKafkaService {

    private DeliveryApplicationMaterialService deliveryApplicationMaterialService;

    @Override
    public void converterData(DfsStandardMessageEntity kafkaCommandEntity) {
        if (AmsEventTypeEnum.BACK_DELIVERY_APPLICATION_QUANTITY.getTypeCode().equals(kafkaCommandEntity.getMessageType())) {
            log.info("刷新出库数量、退货数量到销售出货单（即出货申请单）, {}", JacksonUtil.toJSONString(kafkaCommandEntity));
            List<OrderMaterialQuantityDTO> materialQuantities = JacksonUtil.convertArray(kafkaCommandEntity.getChangeAfterContent(), OrderMaterialQuantityDTO.class);
            for (OrderMaterialQuantityDTO quantityDTO : materialQuantities) {
                deliveryApplicationMaterialService.lambdaUpdate()
                        .eq(DeliveryApplicationMaterialEntity::getId, quantityDTO.getRelateOrderMaterialId())
                        .set(Objects.nonNull(quantityDTO.getOutStockQuantity()), DeliveryApplicationMaterialEntity::getOutStockQuantity, quantityDTO.getOutStockQuantity())
                        .set(Objects.nonNull(quantityDTO.getReturnQuantity()), DeliveryApplicationMaterialEntity::getReturnInQuantity, quantityDTO.getReturnQuantity())
                        .update();
            }
        }
    }
}
