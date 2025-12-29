package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author shenzm
 * @Date 2021-09-19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_process_assembly")
public class ProcedureProcessAssemblyEntity extends Model<ProcedureProcessAssemblyEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工艺ID
     */
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @TableField(value = "procedure_id")
    @OpLogField(name = "工艺工序ID", isKey = true)
    private Integer procedureId;

    /**
     * 工装编号
     */
    @TableField(value = "process_assembly_code")
    // @LogTag(name = "工装编号")
    @OpLogField(name = "工装编号")
    private String processAssemblyCode;

    /**
     * 工装名称
     */
    @TableField(value = "process_assembly_name")
    // @LogTag(name = "工装名称")
    @OpLogField(name = "工装名称", isKey = true)
    private String processAssemblyName;

    /**
     * 工装类型
     */
    @TableField(value = "process_assembly_type")
    // @LogTag(name = "工装类型")
    @OpLogField(name = "工装类型")
    private String processAssemblyType;

    /**
     * 工装用量
     */
    @TableField(value = "number")
    // @LogTag(name = "工装用量")
    @OpLogField(name = "工装用量")
    private Double number;

    /**
     * 单位
     */
    @TableField(value = "unit")
    private String unit;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;


    /**
     * 工艺编码
     */
    @TableField(exist = false)
    private String craftCode;

    /**
     * 工序名称
     */
    @TableField(exist = false)
    private String procedureName;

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


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
