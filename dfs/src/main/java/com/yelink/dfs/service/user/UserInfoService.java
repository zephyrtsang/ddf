package com.yelink.dfs.service.user;

import java.io.InputStream;

/**
 * @description: 用户、角色、权限逻辑接口
 * @author: shuang
 * @time: 2022/10/21
 */
public interface UserInfoService {


    /**
     * 用户 关联角色 关联部门信息导入
     * 异步方法
     *
     * @param inputStream
     * @param fileName
     * @param importUserName
     * @param compId
     * @param token
     */
    void importUserData(InputStream inputStream, String fileName, String importUserName, Integer compId, String token, String importProgressKey);
}
