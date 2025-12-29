package com.yelink.dfscommon.dto.ams.purchase;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @Date 2022/8/17 17:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseModelDetailDTO {

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 订单号
     */
    private String orderNumber;

    /**
     * 特征参数ID
     */
    private Integer skuId;

}
