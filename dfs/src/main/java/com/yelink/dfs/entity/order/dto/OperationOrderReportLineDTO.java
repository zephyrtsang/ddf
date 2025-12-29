package com.yelink.dfs.entity.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/6/22 16:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationOrderReportLineDTO {

    private Integer id;
    /**
     * 0-工位  1-产线
     */
    private String type;
    /**
     * 产线id
     */
    private Integer lineId;
    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 工单号
     */
    private String operationNumber;
    /**
     * 完成数量
     */
    private Double finishCount;
    /**
     * 不合格数量
     */
    private Integer unqualified;
    /**
     * 账号
     */
    private String userName;
    /**
     * 上报人姓名
     */
    private String userNickname;
    /**
     * 报工时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reportDate;
    /**
     * 记录显示采集器采集数量的时间点
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date autoCountRecordTime;
    /**
     * 采集器采集数量(上个采集时间点到当前时间)
     */
    private Integer autoCount;
    /**
     * 批次
     */
    private String batch;
    /**
     * 班次id
     */
    private Integer shiftId;
    /**
     * 班次
     */
    private String shiftType;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 有效工时
     */
    private Double effectiveHours;
    /**
     * dfs_report_count表主键
     */
    private Integer reportCountId;
    /**
     * 不良描述
     */
    private String defectDesc;
    /**
     * 操作员
     */
    private String operator;


}
