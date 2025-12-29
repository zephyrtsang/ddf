package com.yelink.dfs.open.v2.craft.vo;

import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftProcedureVO extends CraftProcedureSimpleVO{


    @Schema(description = "工艺工序附件列表")
    private List<AppendixDTO> craftProcedureFiles;

    @Schema(description = "工艺工序物料列表")
    private List<CraftProcedureMaterialVO> craftProcedureMaterials;

    @Schema(description = "工艺工序用料列表")
    private List<CraftProcedureMaterialUsedVO> craftProcedureMaterialUseds;

    @Schema(description = "工艺工序设备类型列表")
    private List<CraftProcedureDeviceTypeVO> craftProcedureDeviceTypes;

    @Schema(description = "工艺工序参数列表")
    private List<CraftProcedureParameterVO> craftProcedureParameters;

    @Schema(description = "工艺工序工装列表")
    private List<CraftProcedureAssemblyVO> craftProcedureAssemblies;

    @Schema(description = "工艺工序人力列表")
    private List<CraftProcedurePostVO> craftProcedurePosts;

    @Schema(description = "工艺工序工时")
    private CraftProcedureHourVO craftProcedureHour;

    @Schema(description = "工艺工序控制")
    private CraftProcedureControllerVO craftProcedureController;

    @Schema(description = "工艺工序质检")
    private CraftProcedureDefectVO craftProcedureDefect;

    @Schema(description = "工艺工序维修")
    private CraftProcedureMaintainVO craftProcedureMaintain;

}
