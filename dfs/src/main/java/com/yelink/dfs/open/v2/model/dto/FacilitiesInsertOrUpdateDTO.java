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
 * @description 工位新增或更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FacilitiesInsertOrUpdateDTO {

    /**
     * 工位名称（必填，需要校验重复）
     */
    @Schema(description = "工位名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工位名称不能为空")
    private String fname;

    /**
     * 工位编码（非必填，不填则后台自动通过UUID生成，填了需要校验重复）
     */
    @Schema(description = "工位编码")
    private String fcode;

    /**
     * 制造单元名称（必填，需要校验存在性）
     */
    @Schema(description = "制造单元名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "制造单元名称不能为空")
    private String productionLineName;

    /**
     * 工位地址
     */
    @Schema(description = "工位地址")
    private String place;

    /**
     * 管理员账号（必填，通过此账号带出管理员姓名）
     */
    @Schema(description = "管理员账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "管理员账号不能为空")
    private String magName;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 工位类型id（必填，需要校验dfs_model表中type为facility的记录是否存在）
     */
    @Schema(description = "工位类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工位类型名称不能为空")
    private String modelName;

    /**
     * 工位顺序
     */
    @Schema(description = "工位顺序")
    private Integer seq;

    /**
     * 是否有告警
     */
    @Schema(description = "是否有告警")
    private Boolean alarm;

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

    /**
     * 是否作为不合格检测设备
     */
    @Schema(description = "是否作为不合格检测设备")
    private Boolean isDefective;

    /**
     * 是否计算产线投入量
     */
    @Schema(description = "是否计算产线投入量")
    private Boolean isInput;

    /**
     * 是否支持同时采集多个工单
     */
    @Schema(description = "是否支持同时采集多个工单")
    private Boolean isCalConcurrently;

    /**
     * 条码合格状态校验
     */
    @Schema(description = "条码合格状态校验")
    private Boolean codeStateCheck;

    /**
     * 绑定的员工账号
     */
    @Schema(description = "绑定的员工账号(员工需要存在于系统中)")
    private List<String> employeeName;

}
