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
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author shenzm
 * @Date 2022-09-20 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_maintain_scheme")
public class ProcedureMaintainSchemeEntity extends Model<ProcedureMaintainSchemeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联的工艺id
     */
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序关联表的主键id
     */
    @TableField(value = "procedure_id")
    @OpLogField(name = "工艺工序id", isKey = true)
    private Integer procedureId;

    /**
     * 关联维修表ID
     */
    @TableField(value = "maintain_id")
    private Integer maintainId;

    /**
     * 维修方案
     */
    @TableField(value = "maintain_name")
    @OpLogField(name = "维修方案")
    private String maintainName;


    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 工序名称
     */
    @TableField(exist = false)
    private String procedureName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
