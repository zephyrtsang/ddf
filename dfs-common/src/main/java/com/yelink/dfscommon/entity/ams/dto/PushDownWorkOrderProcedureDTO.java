package com.yelink.dfscommon.entity.ams.dto;

import com.yelink.dfscommon.entity.CommonType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Chensn
 * @Date 2022/8/31 12:23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PushDownWorkOrderProcedureDTO {

    /**
     * 工单工序名称
     */
    private String craftProcedureNames;

    /**
     * 单据物料id
     */
    private Integer orderMaterialId;

    /**
     * 工单工序id
     */
    private String craftProcedureIds;

    /**
     * 产品名称
     */
    private String materialName;

    /**
     * 产品编码
     */
    private String materialCode;

    /**
     * 通过编码规则生成的编号配置（JSON）
     */
    private String prefixDetail;

    /**
     * 工作中心名称
     */
    private String workCenterNames;

    /**
     * 供应商
     */
    private String outSourcingSupplierCode;

    /**
     * 是否为委外工序(默认为否)
     */
    private Integer isSubContractingOperation;
    /**
     * 工序配置的供应商
     */
    private List<CommonType> suppliers;

    /**
     * 下推数量
     */
    private Double pushDownQuantity;


}

