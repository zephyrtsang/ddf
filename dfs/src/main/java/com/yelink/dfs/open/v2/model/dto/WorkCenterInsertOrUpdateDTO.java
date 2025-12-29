package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 工作中心新增或更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkCenterInsertOrUpdateDTO {

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工作中心名称不能为空")
    private String name;

    /**
     * 工作中心编码（非必填，不填则后台自动通过UUID生成，填了需要校验重复）
     */
    @Schema(description = "工作中心编码")
    private String code;

    /**
     * 厂区名称（必填，需要校验存在性）
     */
    @Schema(description = "厂区名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "厂区名称不能为空")
    private String areaName;

    /**
     * 工作中心类型（必填，允许值：line-制造单元、team-班组、device-设备）
     */
    @Schema(description = "工作中心类型(line-制造单元、team-班组、device-设备)", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"line", "team", "device"})
    @NotBlank(message = "工作中心类型不能为空")
    private String type;

    /**
     * 关联的生产基本单元数组（根据工作中心类型关联不同资源：制造单元/班组/设备）
     */
    @Schema(description = "关联的生产基本单元名称，根据工作中心类型关联不同资源名称：制造单元/班组/设备", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关联的生产基本单元名称不能为空")
    private List<String> productBasicUnits;

    /**
     * 负责人账号（必填，通过此账号带出负责人姓名、邮箱和电话）
     */
    @Schema(description = "负责人账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "负责人账号不能为空")
    private String managerUsername;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

}
