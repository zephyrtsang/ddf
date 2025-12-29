package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 工作中心更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkCenterUpdateDTO {

    /**
     * 工作中心编码（用于定位要更新的工作中心）
     */
    @Schema(description = "工作中心编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工作中心编码不能为空")
    private String code;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String name;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    private Integer gid;

    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型")
    private String type;

    /**
     * 工作中心状态 0-停用 1-启用
     */
    @Schema(description = "工作中心状态 0-停用 1-启用")
    private Integer status;

    /**
     * 工作中心描述
     */
    @Schema(description = "工作中心描述")
    private String description;

    /**
     * 负责人姓名
     */
    @Schema(description = "负责人姓名")
    private String managerName;

    /**
     * 负责人电话
     */
    @Schema(description = "负责人电话")
    private String managerPhone;

    /**
     * 负责人邮箱
     */
    @Schema(description = "负责人邮箱")
    private String managerEmail;

    /**
     * 工作中心地址
     */
    @Schema(description = "工作中心地址")
    private String address;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 排序序号
     */
    @Schema(description = "排序序号")
    private Integer sortOrder;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

}
