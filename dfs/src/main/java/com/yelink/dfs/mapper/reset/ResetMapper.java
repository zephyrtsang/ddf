package com.yelink.dfs.mapper.reset;

import org.springframework.stereotype.Repository;

/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
@Repository
public interface ResetMapper {
    /**
     * 重置dfs
     */
    void resetDfs();


    /**
     * 重置其余服务
     */
    void resetOthers();

    /**
     * 备份用户配置
     */
    void backUserConfig();

    /**
     * 恢复用户配置
     */
    void resetUserConfig();

    /**
     * 备份开发配置
     */
    void backDevelopmentConfig();


    /**
     * 恢复开发配置
     */
    void resetDevelopmentConfig();
}
