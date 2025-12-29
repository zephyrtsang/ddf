package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CraftDetailQueryDTO {


    @Schema(description =
            "craftProcedureFiles:工艺工序附件列表\n"
            + "craftProcedureMaterials:工艺工序物料列表（为模板时不可用）\n"
            + "craftProcedureMaterialUseds:工艺工序用料列表\n"
            + "craftProcedureDeviceTypes:工艺工序设备类型列表\n"
            + "craftProcedureParameters:工艺工序参数列表\n"
            + "craftProcedureAssemblies:工艺工序工装列表\n"
            + "craftProcedurePosts:工艺工序人力列表\n"
            + "craftProcedureHour:工艺工序工时\n"
            + "craftProcedureController:工艺工序控制\n"
            + "craftProcedureDefect:工艺工序质检\n"
            + "craftProcedureMaintain:工艺工序维修\n"
    )
    private List<String> queryAddition;

    @Schema(description ="工艺唯一标识(内部码); 工艺唯一标识 与 工艺编码 二选一必填")
    private String craftCode;

    @Schema(description ="工艺编码; 工艺唯一标识 与 工艺编码 二选一必填")
    private String originCode;

    @Schema(description ="工艺版本; 当同一个工艺编码存在多版本时必填")
    private String craftVersion;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板; 默认否")
    private Boolean isTemplate = false;

}

























