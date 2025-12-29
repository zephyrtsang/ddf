package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 过站记录需要的信息
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeRecordInformationDTO {
    /**
     * 工艺工序信息
     */
    private CraftProcedureEntity craftProcedureEntity;
    /**
     * 单品码信息
     */
    private ProductFlowCodeEntity productFlowCodeEntity;
    /**
     * 工位信息
     */
    private FacilitiesEntity facilitiesEntity;

    /**
     * 工序控制信息
     */
    private ProcedureControllerConfigEntity procedureControllerConfigEntity;
    /**
     * 工单信息
     */
    private WorkOrderEntity workOrderEntity;

    /**
     * 备注
     */
    private String remark;

}
