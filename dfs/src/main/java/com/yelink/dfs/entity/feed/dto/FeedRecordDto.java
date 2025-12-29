package com.yelink.dfs.entity.feed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yangyang
 * @Description 上料记录DTO对象
 * @Date 2022/3/29 18:17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeedRecordDto {

    /**
     * 上料记录id
     */
    private Integer feedRecordId;

    /**
     * 产线id
     */
    private Integer lineId;
    /**
     * 工位id
     */
    private Integer facId;
    /**
     * 工单号
     */
    private String workOrderNumber;
    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 物料编码
     */
    private String materialCode;
    /**
     * 批次号
     */
    private String batchNumber;
    /**
     * 供应商名称
     */
    private String supplierName;
    /**
     * 物料数量
     */
    private Double materialNum;
    /**
     * 上料人
     */
    private String feedBy;


}
