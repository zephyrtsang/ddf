package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftProcedureMaintainSchemeUpdateDTO extends BaseCraftProcedureConfigDTO {


    /**
     * 维修方案名称
     */
    @Schema(description = "维修方案名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String schemeName;

    private String maintainName;

    public void setMaintainName(String maintainName) {
        this.maintainName = maintainName;
        this.schemeName = maintainName;
    }
}


