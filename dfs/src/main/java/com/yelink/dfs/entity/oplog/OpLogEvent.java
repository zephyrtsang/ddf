package com.yelink.dfs.entity.oplog;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志事件（用于Kafka消息传输）
 * 
 * @author yelink
 * @version 2.0.0
 */
@Data
public class OpLogEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 全局唯一日志ID（Snowflake生成）
     */
    private Long logId;

    /**
     * 业务单元编码
     */
    private String busUnitCode;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    /**
     * 操作用户名
     */
    private String username;

    /**
     * 业务模块
     */
    private String module;

    /**
     * 操作类型
     */
    private String opType;

    /**
     * 操作对象ID
     */
    private String objectId;

    /**
     * 操作对象类型
     */
    private String objectType;

    /**
     * 操作详情
     */
    private String detail;

    /**
     * 变更前数据
     */
    private String oldValues;

    /**
     * 变更后数据
     */
    private String newValues;

    /**
     * 变更详情
     */
    private String changeDetail;

    /**
     * 批次ID
     */
    private String batchId;

    /**
     * 请求ID
     */
    private String requestId;

    /**
     * 客户端IP
     */
    private String ip;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * API端点
     */
    private String apiEndpoint;

    /**
     * 执行状态
     */
    private Integer status;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 执行耗时
     */
    private Integer costTime;

    /**
     * 方法签名
     */
    private String methodSignature;

    /**
     * 请求参数
     */
    private String requestParams;

    /**
     * 响应结果
     */
    private String responseResult;

    /**
     * 扩展字段1
     */
    private String logExtendOne;

    /**
     * 扩展字段2
     */
    private String logExtendTwo;

    /**
     * 扩展字段3
     */
    private String logExtendThree;

    /**
     * 扩展字段4
     */
    private String logExtendFour;

    /**
     * 扩展字段5
     */
    private String logExtendFive;

    /**
     * 设备信息
     */
    private String device;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 浏览器
     */
    private String browser;
}

