package com.yelink.dfscommon.entity.dfs;

import com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 实际下推配置,
 * 配置的多选的项,经过前端选择处理
 *
 * @author sunwu
 * @Date 2022/9/20 16:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ActualPushDownConfigDTO extends PushDownFullPathCodeDTO {

    /**
     * 配置的全路径编码
     */
    private String fullPathCode;

    /**
     * 是否启用,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 源单据类型编码
     */
    private String sourceOrderType;

    /**
     * 目标单据类型编码
     */
    private String targetOrderType;

    /**
     * 原单状态,可以下推的单据的状态
     */
    private List<Integer> originalOrderStates;
    /**
     * 原单状态,可以下推的单据的状态
     */
    private String originalOrderState;

    /**
     * 目标单据状态,可以下推的单据的状态
     */
    private String targetOrderState;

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
     * 工艺拆分方式,包括工作中心、工序
     */
    private String craftSplitType;

    /**
     * 物料类型过滤
     */
    private List<Integer> filterMaterialTypes;

    /**
     * 是否启用默认工艺
     */
    private Boolean defaultCraft;

    /**
     * 工单拆分规则(选工作中心生效)：工作中心拆分、并行工序单独拆分（合并工序前置）、并行工序单独拆分（合并工序后置）、合并工序独立拆分
     */
    private String workOrderSplittingRules;

    /**
     * 是否同步下推委外订单
     */
    private Boolean pushSubcontractOrder;

    /**
     * 是否过滤生产订单数量0单据
     */
    private Boolean isFilter;

    /**
     * 是否过滤生产工单数量0单据
     */
    private Boolean isFilterWorkOrder;

    /**
     * 物料选择
     */
    private String materialChoose;

    /**
     * 相同物料是否合并
     */
    private Boolean mergeSampleMaterial;

    /**
     * 相同供应商是否合并为一个单
     */
    private Boolean mergeSampleSupplier;
    /**
     * 是否合单：多个原单据下推一个目标单据
     *         每个原单据对应一个目标单据
     */
    private Boolean mergeOrder;

    /**
     * 委外工序类型:
     * {@link OutsourcingProcedureEnum}
     */
    private List<Integer> subProcedureType;

    /**
     * 是否启用工序物料配置：0:否,1:是
     */
    private Boolean enableProcedureMaterial;

    /**
     * 是否绑定成品工艺
     */
    private Boolean isShowFinishProductCraft;

    /**
     * 是否支持无工艺下推
     */
    private Boolean isSupportNoCraft;

    /**
     * 是否合单
     */
    private Boolean enableMergeOrder;
    /**
     * 需要过滤的物料分类
     */
    private List<String> filterMaterialSorts;
    /**
     * 自动填写计划时间
     */
    private Boolean enableAutoFillPlanTime;

    private Integer workOrderMaterialListState;
    /**
     * bom拆分方式
     */
    private String bomSplitType;
    /**
     * 携带源单据附件
     */
    private Boolean carryFile;
}
