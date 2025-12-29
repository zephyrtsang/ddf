package com.yelink.dfs.service.app;

/**
 * 精制相关服务
 * @author idea
 */
public interface JingZhiService {

    /**
     * 通过 applicationId 获取 appId
     * @param applicationId applicationId
     * @return appId
     */
    String getAppid(String applicationId);
}
