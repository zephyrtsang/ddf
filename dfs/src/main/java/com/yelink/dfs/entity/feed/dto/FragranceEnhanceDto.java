package com.yelink.dfs.entity.feed.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhuang
 * @Description 增香DTO
 * @Date 2022/8/12 15:17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FragranceEnhanceDto {

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 原批次号
     */
    private String rawBatchNumber;

    /**
     * 增香批次
     */
    private String fragranceEnhanceBatchNumber;


}
