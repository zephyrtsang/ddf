package com.yelink.dfs.open.v2.craft.dto;

import com.yelink.dfs.constant.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Optional;

/**
 * @author idea
 */
@Data
@ToString
public class CraftUpsertDTO {

    @Schema(hidden = true)
    private Integer craftId;
    @Schema(description = "工艺编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String originCode;

    @Schema(description = "工艺版本号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String craftVersion;

    @Schema(description = "工艺名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String name;

    @Schema(description = "物料编码。非模板必填, 为模板时无效")
    private String materialCode;
    @Schema(hidden = true)
    private Integer materialId;

    @Schema(description = "工艺描述")
    private String craftDesc;

    @Schema(description = "工艺状态; 1-创建 4-生效 5-停用 6-废弃")
    private Integer state;

    @Schema(description = "生产状态; testProduction-试产,massProduction-量产")
    private String productionState;

    @Schema(description = "工序控制检查")
    private Boolean procedureControllerCheck;

    @Schema(description = "编制人")
    private String editor;

    @Schema(description = "是否是模板; 默认否")
    private Boolean isTemplate;

    @Schema(description = "类型; normal-正常，rework-返工")
    private String type;

    @Schema(description = "审核人")
    private String approver;

    @Schema(description = "审核人名字")
    private String approverName;

    @Schema(description = "工艺扩展字段")
    private String extend;

    @Schema(description = "工艺路线")
    @Valid
    private List<CraftProcedureUpsertDTO> craftProcedures;

    @Schema(description = "是否覆盖工艺路线图; 默认否; 该字段仅当更新/同步工艺时有效; 工艺路线会覆盖原有的工艺路线")
    private Boolean refreshRoute;

    public String buildCraftCode() {
        return originCode + "(" + craftVersion + ")";
    }

    public Boolean getIsTemplate() {
        return Optional.ofNullable(isTemplate).orElse(false);
    }

    public Boolean getRefreshRoute() {
        return Optional.ofNullable(refreshRoute).orElse(false);
    }

    public String buildUniCode() {
        return originCode + Constant.SEP
                + craftVersion + Constant.SEP
                + isTemplate;
    }
}
