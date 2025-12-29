package com.yelink.dfs.service.stock;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
public interface DeliveryApplicationMaterialService extends IService<DeliveryApplicationMaterialEntity> {

    List<DeliveryApplicationMaterialEntity> getMaterialsByCodes(List<String> singletonList);
}
