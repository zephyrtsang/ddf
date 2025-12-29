package com.yelink.dfs.entity.terminal;

import lombok.Data;

import java.util.List;

/**
 * @author Chensn
 * @description 用于接收精制Manager平台小程序详情的实体类
 * @Date 2021/6/17
 */
@Data
public class AppsEntity {
    /**
     * 小程序id
     */
    private String appId;
    /**
     * 小程序名称
     */
    private String title;
    /**
     * 所属公司
     */
    private String industry;

    /**
     * applicationId
     */
    private String applicationId;

    private String type;
    private Integer platform;
    private String icon;
    private Integer downloadCount;
    private Integer score;
    private Integer status;
    private String createdAt;
    private String updatedAt;
    private List<ReleasesEntity> releases;
}
