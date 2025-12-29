package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfscommon.dto.dfs.DefaultCraftPushDownDTO;
import com.yelink.dfscommon.dto.dfs.TimeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Chensn
 * @Date 2022/8/31 12:23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderProcedureDTO {

    /**
     * 目标单据物料编码
     */
    private String materialCode;

    /**
     * 源单据物料行id
     */
    private Integer sourceOrderMaterialId;

    /**
     * 源单据物料编码
     */
    private String sourceOrderMaterialCode;
    /**
     * 源单据号
     */
    private String sourceOrderNumber;

    /**
     * 工单工序
     */
    private List<CraftProcedureEntity> createWorkOrderCraftProcedures;

    /**
     * 创建的工单需要绑定的工序
     */
    private Map<Integer, List<CraftProcedureEntity>> idRelationCraftProceduresMap;

    /**
     * 源单据下推数量
     */
    private Double sourceOrderPushDownQuantity;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    private String businessUnitName;

    /**
     * 计划时间对象
     */
    @Schema(description = "计划时间对象")
    private TimeDTO timeDTO;

    /**
     * id(一些需要特殊逻辑处理传递的id，作为唯一标识)
     */
    private Integer dealId;

    public WorkOrderProcedureDTO(DefaultCraftPushDownDTO craftPushDownDTO) {
        this.materialCode = craftPushDownDTO.getMaterialCode();
        this.sourceOrderMaterialId = craftPushDownDTO.getSourceOrderMaterialId();
        this.sourceOrderNumber = craftPushDownDTO.getSourceOrderNumber();
        this.sourceOrderMaterialCode = craftPushDownDTO.getSourceOrderMaterialCode();
        this.sourceOrderPushDownQuantity = craftPushDownDTO.getSourceOrderPushDownQuantity();
        this.businessUnitCode = craftPushDownDTO.getBusinessUnitCode();
        this.businessUnitName = craftPushDownDTO.getBusinessUnitName();
        this.createWorkOrderCraftProcedures = new ArrayList<>();
        this.idRelationCraftProceduresMap = new HashMap<>(8);
        this.timeDTO = craftPushDownDTO.getTimeDTO();
        this.dealId = craftPushDownDTO.getDealId();
    }

    public WorkOrderProcedureDTO(DefaultCraftPushDownDTO craftPushDownDTO,
                                 List<CraftProcedureEntity> createWorkOrderCraftProcedures,
                                 Map<Integer, List<CraftProcedureEntity>> idRelationCraftProceduresMap) {
        this.materialCode = craftPushDownDTO.getMaterialCode();
        this.sourceOrderMaterialId = craftPushDownDTO.getSourceOrderMaterialId();
        this.sourceOrderNumber = craftPushDownDTO.getSourceOrderNumber();
        this.sourceOrderMaterialCode = craftPushDownDTO.getSourceOrderMaterialCode();
        this.sourceOrderPushDownQuantity = craftPushDownDTO.getSourceOrderPushDownQuantity();
        this.businessUnitCode = craftPushDownDTO.getBusinessUnitCode();
        this.businessUnitName = craftPushDownDTO.getBusinessUnitName();
        this.createWorkOrderCraftProcedures = createWorkOrderCraftProcedures;
        this.idRelationCraftProceduresMap = idRelationCraftProceduresMap;
        this.timeDTO = craftPushDownDTO.getTimeDTO();
        this.dealId = craftPushDownDTO.getDealId();
    }

}

