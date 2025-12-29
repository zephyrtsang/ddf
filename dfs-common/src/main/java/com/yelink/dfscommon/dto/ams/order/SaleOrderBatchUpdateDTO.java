package com.yelink.dfscommon.dto.ams.order;

import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 销售订单批量更新dto
 *
 * @author zhuang
 * @Date 2023/2/16 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleOrderBatchUpdateDTO {
    /**
     * 采购收货单
     */
    private List<SaleOrderEntity> saleOrderEntities;

    /**
     * 采购收货物料
     */
    private List<SaleOrderMaterialEntity> saleOrderMaterialEntities;

    /**
     * 批量更新的条数
     */
    private Integer batchSize;

}
