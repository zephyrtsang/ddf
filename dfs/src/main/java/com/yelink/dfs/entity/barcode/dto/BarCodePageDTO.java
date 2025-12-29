package com.yelink.dfs.entity.barcode.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodePageDTO {


    /**
     * 当前库存
     */
    private Double currentInventory;

    /**
     * 出库数量
     */
    private Double outboundQuantity;

    /**
     * 入库数量
     */
    private Double receiptQuantity;

}

