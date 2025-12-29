package com.yelink.dfs.entity.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 工单履历
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderResumeVO  {

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 记录时间:最新一次上记录的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单状态
     */
    private Integer workOrderState;
    private String workOrderStateName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 操作员
     */
    private String operator;

    /**
     * 操作员昵称
     */
    private String operatorName;

    /**
     * 时长：分钟
     */
    private BigDecimal durationM;

    private Integer calendarId;

    private String calendarName;

    public BigDecimal getDurationM() {
        if(startTime == null) {
            return null;
        }
        Date curEndTime = endTime != null? endTime : new Date();
        long delta = curEndTime.getTime() - startTime.getTime();
        BigDecimal divisor = BigDecimal.valueOf(1000 * 60);
        return BigDecimal.valueOf(delta).divide(divisor, 2, RoundingMode.HALF_UP);
    }

    public String getWorkOrderStateName() {
        return WorkOrderStateEnum.getNameByCode(workOrderState);
    }
}
