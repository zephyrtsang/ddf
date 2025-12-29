package com.yelink.dfs.common;

import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;


/**
 * @Description: 获取用户的权限的接口
 * @Author: SQ
 * @Date: 2021/12/6 12:29
 * @Version:1.0
 */
public interface UserAuthenService {
    /**
     * 获取用户的详细信息
     *
     * @return
     */
    MyAuthenticationUserDetail getUserInfo();

    /**
     * 获取用户名
     *
     * @return
     */
    String getUsername();


    /**
     * 通过token获取 用户名
     *
     * @param token
     * @return
     */
    String getUsername(String token);
}
