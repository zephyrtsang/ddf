package com.yelink.dfs.entity.user;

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
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-05-07 11:56
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_department")
// @LogTag(bean = "departmentServiceImpl", method = "getDetail", param = "departmentId")
public class DepartmentEntity extends Model<DepartmentEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 部门ID
     */
    @Schema(description = "部门ID")
    @TableId(value = "department_id", type = IdType.AUTO)
    private Integer departmentId;

    /**
     * 部门编码
     */
    @Schema(description = "部门编码")
    @TableField(value = "department_code")
    // @LogTag(name = "部门编码")
    @OpLogField(name = "部门编码", isKey = true)
    private String departmentCode;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    @TableField(value = "department_name")
    // @LogTag(name = "部门名称")
    @OpLogField(name = "部门名称", isKey = true)
    private String departmentName;

    /**
     * 负责人
     */
    @Schema(description = "负责人")
    @TableField(value = "responsible_name")
    // @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "负责人")
    private String responsibleName;

    /**
     * 上级部门ID
     */
    @Schema(description = "上级部门ID")
    @TableField(value = "pid")
    private Integer pid;

    /**
     * 上级部门编码,对外接口使用
     */
    @Schema(description = "上级部门编码")
    @TableField(value = "pcode")
    private String pcode;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 子节点对象
     */
    @Schema(description = "子节点对象")
    @TableField(exist = false)
    private List<DepartmentEntity> children;

    /**
     * 负责人中文名
     */
    @Schema(description = "负责人中文名")
    @TableField(exist = false)
    private String nickName;

    /**
     * 用于前端展示
     */
    @Schema(description = "用于前端展示")
    @TableField(exist = false)
    private String label;

    /**
     * 用于前端展示
     */
    @Schema(description = "用于前端展示")
    @TableField(exist = false)
    private Integer value;


    @Override
    public Serializable pkVal() {
        return this.departmentId;
    }

}
