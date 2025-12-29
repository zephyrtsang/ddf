package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseReceiptBatchUpdateDTO;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptMaterialEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 收货明细表同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.PURCHASE_RECEIPT_MATERIAL)
public class SynPurchaseReceiptMateriaServiceImpl implements TableSynService {

    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<PurchaseReceiptMaterialEntity> list = jsonArray.toJavaList(PurchaseReceiptMaterialEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        PurchaseReceiptBatchUpdateDTO build = PurchaseReceiptBatchUpdateDTO.builder().purchaseRequestMaterialEntities(list).batchSize(10).build();
        messagePushToKafkaService.pushNewMessage(build, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.BATCH_UPDATE_PURCHASE_RECEIPT_MATERIAL);

    }
}
