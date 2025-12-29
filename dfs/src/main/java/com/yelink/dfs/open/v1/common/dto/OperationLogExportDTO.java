package com.yelink.dfs.open.v1.common.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 操作日志导出DTO
 *
 * @author Chensn
 * @Date 2021/10/11 21:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogExportDTO {


    @ExcelProperty(value = "操作模块")
    private String module;

    @ExcelProperty(value = "操作类型")
    private String type;

    @ExcelProperty(value = "操作描述")
    private String des;

    @ExcelProperty(value = "操作人账号")
    private String username;

    @ExcelProperty(value = "操作人姓名")
    private String nickname;

    @ExcelProperty(value = "操作方法")
    private String method;

    @ExcelProperty(value = "操作ip")
    private String ip;

    @ExcelProperty(value = "操作uri")
    private String uri;

    @ExcelProperty(value = "操作时间")
    private Date createTime;

    @ExcelProperty("操作设备")
    private String device;

    @ExcelProperty("操作系统")
    private String os;

    @ExcelProperty("用户代理")
    private String ua;



}
