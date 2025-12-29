package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @author
 * @Description
 * @Date 2021-12-15 19:25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureDefDefectDefineVO {


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工序定义编号
     */
    @TableField(value = "procedure_code")
    @Schema(description = "工序定义编号")
    private String procedureCode;

    /**
     * 不良项目id
     */
    @TableField(value = "defect_define_id")
    @Schema(description = "不良项目")
    private Integer defectDefineId;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 不良定义编号
     */
    @TableField(exist = false)
    @Schema(description = "不良定义编号")
    private String defectCode;
    /**
     * 不良定义名称
     */
    @TableField(exist = false)
    @Schema(description = "不良定义名称")
    private String defectName;
    /**
     * 不良定义类型
     */
    @TableField(exist = false)
    @Schema(description = "不良定义类型")
    private String defectTypeName;
    /**
     * 不良定义描述
     */
    @TableField(exist = false)
    @Schema(description = "不良定义描述")
    private String description;


}
