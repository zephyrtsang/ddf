package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序工时
 * @author idea
 */
@Data
@ToString
public class CraftProcedureHourVO {

    @Schema(description = "Id")
    private Integer id;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    private Integer procedureId;

    /**
     * 标准调试工时
     */
    @Schema(description = "标准调试工时")
    private Double preparationTime;

    /**
     * 单件加工工时
     */
    @Schema(description = "单件加工工时")
    private Double processingHours;

    /**
     * 标准调试工时单位
     */
    @Schema(description = "标准调试工时单位")
    private String preparationTimeUnit;

    /**
     * 加工工时单位
     */
    @Schema(description = "加工工时单位")
    private String processingHoursUnit;

    /**
     * 难度系数
     */
    @Schema(description = "难度系数")
    private Double degreeOfDifficulty;

    /**
     * 是否按工时计算0-否，1-是
     */
    @Schema(description = "是否按工时计算0-否，1-是")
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
