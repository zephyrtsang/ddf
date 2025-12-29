package com.yelink.inner.entity;

import lombok.Data;

/**
 * @author zhuang
 * @description 用于接收新版物联平台任务的实体类
 * @Date 2021/6/23
 */
@Data
public class IotTask {

    private Integer jobId;
    private String deviceName;
    private String productKey;
    private Integer collectionInterval;
    private String templatePath;
    private String fileName;
    private Integer status;

}
