package com.yelink.dfs.open.v2.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @description 制造单元新增或更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionLineInsertOrUpdateDTO {

    /**
     * 制造单元名称
     */
    @Schema(description = "制造单元名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "制造单元名称不能为空")
    private String productionLineName;

    /**
     * 制造单元编码（非必填，不填则后台自动通过UUID生成，填了需要校验重复）
     */
    @Schema(description = "制造单元编码")
    private String productionLineCode;

    /**
     * 车间名称（非必填，如果填写了需要校验存在性，数据由车间带出）
     */
    @Schema(description = "车间名称")
    private String gridName;

    /**
     * 制造单元类型名称（必填，需要校验存在性）
     */
    @Schema(description = "制造单元类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "制造单元类型名称不能为空")
    private String modelName;

    /**
     * 制造单元地址
     */
    @Schema(description = "制造单元地址")
    private String place;

    /**
     * 管理员账号（必填，通过此账号带出管理员姓名和手机号）
     */
    @Schema(description = "管理员账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "管理员账号不能为空")
    private String magName;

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
     * 绑定的员工账号
     */
    @Schema(description = "绑定的员工账号(员工需要存在于系统中)")
    private List<String> employeeName;



}
