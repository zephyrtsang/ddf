package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 用户角色绑定关系
 * @author: shuang
 * @time: 2020/6/2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("sys_user_role")
public class SysUserRoleEntity extends Model<SysUserRoleEntity> {
    private Integer id;
    private Integer userId;
    private Integer roleId;
    private String enabled;
}
