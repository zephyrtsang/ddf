package com.yelink.dfs.service.impl.stock;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity;
import com.yelink.dfs.mapper.stock.StockDeliveryMaterialMapper;
import com.yelink.dfs.service.stock.StockDeliveryMaterialService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 * 发货单物料明细业务
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
@Service
public class StockDeliveryMaterialServiceImpl extends ServiceImpl<StockDeliveryMaterialMapper, StockDeliveryMaterialEntity> implements StockDeliveryMaterialService {


    @Override
    public List<StockDeliveryMaterialEntity> listByDeliveryId(Integer deliveryId) {
        QueryWrapper<StockDeliveryMaterialEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(StockDeliveryMaterialEntity::getDeliveryId, deliveryId);
        return list(queryWrapper);
    }

    @Override
    public List<StockDeliveryMaterialEntity> getListByIdsAndCode(List<Integer> ids, String materialCode) {
        QueryWrapper<StockDeliveryMaterialEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(StockDeliveryMaterialEntity::getDeliveryId, ids).eq(StockDeliveryMaterialEntity::getMaterielCode, materialCode);
        return list(queryWrapper);
    }
}
