package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.CraftProcedureInspectMethodEnum;
import com.yelink.dfs.constant.product.MaterialInspectMethodEnum;
import com.yelink.dfs.constant.product.InspectTriggerConditionEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @Description 产品检验控制对象
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CheckInspectSchemeDTO {
    /**
     * 简单的工单信息
     */
    private WorkOrderEntity workOrderEntity;
    /**
     * 物料检验方案控制方式
     * {@link MaterialInspectMethodEnum}
     */
    private String materialInspectMethodCode;
    /**
     * 工艺工序检验方案控制方式
     * {@link CraftProcedureInspectMethodEnum}
     */
    private String craftProcedureInspectMethodCode;
    /**
     * 检验触发条件
     * {@link InspectTriggerConditionEnum}
     */
    private List<String> inspectTriggerCodes;
    /**
     * 异常行为（投产/报工/完工）
     * {@link Constant}
     */
    private String abnormalBehavior;
}
