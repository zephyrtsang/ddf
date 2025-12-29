package com.yelink.dfscommon.entity.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InventoryQuantityDTO {

    /**
     * 采购收货编号
     */
    private List<String> purchaseReceiptNumbers;

    /**
     * 物料编号
     */
    private List<String> materialCodes;
}
