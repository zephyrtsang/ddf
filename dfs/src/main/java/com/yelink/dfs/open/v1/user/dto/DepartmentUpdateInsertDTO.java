package com.yelink.dfs.open.v1.user.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentUpdateInsertDTO {

    /**
     * 部门编码
     */
    @Schema(description = "部门编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "department_code")
    private String departmentCode;

    /**
     * 部门名称
     */
    @NotBlank
    @Schema(name = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "department_name")
    private String departmentName;

    /**
     * 负责人
     */
    @Schema(description = "负责人")
    @TableField(value = "responsible_name")
    private String responsibleName;

    /**
     * 上级部门ID
     */
    @Schema(name = "上级部门ID")
    @TableField(value = "pid")
    private Integer pid;

    /**
     * 上级部门编码
     */
    @Schema(description = "上级部门编码")
    @TableField(value = "pcode")
    private String pcode;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;


}
