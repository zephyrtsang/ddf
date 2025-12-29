package com.yelink.dfs.service.stock;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
public interface StockDeliveryMaterialService extends IService<StockDeliveryMaterialEntity> {


    /**
     * 通过发货单id获取发货单物料明细
     *
     * @param deliveryId
     * @return
     */
    List<StockDeliveryMaterialEntity> listByDeliveryId(Integer deliveryId);

    /**
     * 通过发货单id和物料编码查询对应的发货单物料明细
     *
     * @param ids
     * @param materialCode
     * @return
     */
    List<StockDeliveryMaterialEntity> getListByIdsAndCode(List<Integer> ids, String materialCode);
}
