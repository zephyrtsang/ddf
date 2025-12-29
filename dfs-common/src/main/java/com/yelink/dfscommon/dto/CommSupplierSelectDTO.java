package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * SupplierEntity 的物料查询条件
 *
 * @author 
 * @Date 2022/8/16 9:47
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CommSupplierSelectDTO {

    /**
     * 供应商编号
     */
    private String supplier;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 供应商地址
     */
    private String supplierAddr;
}
