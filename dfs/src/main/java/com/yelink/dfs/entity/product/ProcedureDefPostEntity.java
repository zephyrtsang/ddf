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
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 工序定义人力
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_post")
public class ProcedureDefPostEntity extends BaseProcedureDefModel {

    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;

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
    @OpLogField(name = "岗位名称")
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


}
