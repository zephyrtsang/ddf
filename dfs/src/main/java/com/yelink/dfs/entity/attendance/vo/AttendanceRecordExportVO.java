package com.yelink.dfs.entity.attendance.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 打卡记录的参数
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordExportVO {

    @ExcelProperty(value = "用户名")
    private String userName;

    @ExcelProperty(value = "姓名")
    private String nickName;

    @ExcelProperty(value = "打卡日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @ExcelProperty(value = "上机时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startRecordTime;

    @ExcelProperty(value = "下机时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;

    @ExcelProperty(value = "有效时长")
    private BigDecimal durationH;

    @ExcelProperty(value = "提交人")
    private String submitter;

    @ExcelProperty(value = "提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;



}
