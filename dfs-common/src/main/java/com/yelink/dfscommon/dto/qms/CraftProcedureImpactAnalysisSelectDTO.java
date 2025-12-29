package com.yelink.dfscommon.dto.qms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 工艺工序数据影响分析查询dto
 * @Author:
 * @Date: 2023/9/14 10:15
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureImpactAnalysisSelectDTO {

    /**
     * 当前页
     */
    private Integer current;

    /**
     * 当前页条数
     */
    private Integer size;

    /**
     * 检验方案名称
     */
    private String qualityInspectionSchemeName;


}
