package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 模块角色定义表
 * @author: shuang
 * @time: 2020/6/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("dfs_module_role_conf")
public class ModuleRoleConfEntity extends Model<ModuleRoleConfEntity> {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模块编码
     */
    @TableField(value = "module_code")
    private String moduleCode;

    /**
     * 角色名
     */
    // @LogTag(name = "角色名称")
    @OpLogField(name = "角色名称")
    @TableField(value = "role_name")
    private String roleName;

}
