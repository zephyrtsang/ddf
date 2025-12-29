package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 订单同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.SALE_ORDER)
@Transactional(rollbackFor = Exception.class)
public class SynSaleOrderServiceImpl implements TableSynService {
    private MaterialService materialService;
    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray == null) {
            return;
        }
        List<SaleOrderEntity> list = jsonArray.toJavaList(SaleOrderEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        for (SaleOrderEntity saleOrderEntity : list) {
            if (!StringUtils.isEmpty(saleOrderEntity.getProductCode())) {
                List<SaleOrderMaterialEntity> saleOrderMaterialEntities = new ArrayList<>();
                for (String materialCode : saleOrderEntity.getProductCode().split(Constant.SEP)) {
                    MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(materialCode);
                    if(materialEntity==null){
                        continue;
                    }
                    SaleOrderMaterialEntity saleOrderMaterialEntity = new SaleOrderMaterialEntity();
                    saleOrderMaterialEntity.setMaterialCode(materialEntity.getCode());
                    saleOrderMaterialEntity.setPrice(materialEntity.getMaterialPrice());
                    saleOrderMaterialEntities.add(saleOrderMaterialEntity);
                }
                saleOrderEntity.setSaleOrderMaterials(saleOrderMaterialEntities);
            }

            //如果存在则修改，否则插入
            messagePushToKafkaService.pushNewMessage(saleOrderEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.SYN_SALE_ORDER);
        }
    }


}
