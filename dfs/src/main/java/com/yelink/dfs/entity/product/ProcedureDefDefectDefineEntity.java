package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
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
@TableName("dfs_procedure_def_defect_define")
public class ProcedureDefDefectDefineEntity extends Model<ProcedureDefDefectDefineEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工序定义编号
     */
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编号", isKey = true)
    private String procedureCode;

    /**
     * 不良项目id
     */
    @TableField(value = "defect_define_id")
    @OpLogField(name = "不良项目id")
    private Integer defectDefineId;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 不良定义编号
     */
    @TableField(exist = false)
    private String defectCode;
    /**
     * 不良定义名称
     */
    @TableField(exist = false)
    private String defectName;
    /**
     * 不良定义类型
     */
    @TableField(exist = false)
    private String defectTypeName;
    /**
     * 不良定义描述
     */
    @TableField(exist = false)
    private String description;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
