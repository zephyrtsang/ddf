package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.ProcedureFileEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialEntity;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureControllerConfigUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDefectSchemeUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDeviceTypeDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaintainSchemeUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaterialUsedDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedurePostDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessAssemblyDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessParameterConfigDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureWorkHourUpdateDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author xuxinyu
 * @date 2025/11/4 15:04
 */

@Data
@ToString
public class CraftProcedureUpdateDTO {

    @Schema(description = "工艺工序id")
    private Integer id;

    @Schema(description = "工序id")
    private Integer procedureId;

    @Schema(description = "工序名称")
    private String procedureName;

    @Schema(description = "工序别名")
    private String alias;

    @Schema(description = "工艺路线中的唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String identifyCode;

    @Schema(description = "上级工艺路线中的唯一标识")
    private List<String> supIdentifyCodes;

    @Schema(description = "上级工序ID")
    private String supProcedureId;

    @Schema(description = "上级工序名称")
    private String supProcedureName;

    @Schema(description = "下级工序ID")
    private String nextProcedureId;

    @Schema(description = "下级工序名称")
    private String nextProcedureName;

    @Schema(description = "是否为最后一道工序（0-否 1-是）")
    private String isLastProcedure;

    @Schema(description = "工位类型")
    private String facType;

    @Schema(description = "基本生产单元类型")
    private String type;

    @Schema(description = "关联的制造单元模型ID")
    private Integer lineModelId;

    @Schema(description = "关联的制造单元模型名称")
    private String lineModelName;

    /**
     * 工作中心
     */
    @Schema(description = "工作中心名称; 当工序为班组、设备时; 如工序定义存在多个则必填")
    private String workCenterName;
    @Schema(hidden = true)
    private String workCenterIds;
    @Schema(hidden = true)
    private String workCenterNames;

    @Schema(description = "是否为委外工序(默认为否)")
    private Integer isSubContractingOperation;

    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;

    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "工序物料列表")
    private List<ProcedureMaterialEntity> procedureMaterialList;

    @Schema(description = "工序用料列表")
    private List<CraftProcedureMaterialUsedDTO> procedureMaterialUsedList;

    @Schema(description = "工序设备列表")
    private List<CraftProcedureDeviceTypeDTO> procedureDeviceList;

    @Schema(description ="工艺参数列表")
    private List<CraftProcedureProcessParameterConfigDTO> craftParameterList;

    @Schema(description = "工序工时")
    private CraftProcedureWorkHourUpdateDTO craftProcedureWorkHour;

    @Schema(description = "工序附件列表")
    private List<ProcedureFileEntity> procedureFileList;

    @Schema(description = "工序检验项列表")
    private List<ProcedureInspectionConfigEntity> procedureInspectionConfigList;

//    @Schema(description = "检验方案列表")
//    private List<CraftProcedureInspectControllerEntity> craftProcedureInspectControllerList;

    @Schema(description = "工序控制")
    private CraftProcedureControllerConfigUpdateDTO craftProcedureControllerConfig;

    @Schema(description ="工序工装集合")
    private List<CraftProcedureProcessAssemblyDTO> craftProcedureProcessAssemblyList;

    @Schema(description = "工序质检")
    private CraftProcedureDefectSchemeUpdateDTO craftProcedureDefectScheme;

    @Schema(description = "工序维修")
    private CraftProcedureMaintainSchemeUpdateDTO craftProcedureMaintainScheme;

    @Schema(description ="工艺工序人力集合")
    private List<CraftProcedurePostDTO> craftProcedurePostList;

}
