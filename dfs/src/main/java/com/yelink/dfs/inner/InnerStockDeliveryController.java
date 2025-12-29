package com.yelink.dfs.inner;

import com.yelink.dfs.service.stock.StockDeliveryMaterialService;
import com.yelink.dfs.service.stock.StockDeliveryService;
import com.yelink.dfscommon.api.dfs.StockDeliveryInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author Chen
 * @description: 发货单接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerStockDeliveryController implements StockDeliveryInterface {

    private StockDeliveryService stockDeliveryService;
    private StockDeliveryMaterialService deliveryMaterialService;

    @Override
    public ResponseData getMaterialByIds(List<Integer> deliveryIds) {
        List<com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity> stockDeliveryMaterialEntities = deliveryMaterialService.lambdaQuery()
                .in(com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity::getDeliveryId, deliveryIds).list();
        return ResponseData.success(stockDeliveryMaterialEntities);
    }

    @Override
    public ResponseData getListByInventoryOrderNumbers(List<String> inventoryOrderNumbers) {
        List<com.yelink.dfs.entity.stock.StockDeliveryEntity> stockDeliveryEntityList = stockDeliveryService.lambdaQuery()
                .in(com.yelink.dfs.entity.stock.StockDeliveryEntity::getOutputOrder, inventoryOrderNumbers)
                .list();
        return ResponseData.success(stockDeliveryEntityList);
    }
}
