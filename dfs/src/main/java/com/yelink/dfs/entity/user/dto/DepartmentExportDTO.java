package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.user.DepartmentEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description: 部门信息导出DTO
 * @author: system
 * @time: 2025/07/16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentExportDTO {

    /**
     * 部门编码
     */
    @ExcelProperty(value = "部门编码")
    private String departmentCode;

    /**
     * 部门名称
     */
    @ExcelProperty(value = "部门名称")
    private String departmentName;

    /**
     * 负责人
     */
    @ExcelProperty(value = "负责人")
    private String responsibleName;

    /**
     * 上级部门编码
     */
    @ExcelProperty(value = "上级部门编码")
    private String pcode;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 更新人
     */
    @ExcelProperty(value = "更新人")
    private String updateBy;

    /**
     * 将DepartmentEntity转换为DepartmentExportDTO
     *
     * @param departmentEntity 部门实体
     * @return DepartmentExportDTO
     */
    public static DepartmentExportDTO convertToExport(DepartmentEntity departmentEntity) {
        return DepartmentExportDTO.builder()
                .departmentCode(departmentEntity.getDepartmentCode())
                .departmentName(departmentEntity.getDepartmentName())
                .responsibleName(departmentEntity.getResponsibleName())
                .pcode(departmentEntity.getPcode())
                .createTime(departmentEntity.getCreateTime())
                .createBy(departmentEntity.getCreateBy())
                .updateTime(departmentEntity.getUpdateTime())
                .updateBy(departmentEntity.getUpdateBy())
                .build();
    }
}
