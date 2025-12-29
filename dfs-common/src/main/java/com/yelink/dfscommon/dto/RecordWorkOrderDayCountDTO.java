package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordWorkOrderDayCountDTO {

    /**
     * id
     */
    private Integer id;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 完成数量
     */
    private Double input;
    /**
     * 完成数量
     */
    private Double count;

    /**
     * 不合格数量
     */
    private Double unqualified;
    /**
     * 返修良品数
     */
    private Double repairQualifiedNumber;
    /**
     * 产线id
     */
    private Integer lineId;
    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 物料编号
     */
    private String materialCode;
    /**
     * 上报人
     */
    private String createByName;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;
    /**
     * 时间
     */
    private String date;


}
