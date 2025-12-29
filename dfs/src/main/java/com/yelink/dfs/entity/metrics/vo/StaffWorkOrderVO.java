package com.yelink.dfs.entity.metrics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StaffWorkOrderVO {

    private Integer id;

    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;
    /**
     * 工单
     */
    private String workOrderNumber;

    private String username;
    private String nickname;

    /**
     * 物料编码: 工单冗余
     */
    private String materialCode;

    /**
     * 物料名称: 工单冗余
     */
    private String materialName;

    /**
     * 工作中心名称: 工单冗余
     */
    private String workCenterName;
    private Integer workCenterId;

    /**
     * 车间名称: 工单冗余
     */
    private String gname;
    private Integer gid;

    private String procedureNames;
    /**
     * 报工工时
     */
    private Double reportHour;

    /**
     * 打卡工时
     */
    private Double attendanceHour;

    /**
     * 不良数量
     */
    private Double produceQuantity;


    /**
     * 最新统计时间
     */
    private Date time;
}
