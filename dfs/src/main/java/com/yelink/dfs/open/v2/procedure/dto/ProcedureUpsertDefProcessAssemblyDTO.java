package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class ProcedureUpsertDefProcessAssemblyDTO {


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

}
