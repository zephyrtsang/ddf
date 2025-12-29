package com.yelink.dfscommon.dto.ams.purchase;

import com.yelink.dfscommon.entity.ams.PurchaseReceiptEntity;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptMaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 采购收货单批量更新dto
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseReceiptBatchUpdateDTO {
    /**
     * 采购收货单
     */
    private List<PurchaseReceiptEntity> purchaseReceiptEntities;

    /**
     * 采购收货物料
     */
    private List<PurchaseReceiptMaterialEntity> purchaseRequestMaterialEntities;

    /**
     * 批量更新的条数
     */
    private Integer batchSize;

}
