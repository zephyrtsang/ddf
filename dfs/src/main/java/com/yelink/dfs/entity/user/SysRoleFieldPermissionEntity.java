package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zhengfu
 * @Date: 2020/11/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("sys_role_field_permission")
public class SysRoleFieldPermissionEntity extends Model<SysRoleFieldPermissionEntity> {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 角色id
     */
    @Schema(description = "角色id")
    @TableField(value = "role_id")
    private Integer roleId;
    /**
     * 字段权限唯一编码
     */
    @Schema(description = "字段权限唯一编码")
    @TableField(value = "permission_unique_code")
    private String permissionUniqueCode;


}
