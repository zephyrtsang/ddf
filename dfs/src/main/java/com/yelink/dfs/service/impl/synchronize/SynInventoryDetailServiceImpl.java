package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.api.wms.StockInventoryDetailInterface;
import com.yelink.dfscommon.api.wms.StockWarehouseInterface;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.entity.wms.WarehouseEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 即时库存同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.INVENTORY_DETAIL)
public class SynInventoryDetailServiceImpl implements TableSynService {

    private StockInventoryDetailInterface inventoryDetailInterface;
    private StockWarehouseInterface warehouseInterface;
    private MaterialService materialService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray == null) {
            return;
        }
        List<StockInventoryDetailEntity> list = jsonArray.toJavaList(StockInventoryDetailEntity.class);
        for (StockInventoryDetailEntity stockInventoryDetailEntity : list) {
            //补全信息
            if (stockInventoryDetailEntity.getWarehouseCode() != null && stockInventoryDetailEntity.getWarehouseId() == null) {
                WarehouseEntity warehouseEntity = JacksonUtil.getResponseObject(warehouseInterface.getOne(stockInventoryDetailEntity.getWarehouseCode()), WarehouseEntity.class);
                if (warehouseEntity == null) {
                    throw new ResponseException("无" + stockInventoryDetailEntity.getWarehouseCode() + "库位信息");
                }
                stockInventoryDetailEntity.setWarehouseId(warehouseEntity.getWarehouseId());
            }
            if (stockInventoryDetailEntity.getProductCode() != null) {
                MaterialEntity materialEntity = materialService.getMaterialEntityByCode(stockInventoryDetailEntity.getProductCode());
                if (materialEntity == null) {
                    throw new ResponseException("无" + stockInventoryDetailEntity.getProductCode() + "物料信息");
                }
                com.yelink.dfscommon.entity.dfs.MaterialEntity materialEntity1 = new com.yelink.dfscommon.entity.dfs.MaterialEntity();
                BeanUtils.copyProperties(materialEntity, materialEntity1);
                stockInventoryDetailEntity.setMaterialFields(materialEntity1);
            }
            stockInventoryDetailEntity.setUpdateTime(new Date());
        }
        inventoryDetailInterface.inventorySynchronize(list);
    }
}
