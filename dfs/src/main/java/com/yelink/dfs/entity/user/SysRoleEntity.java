package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: shuang
 * @time: 2020/6/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("sys_roles")
// @LogTag(bean = "sysRoleServiceImpl", method = "getById", param = "id")
public class SysRoleEntity extends Model<SysRoleEntity> {

    /**
     * 角色id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 角色名
     */
    // @LogTag(name = "角色名称")
    @OpLogField(name = "角色名称", isKey = true)
    @NotBlank(message = "角色名不能为空")
    @TableField(value = "name")
    private String name;
    /**
     * 角色代号名
     */
    @TableField(value = "role_code")
    private String roleCode;
    /**
     * 角色等级  从小到大  1大于2
     */
    @TableField(value = "role_level")
    private int roleLevel;
    /**
     * enum('enable','disable')  DEFAULT 'enable' COMMENT '启用''ENABLE''      关闭''DISABLE'''
     */
    @TableField(value = "status")
//    @EnumValue
    private String status;
    /**
     * 角色说明
     */
    @TableField(value = "description")
    // @LogTag(name = "角色描述")
    @OpLogField(name = "角色描述")
    private String description;

    /**
     * 是否全选工作中心 1-是 0-否
     */
    @TableField(value = "all_work_center")
    private Boolean allWorkCenter;

    /**
     * 角色keycloakId
     */
    @TableField(value = "keycloak_id")
    private String keycloakId;

    @TableField(exist = false)
    private String users;
    @TableField(exist = false)
    private String pads;

}
