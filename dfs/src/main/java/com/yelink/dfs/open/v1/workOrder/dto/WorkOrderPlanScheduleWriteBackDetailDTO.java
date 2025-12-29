package com.yelink.dfs.open.v1.workOrder.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfs.constant.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.Optional;

/**
 * 工单计划的排程回写
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPlanScheduleWriteBackDetailDTO {

    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String workOrderNumber;

    @Schema(description = "生产基本单元id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer productionBasicUnitId;

    @Schema(description = "排程回写的计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double planQuantity;

    @Schema(description = "计划日期, 不为删除时必填")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date recordDate;

    @Schema(description = "是否主资源", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isMain;

    @Schema(description = "是否为删除, 默认为false")
    private Boolean isDelete;

    public Boolean getIsDelete() {
        return Optional.ofNullable(isDelete).orElse(false);
    }

    @Schema(description = "生产基本单元类型，内部使用", hidden = true)
    @JsonIgnore
    private String productionBasicUnitType;


    public Boolean getMain() {
        return Optional.ofNullable(isMain).orElse(true);
    }

    public String getRelationUniCode() {
        return workOrderNumber
                + Constant.UNDERLINE + productionBasicUnitType
                + Constant.UNDERLINE + productionBasicUnitId
                ;
    }

}
