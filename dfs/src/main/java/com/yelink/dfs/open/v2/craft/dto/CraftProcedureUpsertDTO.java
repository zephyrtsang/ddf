package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class CraftProcedureUpsertDTO {

    @Schema(description = "工序名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String procedureName;
    @Schema(hidden = true)
    private Integer procedureId;
    @Schema(hidden = true)
    private String type;

    @Schema(description = "工艺路线中的唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String identifyCode;

    @Schema(description = "上级工艺路线中的唯一标识")
    private List<String> supIdentifyCodes;

    @Schema(description = "工序别名")
    private String alias;

    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;
    @Schema(hidden = true)
    private String outSourcingSupplier;

    @Schema(description = "是否为最后一道工序(默认为否)")
    private Boolean isTheLastProcedure;

    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    @Schema(description = "是否为委外工序(默认为否)")
    private Boolean isTheSubContractingOperation;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "工艺工序扩展字段")
    private String extend;


    @Schema(description = "工位类型; 当工序为制造单元时; 如工序定义存在多个则必填")
    private String facType;
    @Schema(hidden = true)
    private String lineModelName;
    @Schema(hidden = true)
    private Integer lineModelId;

    /**
     * 工作中心
     */
    @Schema(description = "工作中心名称; 当工序为班组、设备时; 如工序定义存在多个则必填")
    private String workCenterName;
    @Schema(hidden = true)
    private String workCenterIds;
    @Schema(hidden = true)
    private String workCenterNames;


    @Schema(hidden = true)
    private String isLastProcedure;
    @Schema(hidden = true)
    private String isSubContractingOperation;
    public Boolean getIsTheLastProcedure() {
        return Optional.ofNullable(isTheLastProcedure).orElse(false);
    }
    public String getIsLastProcedure() {
        return getIsTheLastProcedure()? "1" : "0";
    }


    public Boolean getIsInspectionOperation() {
        return Optional.ofNullable(isInspectionOperation).orElse(false);
    }

    /**
     * 兼容字符串类型的isLastProcedure输入
     * 当前端传入isLastProcedure字段时，自动转换为isTheLastProcedure
     */
    public void setIsLastProcedure(String isLastProcedure) {
        this.isLastProcedure = isLastProcedure;
        // 同时设置isTheLastProcedure，确保getter方法能正确返回
        if (isLastProcedure != null) {
            this.isTheLastProcedure = "1".equals(isLastProcedure) || "true".equalsIgnoreCase(isLastProcedure);
        }
    }


    public Boolean getIsMaintenanceProcedure() {
        return Optional.ofNullable(isMaintenanceProcedure).orElse(false);
    }


    public Boolean getIsQualityProcess() {
        return Optional.ofNullable(isQualityProcess).orElse(false);
    }


    public Boolean getIsTheSubContractingOperation() {
        return Optional.ofNullable(isTheSubContractingOperation).orElse(false);
    }
    public Integer getIsSubContractingOperation() {
        // 如果有原始字符串值，直接解析返回（保留原始值2）
        if (isSubContractingOperation != null) {
            try {
                return Integer.valueOf(isSubContractingOperation);
            } catch (NumberFormatException e) {
                // 如果解析失败，使用Boolean值
            }
        }
        // 兼容旧逻辑：Boolean转Integer（只能返回0或1）
        return getIsTheSubContractingOperation()? 1 : 0;
    }

    /**
     * 兼容整数类型的isSubContractingOperation输入
     * 当前端传入isSubContractingOperation字段时，自动转换为isTheSubContractingOperation
     */
    public void setIsSubContractingOperation(Integer isSubContractingOperation) {
        this.isSubContractingOperation = isSubContractingOperation != null ? String.valueOf(isSubContractingOperation) : null;
        // 同时设置isTheSubContractingOperation，确保getter方法能正确返回
        if (isSubContractingOperation != null) {
            this.isTheSubContractingOperation = isSubContractingOperation == 1 || isSubContractingOperation == 2;
        }
    }
}
