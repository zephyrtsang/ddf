package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/7/21 15:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PassStandardDTO {

    /**
     * 产线类型
     */
    private String lineType;
    /**
     * 字段名称--“每日直通率标准”
     */
    private String dateStandardName;
    /**
     * 每日直通率标准
     */
    private Double dateStandard;
    /**
     * 字段名称--“每型号直通率标准”
     */
    private String materialStandardName;
    /**
     * 每型号直通率标准
     */
    private Double materialStandard;

}
