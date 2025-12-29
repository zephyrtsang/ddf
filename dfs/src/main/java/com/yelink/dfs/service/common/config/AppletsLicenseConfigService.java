package com.yelink.dfs.service.common.config;

import com.yelink.dfs.entity.common.config.AppletsFuncConfigEntity;

import java.util.List;

/**
 * @description: 小程序license配置
 * @author: shuang
 * @time: 2022/9/23
 */
public interface AppletsLicenseConfigService {

    /**
     * 获取功能配置license
     * @return
     */
    List<AppletsFuncConfigEntity> listBy();
}
