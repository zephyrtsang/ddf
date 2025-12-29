package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScannerRespDTO {

    /**
     * 工单
     */
    private WorkOrderEntity workOrderEntity;

    /**
     * 工艺工序列表
     */
    private List<CraftProcedureEntity> craftProcedureEntities;

    /**
     * 是否自动投产
     */
    private Boolean autoInvestment;

    /**
     * 工单列表
     */
    private List<WorkOrderEntity> workOrderEntities;

}
