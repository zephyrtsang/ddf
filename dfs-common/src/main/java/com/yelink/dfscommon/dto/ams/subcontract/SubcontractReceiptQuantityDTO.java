package com.yelink.dfscommon.dto.ams.subcontract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 委外订单收货单-入库数量 消息内容
 *
 * @author sunwu
 * @Date 2022/11/14 11:38
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubcontractReceiptQuantityDTO {
    /**
     * 收货单号
     */
    private String receiptNumber;

    /**
     * 收货单对应的收货订单号
     */
    private String subcontractOrder;

    /**
     * 物料编码
     */
    private String materialCode;
    /**
     * 入库数量
     * 委外订单入库单实际入库数量
     */
    private Double inputQuantity;

}
