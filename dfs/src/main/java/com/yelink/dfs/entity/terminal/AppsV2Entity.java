package com.yelink.dfs.entity.terminal;

import lombok.Data;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/11/21
 */
@Data
public class AppsV2Entity {
    private String appId;
    private String applicationId;
    private Integer categoryId;
    private String categoryName;
    private Integer edgeCollectionId;
    private String collectionName;
    private String edgeIcon;
    private String title;
    private Integer appLock;
    private String platforms;
    private String createdAt;
    private String shortDescription;
    private Boolean isShelves;
    private String label;
    private ReleasesEntity lastRelease;
}


