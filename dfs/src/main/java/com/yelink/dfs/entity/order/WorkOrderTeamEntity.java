package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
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

/**
 * 工单投产班组成员表
 *
 * @author huangxiaocheng
 * @Date 2021-07-20 19:08
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "workOrderTeamServiceImpl", method = "getById", param = "id")
@TableName("dfs_work_order_team")
public class WorkOrderTeamEntity extends Model<WorkOrderTeamEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 成员真实姓名
     */
    @Schema(description = "成员真实姓名")
    @TableField(exist = false)
    private String memberNickName;

    /**
     * 成员用户ID
     */
    @Schema(description = "成员用户ID")
    @TableField(exist = false)
    private Integer memberId;

    /**
     * 成员账号
     */
    @Schema(description = "成员账号")
    @TableField(value = "member_name")
    // @LogTag(name = "成员", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "成员")
    private String memberName;

    /**
     * 班组角色
     */
    @Schema(description = "班组角色")
    @TableField(value = "team_role")
    private Integer teamRole;

    /**
     * 班组角色名称
     */
    @Schema(description = "班组角色名称")
    @TableField(exist = false)
    private String teamRoleName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 岗位
     */
    @Schema(description = "岗位")
    @TableField(exist = false)
    private String postIds;

    /**
     * 岗位名称
     */
    @Schema(description = "岗位名称")
    @TableField(exist = false)
    private String postNames;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
