package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.target.record.ReportLineEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class McaProcessDataDTO {

    /**
     * 设备id
     */
    private Integer relevanceDeviceId;

    /**
     * 设备编码
     */
    private String relevanceDeviceCode;

    /**
     * 自动报工记录
     */
    private List<ReportLineEntity> autoCollect;

    /**
     * 不属于改设备的自动报工记录
     */
    private List<ReportLineEntity> autoNotMatch;

    /**
     * 生产基本单元id
     */
    private Integer basicUnitId;

}
