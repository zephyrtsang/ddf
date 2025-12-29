package com.yelink.dfs.entity.terminal;

import lombok.Data;

/**
 * @author Chensn
 * @description 用于接收精制Manager平台小程序详情的实体类
 * @Date 2021/6/17
 */
@Data
public class ReleasesEntity {

    private String packagePath;
    private String createdAt;
    private String releaseId;

    /**
     * 小程序id
     */
    private String applicationId;
    private Integer templateId;
    private String iconPath;
    private String version;
    private Integer versionCode;
    private String architecture;
    private String updatedAt;
}
