package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiong
 * @Date 2021/5/22 10:38
 */
@Data
@Builder
@AllArgsConstructor
public class RecordManualCollectionDTO {
    /**
     * 指标中文名
     */
    private String name;
    /**
     * 指标名
     */
    private String ename;
    /**
     * 指标值
     */
    private Double value;
    /**
     * 单位
     */
    private String unit;
}
