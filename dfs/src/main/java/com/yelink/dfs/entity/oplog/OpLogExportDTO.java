package com.yelink.dfs.entity.oplog;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * 操作日志导出DTO
 * 
 * @author yelink
 * @version 2.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpLogExportDTO {

    @ExcelProperty(value = "业务单元编码")
    private String busUnitCode;

    @ExcelProperty(value = "操作时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operateTime;

    @ExcelProperty(value = "操作用户")
    private String username;

    @ExcelProperty(value = "业务模块")
    private String module;

    @ExcelProperty(value = "操作类型")
    private String opType;

    @ExcelProperty(value = "操作对象ID")
    private String objectId;

    @ExcelProperty(value = "操作对象类型")
    private String objectType;

    @ExcelProperty(value = "操作详情")
    private String detail;

    @ExcelProperty(value = "变更详情")
    private String changeDetail;

    @ExcelProperty(value = "批次ID")
    private String batchId;

    @ExcelProperty(value = "请求ID")
    private String requestId;

    @ExcelProperty(value = "客户端IP")
    private String ip;

    @ExcelProperty(value = "API端点")
    private String apiEndpoint;

    @ExcelProperty(value = "执行状态")
    private String statusName;

    @ExcelProperty(value = "错误信息")
    private String errorMsg;

    @ExcelProperty(value = "执行耗时(ms)")
    private Integer costTime;

    @ExcelProperty(value = "方法签名")
    private String methodSignature;

    @ExcelProperty(value = "设备类型")
    private String device;

    @ExcelProperty(value = "操作系统")
    private String os;

    @ExcelProperty(value = "浏览器")
    private String browser;

    @ExcelProperty(value = "创建时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}

