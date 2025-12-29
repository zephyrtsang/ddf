package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
public class NewestCraftDTO {

    @Schema(description = "物料", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialCode;

    @Schema(description = "工艺版本号")
    private String craftVersion;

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
}
