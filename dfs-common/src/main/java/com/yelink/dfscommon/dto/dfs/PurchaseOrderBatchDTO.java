package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 【中山泛华】
 * @author zm
 * @date 2023-2-14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderBatchDTO {

    /**
     * 单据模板地址
     */
    private String fileAddress;

    /**
     * 单据名称
     */
    private String fileName;

    private  List<String> purchaseOrderNumberList;

}
