package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义工时
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureUpsertDefRelationWorkHoursDTO {


    /**
     * 标准调试工时
     */
    @Schema(description = "标准调试工时")
    @TableField(value = "preparation_time")
    private Double preparationTime;

    /**
     * 单件加工工时
     */
    @Schema(description = "单件加工工时")
    @TableField(value = "processing_hours")
    private Double processingHours;

    /**
     * 难度系数
     */
    @Schema(description = "难度系数")
    @TableField(value = "degree_of_difficulty")
    private Double degreeOfDifficulty;

    /**
     * 缺省工時
     */
    @Schema(description = "缺省工時")
    @TableField(value = "default_time")
    private Double defaultTime;


    /**
     * 是否按工時計算0-否，1-是
     */
    @Schema(description = "是否按工時計算0-否，1-是")
    @TableField(value = "is_by_work")
    private Boolean isByWork;


    /**
     * 标准调试工时单位
     */
    @Schema(description = "标准调试工时单位")
    @TableField(value = "preparation_time_unit")
    private String preparationTimeUnit;

    /**
     * 加工工时单位
     */
    @Schema(description = "加工工时单位")
    @TableField(value = "processing_hours_unit")
    private String processingHoursUnit;

    /**
     * 缺省工时单位
     */
    @Schema(description = "缺省工时单位")
    @TableField(value = "default_time_unit")
    private String defaultTimeUnit;

    /**
     * 投入人数
     */
    @Schema(description = "投入人数")
    @TableField(value = "input_num")
    private Integer inputNum;

    /**
     * 理论工时
     */
    @Schema(description = "理论工时")
    @TableField(value = "theory_hours")
    // @LogTag(name = "理论工时")
    @OpLogField(name = "理论工时")
    private Double theoryHours;

    /**
     * 理论工时单位
     */
    @Schema(description = "理论工时单位")
    @TableField(value = "theory_hours_unit")
    // @LogTag(name = "理论工时单位")
    @OpLogField(name = "理论工时单位")
    private String theoryHoursUnit;

}
