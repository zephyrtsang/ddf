package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.order.OrderStateEnum;
import com.yelink.dfs.entity.order.dto.TransferDirectDto;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfscommon.api.dfs.OpenApiInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.ams.OrderShipmentStatusEnum;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.ams.order.SaleOrderBatchUpdateDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author Huangxiaochneg
 * @description: 直接调拨单同步逻辑, 刷新出货数量
 * @time 2021/11/18 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.TRANSFER_DIRECT)
public class SynTransferDirectServiceImpl implements TableSynService {
    private MessagePushToKafkaService messagePushToKafkaService;
    private ExtSaleOrderInterface extSaleOrderInterface;
    private OpenApiInterface openApiInterface;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<TransferDirectDto> list = jsonArray.toJavaList(TransferDirectDto.class);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //找到对应的order并更新发货数量和发货状态
        Map<String, List<TransferDirectDto>> map = list.stream().collect(Collectors.groupingBy(TransferDirectDto::getSaleOrderCode, Collectors.toList()));
        for (String key : map.keySet()) {
            SaleOrderEntity orderEntity = extSaleOrderInterface.selectSaleOrderByNumber(SaleOrderDetailDTO.builder().saleOrderNumber(key).build());
            if (Objects.isNull(orderEntity) || OrderStateEnum.RELEASED.getCode() != orderEntity.getState()) {
                continue;
            }
            Page<SaleOrderVO> page = JacksonUtil.getResponsePage(openApiInterface.getSaleOrderPage(SaleOrderSelectOpenDTO.builder().saleOrderNumber(orderEntity.getSaleOrderNumber()).showType(ShowTypeEnum.MATERIAL.getType()).build()), SaleOrderVO.class);
            if (CollectionUtils.isEmpty(page.getRecords())) {
                continue;
            }

            List<SaleOrderMaterialEntity> batchUpdates = new ArrayList<>();
            List<TransferDirectDto> transferDirectDtoList = map.get(key);
            for (SaleOrderVO saleOrderVO : page.getRecords()) {
                SaleOrderMaterialEntity saleOrderMaterial = saleOrderVO.getSaleOrderMaterial();
                double count = transferDirectDtoList.stream()
                        .filter(o -> o.getCustomerOrderNumber().equals(saleOrderMaterial.getCustomerOrderNumber()) && o.getProductCode().equals(saleOrderMaterial.getMaterialCode()))
                        .mapToDouble(TransferDirectDto::getCount).sum();
                int tempShipmentStatus;
                if (count >= saleOrderMaterial.getSalesQuantity()) {
                    // 已发货
                    tempShipmentStatus = OrderShipmentStatusEnum.SHIPPED.getCode();
                } else if (count > 0) {
                    // 部分发货
                    tempShipmentStatus = OrderShipmentStatusEnum.PART_SHIPPED.getCode();
                } else {
                    // 未发货
                    tempShipmentStatus = OrderShipmentStatusEnum.NOT_SHIPPED.getCode();
                }
                batchUpdates.add(SaleOrderMaterialEntity.builder()
                        .id(saleOrderMaterial.getId())
                        .appliedQuantity(count)
                        .shipmentStatus(tempShipmentStatus)
                        .build());
            }
            if (!CollectionUtils.isEmpty(batchUpdates)) {
                SaleOrderBatchUpdateDTO saleOrderBatchUpdateDTO = SaleOrderBatchUpdateDTO.builder().saleOrderMaterialEntities(batchUpdates).build();
                messagePushToKafkaService.pushNewMessage(saleOrderBatchUpdateDTO, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BATCH_UPDATE_SALE_ORDER_MATERIAL);
            }
        }

    }
}
