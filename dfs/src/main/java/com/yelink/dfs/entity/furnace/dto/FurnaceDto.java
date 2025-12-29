package com.yelink.dfs.entity.furnace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @description: 返回前端的炉次载体
 * @time 2021/8/7 16:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FurnaceDto {
    /**
     * 当日第几炉
     */
    private Integer dayNum;
    /**
     * 当日产量吨数
     */
    private Double dayTonnage;
    /**
     * 当班第几炉
     */
    private Integer classNum;
    /**
     * 当班产量吨数
     */
    private Double classTonnage;
}
