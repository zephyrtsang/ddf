package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 通过下推配置获取默认工艺的对象
 * @Author: zengzhengfu
 * @Date: 2022/7/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCraftPushDownDTO {
    /**
     * 源单据物料id
     */
    private Integer sourceOrderMaterialId;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 工艺id
     */
    private Integer craftId;

    /**
     * 配置的全路径编码
     */
    private String fullPathCode;

    /**
     * 工单拆分规则(选工作中心生效)：工作中心拆分、并行工序单独拆分（合并工序前置）、并行工序单独拆分（合并工序后置）、合并工序独立拆分
     */
    private String workOrderSplittingRules;
    /**
     * 源单据号
     */
    private String sourceOrderNumber;
    /**
     * 源单单据物料编码
     */
    private String sourceOrderMaterialCode;
    /**
     * 源单据下推数量
     */
    private Double sourceOrderPushDownQuantity;

    /**
     * 业务主体编码
     */
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    private String businessUnitName;

    /**
     * 计划时间对象
     */
    private TimeDTO timeDTO;

    /**
     * id(一些需要特殊逻辑处理传递的id，作为唯一标识)
     */
    private Integer dealId;

    /**
     * 工序日计划下推传递的工艺工序id
     */
    private String craftProcedureId;


}
