package com.yelink.dfs.mapper.user;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.user.SysUserEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/15
 */
@Repository
public interface SysUserMapper extends BaseMapper<SysUserEntity> {

    /**
     * 根据路径查询用户列表
     *
     * @param path
     * @return
     */
    List<SysUserEntity> getUsersByPath(String path);

    /**
     * 通过路径和用户名名称查询用户
     *
     * @param path
     * @param approverName
     * @return
     */
    SysUserEntity getUsersByPathAndNickName(String path, String approverName);

    /**
     * 查询用户列表
     * @param sql
     * @param page
     * @return
     */
    Page<SysUserEntity> getList(String sql, Page<Object> page);
}
