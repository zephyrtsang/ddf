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
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 全量的 系统默认角色-小程序 关系
 * 这里applicationId必须在 sys_app_permission_info中 is_web = 0 and type = 0 中， 并根据《精制小程序配置》（蔡德彰制作的excel表） 归纳出来的
 * @author idea
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role_app")
public class SysRoleAppEntity extends Model<SysRoleAppEntity> {


    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    @TableField(value = "role_name")
    private String roleName;

    /**
     * 小程序applicationId
     * 与 sys_app_permission_info 中type = 0的 id 是同一种东西
     */
    @Schema(description = "小程序applicationId")
    @TableField(value = "application_id")
    private String applicationId;
    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

}
