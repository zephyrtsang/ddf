package com.yelink.dfs.open.v2.procedure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

import java.util.List;


/**
 * 工序删除
 * @author idea
 */
@Data
@ToString
public class ProcedureUpsertDTO {

    /**
     * 工序名称
     */
    @Schema(description = "工序名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String name;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    private String alias;

    /**
     * 工序定义编号
     */
    @Schema(description = "工序定义编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String procedureCode;

    /**
     * 状态
     */
    @Schema(description = "状态", example =  "创建:1, 启用:4, 停用:5; 默认创建")
    private Integer state;

    @Schema(description = "生产基本单元类型", example =  "制造单元:line, 班组:team, 设备:device",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String type;

    @Schema(description = "工位类型id集合", example =  "当选择制造单元时必填")
    private List<Integer> facModelIds;

    @Schema(description = "工作中心编码集合", example =  "当选择班组或设备时必填")
    private List<String> workCenterCodes;

    @Schema(description = "委外供应商编码集合")
    private List<String> outSourcingSupplierCodes;

    @Schema(description = "是否为委外工序", example =  "(默认为否)0：否、1：完全、2：部分")
    private Integer isSubContractingOperation;

    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    @Schema(description = "工序备注")
    private String remark;

    @Schema(description = "工序检验项")
    private List<ProcedureUpsertDefInspectionConfigDTO> inspectionConfigEntities;

    @Schema(description = "工序不良项目")
    private List<ProcedureUpsertDefDefectDefineDTO> defectDefineEntities;

    @Schema(description = "工序工艺参数")
    private List<ProcedureUpsertDefProcessParameterDTO> processParameterEntities;

    @Schema(description = "工序用料")
    @Valid
    private List<ProcedureUpsertDefMaterialUsedDTO> processMaterialUsedEntities;

    @Schema(description = "工序工时")
    private ProcedureUpsertDefRelationWorkHoursDTO procedureDefRelationWorkHoursEntity;

    @Schema(description = "工序附件")
    private List<ProcedureUpsertDefFileDTO> procedureDefFileEntities;

    @Schema(description = "工序检验方案")
    private List<ProcedureUpsertDefInspectControllerDTO> procedureDefInspectControllerEntities;

    @Schema(description = "工序控制")
    private ProcedureUpsertDefControllerConfigDTO procedureDefControllerConfigEntity;

    @Schema(description = "工序工装")
    private List<ProcedureUpsertDefProcessAssemblyDTO> procedureDefProcessAssemblyEntities;

    @Schema(description = "工序质检")
    private ProcedureUpsertDefDefectSchemeDTO procedureDefDefectSchemeEntity;

    @Schema(description = "工序维修")
    private ProcedureUpsertDefMaintainSchemeDTO procedureDefMaintainSchemeEntity;

    @Schema(description = "工序人力")
    private List<ProcedureUpsertDefPostDTO> procedureDefPostEntities;

}

























