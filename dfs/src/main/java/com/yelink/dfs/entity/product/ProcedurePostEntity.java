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
 * @Date 2022-09-21 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_post")
public class   ProcedurePostEntity extends Model<ProcedurePostEntity> {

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
     * 关联岗位表ID
     */
    @TableField(value = "post_id")
    private Integer postId;

    /**
     * 岗位编号
     */
    @TableField(value = "post_code")
    @OpLogField(name = "岗位编号")
    private String postCode;

    /**
     * 岗位名称
     */
    @TableField(value = "post_name")
    @OpLogField(name = "岗位名称", isKey = true)
    private String postName;

    /**
     * 岗位级别
     */
    @TableField(value = "post_level")
    @OpLogField(name = "岗位级别")
    private String postLevel;

    /**
     * 数量
     */
    @TableField(value = "number")
    @OpLogField(name = "数量")
    private Integer number;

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
