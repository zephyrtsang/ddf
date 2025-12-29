package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfs.service.stock.DeliveryApplicationExtendService;
import com.yelink.dfs.service.stock.DeliveryApplicationMaterialService;
import com.yelink.dfs.service.stock.DeliveryApplicationService;
import com.yelink.dfscommon.api.dfs.DeliveryApplicationInterface;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author huangxiaocheng
 * @description: dict接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerDeliveryApplicationController implements DeliveryApplicationInterface {

    private DeliveryApplicationService deliveryApplicationService;
    private DeliveryApplicationMaterialService deliveryApplicationMaterialService;
    private DeliveryApplicationExtendService deliveryApplicationExtendService;

    @Override
    public ResponseData getPage(DeliveryApplicationSelectDTO dto) {
        Page<DeliveryApplicationEntity> list = deliveryApplicationExtendService.getList(dto);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData detail(String orderNumber) {
        DeliveryApplicationEntity applicationEntity = deliveryApplicationService.lambdaQuery().eq(DeliveryApplicationEntity::getApplicationNum, orderNumber).one();
        if (applicationEntity == null) {
            return ResponseData.success();
        }
        // 获取关联的物料
        List<DeliveryApplicationMaterialEntity> materialEntities = deliveryApplicationMaterialService.lambdaQuery().eq(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum, orderNumber).list();
        applicationEntity.setMaterialEntities(materialEntities);
        return ResponseData.success(applicationEntity);
    }

    @Override
    public ResponseData listDeliveryApplicationBySaleOrderNumber(String saleOrderNumber) {
        List<DeliveryApplicationEntity> list = deliveryApplicationService.lambdaQuery()
                .eq(DeliveryApplicationEntity::getSaleOrderNumber, saleOrderNumber)
                .list();
        // 关联的物料
        if (!CollectionUtils.isEmpty(list)) {
            List<Integer> deliveryApplicationIds = list.stream().map(DeliveryApplicationEntity::getId).collect(Collectors.toList());
            Map<Integer, List<DeliveryApplicationMaterialEntity>> idMaterialsMap = deliveryApplicationMaterialService.lambdaQuery()
                    .in(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, deliveryApplicationIds)
                    .list()
                    .stream()
                    .collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationId));
            for (DeliveryApplicationEntity entity : list) {
                entity.setMaterialEntities(idMaterialsMap.getOrDefault(entity.getId(), new ArrayList<>()));
            }
        }
        return ResponseData.success(list);
    }
}
