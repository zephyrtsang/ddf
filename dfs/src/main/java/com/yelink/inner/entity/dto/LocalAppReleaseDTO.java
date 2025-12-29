package com.yelink.inner.entity.dto;

import java.time.Instant;

import com.alibaba.fastjson.annotation.JSONField;
import com.yelink.inner.config.InstantDeserializer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小程序发布版本DTO
 *
 * @author yelink
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocalAppReleaseDTO {

    /**
     * 发布ID
     */
    private String releaseId;

    /**
     * 描述
     */
    private String description;

    /**
     * 版本号
     */
    private String version;

    /**
     * 版本代码
     */
    private Integer versionCode;

    /**
     * 应用程序ID
     */
    private String applicationId;

    /**
     * 包路径
     */
    private String packagePath;

    /**
     * 图标路径
     */
    private String iconPath;

    /**
     * 边缘端包路径
     */
    private String edgePackagePath;

    /**
     * 边缘端图标路径
     */
    private String edgeIconPath;

    /**
     * 访问路径
     */
    private String accessPath;

    /**
     * 绑定时间
     */
    private Long bindTime;

    /**
     * 创建时间
     */
    private Long createdAt;

    /**
     * 更新时间
     */
    private Long updatedAt;

    /**
     * 参数
     */
    private String parameter;

    /**
     * OCS文件路径
     */
    private String ocsFilePath;

    /**
     * 边缘端OCS文件路径
     */
    private String edgeOcsFilePath;

    /**
     * 最小SDK版本
     */
    private String minSdkVersion;

    /**
     * 页面
     */
    private String page;

    /**
     * 角色列表，逗号分隔
     */
    private String role;

    /**
     * 所有角色
     */
    private String allRole;

    /**
     * SDK应用ID
     */
    private String sdkAppId;

    /**
     * SDK版本代码
     */
    private Integer sdkVersionCode;

    /**
     * 初始化包路径
     */
    private String initPackagePath;

    /**
     * 当前SDK版本代码
     */
    private Integer currentSdkVersionCode;

    /**
     * 边缘端初始化包路径
     */
    private String edgeInitPackagePath;

    /**
     * 版本创建时间
     */
    @JSONField(deserializeUsing = InstantDeserializer.class)
    private Instant versionCreatedAt;

    /**
     * 父发布ID
     */
    private String parentReleaseId;

    /**
     * 是否禁用
     */
    private Integer isDisable;

    /**
     * 是否绑定
     */
    private Integer isBind;

    /**
     *  1. 表示离线转在线的小程序
     */
    private Integer type;

    /**
     * 图标描述
     */
    private String iconDescription;

    /**
     * 边缘端图标描述
     */
    private String edgeIconDescription;
}
