package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小程序数据DTO
 * 包含小程序基本信息及发布版本信息
 *
 * @author yelink
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocalAppDataDTO {

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 应用标题
     */
    private String title;

    /**
     * 简短描述
     */
    private String shortDescription;

    /**
     * 图标路径
     */
    private String icon;

    /**
     * 边缘端图标路径
     */
    private String edgeIcon;

    /**
     * 创建时间
     */
    private Long createdAt;

    /**
     * 更新时间
     */
    private Long updatedAt;

    /**
     * 标签
     */
    private Integer tag;

    /**
     * 支持的平台，逗号分隔
     */
    private String platforms;

    /**
     * 是否默认启动
     */
    private Boolean isDefaultStartup;

    /**
     * 是否来自本地
     */
    private Integer isFromLocal;

    /**
     * 应用锁定状态
     */
    private Integer appLock;

    /**
     * 支持的网络类型
     */
    private String supportNetwork;

    /**
     * 标签
     */
    private String label;

    /**
     * 权重
     */
    private Integer weight;

    /**
     * 应用程序ID（唯一标识）
     */
    private String applicationId;

    /**
     * 分类ID
     */
    private Integer categoryId;

    /**
     * 当前绑定的发布版本
     */
    private LocalAppReleaseDTO currentBindRelease;

    /**
     * 目标发布版本
     */
    private LocalAppReleaseDTO targetRelease;
}
