package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工序定义工装
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_def_process_assembly")
@Schema(description = "工序定义工装VO")
public class ProcedureDefProcessAssemblyVO {

    /**
     * 工装编号
     */
    @TableField(value = "process_assembly_code")
    @Schema(description = "工装编号")
    private String processAssemblyCode;

    /**
     * 工装名称
     */
    @TableField(value = "process_assembly_name")
    @Schema(description = "工装名称")
    private String processAssemblyName;

    /**
     * 工装类型
     */
    @TableField(value = "process_assembly_type")
    @Schema(description = "工装类型")
    private String processAssemblyType;

    /**
     * 工装用量
     */
    @TableField(value = "number")
    @Schema(description = "工装用量")
    private Double number;

    /**
     * 单位
     */
    @TableField(value = "unit")
    @Schema(description = "单位")
    private String unit;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;
}