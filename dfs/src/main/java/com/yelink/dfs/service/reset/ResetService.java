package com.yelink.dfs.service.reset;

/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
public interface ResetService {

    /**
     * 重置dfs相关数据异步方法
     * @param isBackUserConfig 是否备份用户数据
     * @param isBackDevelopmentConfig 是否备份开发数据
     */
     void resetDfsAsync(Boolean isBackUserConfig,Boolean isBackDevelopmentConfig);


    /**
     * 重置其他服务相关数据异步方法
     * @param isBackUserConfig 是否备份用户数据
     * @param isBackDevelopmentConfig 是否备份开发数据
     */
     void resetOthersAsync(Boolean isBackUserConfig,Boolean isBackDevelopmentConfig);
}
