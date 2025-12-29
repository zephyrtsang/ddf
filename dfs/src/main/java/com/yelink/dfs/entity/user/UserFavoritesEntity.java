package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 用户收藏夹实体类
 * @author: System
 * @time: 2025-08-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_user_favorites")
public class UserFavoritesEntity extends Model<UserFavoritesEntity> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名
     */
    @TableField(value = "user_name")
    private String userName;

    /**
     * 收藏夹名称
     */
    @TableField(value = "favorite_name")
    private String favoriteName;

    /**
     * 模块类型
     */
    @TableField(value = "modular_type")
    private String modularType;

    /**
     * 搜索查询条件(JSON格式)
     */
    @TableField(value = "search_conditions")
    private String searchConditions;

    /**
     * 是否全局生效 false-否 true-是
     */
    @TableField(value = "is_global")
    private Boolean isGlobal;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;
}
