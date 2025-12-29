package com.yelink.dfs.service.impl.datax;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.datax.DataxProductOrderEntity;
import com.yelink.dfs.entity.datax.DataxProductOrderMaterialEntity;
import com.yelink.dfs.entity.datax.DataxSaleOrderMaterialEntity;
import com.yelink.dfs.mapper.datax.DataxProductOrderMapper;
import com.yelink.dfs.service.datax.DataxProductOrderMaterialService;
import com.yelink.dfs.service.datax.DataxProductOrderService;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Service
@Slf4j
public class DataxProductOrderServiceImpl extends ServiceImpl<DataxProductOrderMapper, DataxProductOrderEntity> implements DataxProductOrderService {

    @Resource
    private DataxProductOrderMaterialService productOrderMaterialService;
    @Resource
    private DataxSaleOrderMaterialService saleOrderMaterialService;


    @Override
    public List<ProductOrderEntity> getNecessaryList(List<Integer> states) {
        List<DataxProductOrderEntity> productOrders = this.lambdaQuery().in(DataxProductOrderEntity::getState, states).list();
        if(CollUtil.isEmpty(productOrders)) {
            return Collections.emptyList();
        }
        List<String> productOrderNumbers = productOrders.stream().map(DataxProductOrderEntity::getProductOrderNumber).collect(Collectors.toList());
        // 生产订单物料行
        List<DataxProductOrderMaterialEntity> productOrderMaterials = productOrderMaterialService.lambdaQuery().in(DataxProductOrderMaterialEntity::getProductOrderNumber, productOrderNumbers).list();
        List<Integer> saleOrderMaterialIds = productOrderMaterials.stream().map(DataxProductOrderMaterialEntity::getRelateSaleOrderMaterialId).collect(Collectors.toList());

        // 销售订单物料行
        List<DataxSaleOrderMaterialEntity> saleOrderMaterials = CollUtil.isEmpty(saleOrderMaterialIds) ? Collections.emptyList() : saleOrderMaterialService.listByIds(saleOrderMaterialIds);
        Map<Integer, DataxSaleOrderMaterialEntity> saleOrderIdMaterialMap = saleOrderMaterials.stream().collect(Collectors.toMap(DataxSaleOrderMaterialEntity::getId, Function.identity()));

        // 生产订单号 - 物料行的Map ，当前是一对一
        Map<String, DataxProductOrderMaterialEntity> productOrderNumberMaterialMap = productOrderMaterials.stream().collect(Collectors.toMap(DataxProductOrderMaterialEntity::getProductOrderNumber, Function.identity(), (v1, v2) -> v1));
        for (DataxProductOrderEntity productOrder : productOrders) {
            DataxProductOrderMaterialEntity productOrderMaterial = productOrderNumberMaterialMap.get(productOrder.getProductOrderNumber());
            if(productOrderMaterial != null) {
                // 销售订单带出的信息
                DataxSaleOrderMaterialEntity saleOrderMaterial = saleOrderIdMaterialMap.get(productOrderMaterial.getRelateSaleOrderMaterialId());
                if (saleOrderMaterial != null) {
                    productOrderMaterial.setRequireGoodsDate(saleOrderMaterial.getRequireGoodsDate());
                    productOrderMaterial.setDeliveryDate(saleOrderMaterial.getDeliveryDate());
                }
                productOrder.setProductOrderMaterial(productOrderMaterial);
            }
        }
        return JacksonUtil.convertArray(productOrders, ProductOrderEntity.class);
    }
}
