package com.yelink.dfscommon.dto.ams.purchase;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @Date 2022/8/17 17:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseModelSelectDTO {

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 采购模式
     */
    private String purchaseModel;

    /**
     * 单据
     */
    private List<PurchaseModelDetailDTO> detailList;

}
