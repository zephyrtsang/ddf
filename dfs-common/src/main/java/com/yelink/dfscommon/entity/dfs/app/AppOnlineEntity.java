package com.yelink.dfscommon.entity.dfs.app;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 在线小程序清单实体类
 */
@Data
@TableName("dfs_app_online")
public class AppOnlineEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 权限ID
     */
    private String permissionId;

    /**
     * 权限路径
     */
    private String permissionPath;

    /**
     * 小程序ID
     */
    private String applicationId;

    /**
     * 小程序名称
     */
    private String name;
}