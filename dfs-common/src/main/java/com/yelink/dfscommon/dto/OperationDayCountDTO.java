package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zzf
 * @Date 2022-03-17 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationDayCountDTO {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Integer id;

    /**
     * 作业工单号
     */
    private String operationNumber;

    /**
     * 生产工单号
     */
    private String workOrderNumber;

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
     * 物料编号
     */
    private String materialCode;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


}
