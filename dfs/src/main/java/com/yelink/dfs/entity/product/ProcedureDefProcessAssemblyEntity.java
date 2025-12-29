package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_process_assembly")
public class ProcedureDefProcessAssemblyEntity extends BaseProcedureDefModel {

    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;

    /**
     * 工装编号
     */
    @TableField(value = "process_assembly_code")
    @OpLogField(name = "工装编号")
    private String processAssemblyCode;

    /**
     * 工装名称
     */
    @TableField(value = "process_assembly_name")
    @OpLogField(name = "工装名称")
    private String processAssemblyName;

    /**
     * 工装类型
     */
    @TableField(value = "process_assembly_type")
    @OpLogField(name = "工装类型")
    private String processAssemblyType;

    /**
     * 工装用量
     */
    @TableField(value = "number")
    @OpLogField(name = "工装用量")
    private Double number;

    /**
     * 单位
     */
    @TableField(value = "unit")
    @OpLogField(name = "单位")
    private String unit;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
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
