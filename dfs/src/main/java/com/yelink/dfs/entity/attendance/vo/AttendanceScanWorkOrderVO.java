package com.yelink.dfs.entity.attendance.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 打卡的二维码信息 - 工单
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceScanWorkOrderVO {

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
     * 计划数量
     */
    private Double planQuantity;

    /**
     * 已完成数量
     */
    private Double finishCount;
}
