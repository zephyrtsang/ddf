package com.yelink.dfs.entity.attendance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 初始校验的展示详情
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceCheckDetailVO {

    /**
     * 工单id
     */
    private String workOrderId;
    /**
     * 工单号
     */
    private String workOrderNumber;
    /**
     * 工单名称
     */
    private String workOrderName;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料编码名称
     */
    private String materialName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 打卡记录
     */
    private Integer attendanceRecordId;
}
