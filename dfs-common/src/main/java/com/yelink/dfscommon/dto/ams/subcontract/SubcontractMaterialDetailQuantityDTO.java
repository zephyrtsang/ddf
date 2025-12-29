package com.yelink.dfscommon.dto.ams.subcontract;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 物料清单明细表 - 实际数量(生产领料出库单数量(取多次领料的加和)) 消息内容
 *
 * @author sunwu
 * @Date 2022/11/14 12:30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubcontractMaterialDetailQuantityDTO {
    /**
     * 物料清单号
     */
    private String materialOrderNumber;
    /**
     * 物料编码
     */
    private String materialCode;
    /**
     * 出库数量
     *
     * 生产领料出库单数量（取多次领料的加和）
     */
    private Double outQuantity;

}
