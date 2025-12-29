package com.yelink.inner.service.impl.kafka.order;

import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.wms.InputOrOutputRelateTypeEnum;
import com.yelink.dfscommon.entity.DfsStandardMessageEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.entity.dto.WarehouseMsgResponseDTO;
import com.yelink.inner.service.OrderDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 单据回写处理类
 *
 * @author xiong
 * @Date 2021/7/6 16:25
 * 新计数器对接
 */
@Slf4j
@AllArgsConstructor
@Service("warehouse_stateChangeWriteBackService")
public class OrderWriteBackServiceImpl implements OrderDataByKafkaService {

    private WorkOrderService workOrderService;
    private WorkOrderMaterialListMaterialService workOrderMaterialListMaterialService;
    private BarCodeService barCodeService;

    @Override
    public void converterData(DfsStandardMessageEntity kafkaCommandEntity) {
        if (AmsEventTypeEnum.WAREHOUSE_WRITE_BACK_QUANTITY.getTypeCode().equals(kafkaCommandEntity.getMessageType())) {
            WarehouseMsgResponseDTO warehouseMsgDTO = JacksonUtil.convertObject(kafkaCommandEntity.getChangeAfterContent(), WarehouseMsgResponseDTO.class);
            // 仓库回写数据到生产工单
            if (warehouseMsgDTO.getInOrOutType().equals(InputOrOutputRelateTypeEnum.IN_WORK_ORDER.getTypeCode()) &&
                    warehouseMsgDTO.getRelateType().equals(InputOrOutputRelateTypeEnum.IN_WORK_ORDER.getRelateOrderType())) {
                log.info("仓库回写生产入库数到生产工单, {}", JacksonUtil.toJSONString(kafkaCommandEntity));
                WarehouseMsgResponseDTO.WarehouseMaterialDTO warehouseMaterialDTO = warehouseMsgDTO.getMaters().get(0);
                workOrderService.lambdaUpdate()
                        .eq(WorkOrderEntity::getWorkOrderNumber, warehouseMsgDTO.getRelateOrder())
                        .set(WorkOrderEntity::getInventoryQuantity, warehouseMaterialDTO.getRelateActualAmount())
                        .update();
                return;
            }
            // 仓库回写数据到 生产工单
            if (warehouseMsgDTO.getInOrOutType().equals(InputOrOutputRelateTypeEnum.IN_WORK_ORDER_REPORT.getTypeCode())) {
                log.info("仓库回写数据到生产工单, {}", JacksonUtil.toJSONString(kafkaCommandEntity));
                for (WarehouseMsgResponseDTO.WarehouseMaterialDTO mater : warehouseMsgDTO.getMaters()) {
                    workOrderService.lambdaUpdate()
                            .eq(WorkOrderEntity::getWorkOrderNumber, warehouseMsgDTO.getRelateOrder())
                            .set(WorkOrderEntity::getInventoryQuantity, mater.getRelateActualAmount())
                            .set(WorkOrderEntity::getUpdateDate, new Date())
                            .update();
                    // 仓库入库的时候必会携带批次，这个批次可能是dfs工单的，也可能是仓库自己的。因此这里不需要单独存sku的入库数
                    barCodeService.lambdaUpdate()
                            .eq(BarCodeEntity::getBarCode, mater.getBarCode())
                            .set(BarCodeEntity::getInventoryQuantity, mater.getBarCodeAmount())
                            .set(BarCodeEntity::getUpdateTime, new Date())
                            .update();
                }
                return;
            }
            // 仓库回写数据到生产工单
            if (warehouseMsgDTO.getInOrOutType().equals(InputOrOutputRelateTypeEnum.WORK_ORDER_TAKE_OUT_WORK_ORDER.getTypeCode()) &&
                    warehouseMsgDTO.getRelateType().equals(InputOrOutputRelateTypeEnum.WORK_ORDER_TAKE_OUT_WORK_ORDER.getRelateOrderType())) {
                log.info("仓库回写生产领料数到生产工单, {}", JacksonUtil.toJSONString(kafkaCommandEntity));
                WarehouseMsgResponseDTO.WarehouseMaterialDTO warehouseMaterialDTO = warehouseMsgDTO.getMaters().get(0);
                workOrderService.lambdaUpdate()
                        .eq(WorkOrderEntity::getWorkOrderNumber, warehouseMsgDTO.getRelateOrder())
                        .set(WorkOrderEntity::getPickingQuantity, warehouseMaterialDTO.getRelateActualAmount())
                        .update();
                return;
            }
            // 仓库回写生产领料数量到生产工单用料清单
            if (warehouseMsgDTO.getInOrOutType().equals(InputOrOutputRelateTypeEnum.WORK_ORDER_TAKEOUT_WORK_MATERIAL.getTypeCode()) &&
                    warehouseMsgDTO.getRelateType().equals(InputOrOutputRelateTypeEnum.WORK_ORDER_TAKEOUT_WORK_MATERIAL.getRelateOrderType())) {
                log.info("仓库回写生产领料数量到生产工单用料清单, {}", JacksonUtil.toJSONString(kafkaCommandEntity));
                for (WarehouseMsgResponseDTO.WarehouseMaterialDTO warehouseMaterialDTO : warehouseMsgDTO.getMaters()) {
                    workOrderMaterialListMaterialService.lambdaUpdate()
                            .eq(WorkOrderMaterialListMaterialEntity::getId, warehouseMaterialDTO.getRelateRowIndex())
                            .set(WorkOrderMaterialListMaterialEntity::getActualQuantity, warehouseMaterialDTO.getRelateActualAmount())
                            .update();
                }
                return;
            }
            // 仓库回写生产补料数量到生产工单用料清单
            if (warehouseMsgDTO.getInOrOutType().equals(InputOrOutputRelateTypeEnum.WORK_ORDER_SUPPLEMENT_WORK_MATERIAL.getTypeCode()) &&
                    warehouseMsgDTO.getRelateType().equals(InputOrOutputRelateTypeEnum.WORK_ORDER_SUPPLEMENT_WORK_MATERIAL.getRelateOrderType())) {
                log.info("仓库回写生产补料数量到生产工单用料清单, {}", JacksonUtil.toJSONString(kafkaCommandEntity));
                for (WarehouseMsgResponseDTO.WarehouseMaterialDTO warehouseMaterialDTO : warehouseMsgDTO.getMaters()) {
                    workOrderMaterialListMaterialService.lambdaUpdate()
                            .eq(WorkOrderMaterialListMaterialEntity::getId, warehouseMaterialDTO.getRelateRowIndex())
                            .set(WorkOrderMaterialListMaterialEntity::getTotalMaterialIssued, warehouseMaterialDTO.getRelateActualAmount())
                            .update();
                }
                return;
            }

        }
    }
}
