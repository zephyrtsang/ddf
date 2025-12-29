package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftProcedureWorkHourUpdateDTO extends BaseCraftProcedureConfigDTO {


    /**
     * 标准调试工时
     */
    @Schema(description = "标准调试工时")
    private Double preparationTime;
    @Schema(description = "标准调试工时单位")
    private String preparationTimeUnit;

    /**
     * 单件加工工时
     */
    @Schema(description = "单件加工工时")
    private Double processingHours;
    @Schema(description = "加工工时单位")
    private String processingHoursUnit;


    @Schema(description = "缺省工时")
    private Double defaultTime;
    @Schema(description = "缺省工时单位")
    private String defaultTimeUnit;

    /**
     * 难度系数
     */
    @Schema(description = "难度系数")
    private Double degreeOfDifficulty;

    @Schema(description = "是否按工时计算")
    private Boolean isByWork;


    /**
     * 投入人数
     */
    @Schema(description = "投入人数")
    private Integer inputNum;

    /**
     * 理论工时
     */
    @Schema(description = "理论工时")
    private Double theoryHours;

    /**
     * 理论工时单位
     */
    @Schema(description = "理论工时单位")
    private String theoryHoursUnit;
}


