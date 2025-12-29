package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.constant.dfs.config.BomSplitTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.CraftSplitTypeEnum;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/20 16:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownConfigDTO extends FullPathCodeDTO implements Serializable {
    ///**
    // * {@link OperationObjectConstant}
    // * 单据类型,销售订单、生产订单、生产工单、采购需求单等
    // */
    //private String orderType;
    //
    ///**
    // * {@link OperationObjectConstant}
    // * 下推单据类型,下推至生产订单、生产工单、采购需求等
    // */
    //private String pushDownOrderType;
    //
    ///**
    // * {@link OperationTypeConstant}
    // * {@link com.yelink.dfs.constant.common.config.PushDownTypeEnum}
    // * 下推类型,包括按bom下推、合单下推、按bom合单下推、按工艺路线下推、按工艺路线合单下推等
    // */
    //private String pushDownType;

    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 原单状态,可以下推的单据的状态
     */
    private List<Integer> originalOrderStates;

    /**
     * 生产订单状态,下推至生产订单的状态
     */
    private Integer productOrderState;

    /**
     * 生产工单状态,下推至生产工单的状态
     */
    private Integer workOrderState;

    /**
     * 委外订单状态,下推至委外订单的状态
     */
    private Integer subcontractOrderState;

    /**
     * 产品检验单状态,下推至产品检验单的状态
     */
    private Integer sheetOrderState;

    /**
     * {@link BomSplitTypeEnum}
     * bom拆分方式,包括不拆分(自身)、一级bom(过滤采购品)、多级bom(过滤采购品)
     */
    private List<String> bomSplitTypes;

    /**
     * 单选
     * bom拆分方式,包括不拆分(自身)、一级bom(过滤采购品)、多级bom(过滤采购品)
     */
    private String bomSplitType;

    /**
     * 是否过滤委外品,0:否,1:是
     */
    private Boolean enableFilterOutsourcing;

    /**
     * 是否过滤采购品,0:否,1:是
     */
    private Boolean enableFilterPurchase;

    /**
     * 是否过滤生产品,0:否,1:是
     */
    private Boolean enableFilterProduct;

    /**
     * 是否拆分工艺,0:否,1:是
     */
    private Boolean enableSplitCraft;

    /**
     * {@link CraftSplitTypeEnum}
     * 工艺拆分方式,包括工作中心、工序
     */
    private String craftSplitType;

    /**
     * 物料类型过滤
     */
    private List<Integer> filterMaterialTypes;

    /**
     * 编码规则id
     */
    private Integer ruleId;

    /**
     * 是否支持默认工艺
     */
    private Boolean defaultCraft;

    /**
     * 是否支持校验同一供应商
     */
    private Boolean checkSupplier;

    /**
     * 是否过滤生产订单数量0单据
     */
    private Boolean isFilter;

    /**
     * 是否过滤生产工单数量0单据
     */
    private Boolean isFilterWorkOrder;

    /**
     * 工单拆分规则(选工作中心生效)：工作中心拆分、并行工序单独拆分（合并工序前置）、并行工序单独拆分（合并工序后置）、合并工序独立拆分
     */
    private String workOrderSplittingRules;

    /**
     * 下推是否开启新界面
     */
    private Boolean openPage;

    /**
     * 下推是否填写计划开始结束时间
     */
    private Boolean isInputPlaneTime;

    /**
     * 是否同步下推委外订单
     */
    private Boolean pushSubcontractOrder;
}
