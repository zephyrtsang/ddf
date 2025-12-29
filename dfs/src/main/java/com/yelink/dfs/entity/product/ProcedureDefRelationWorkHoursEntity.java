package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_relation_work_hours")
public class ProcedureDefRelationWorkHoursEntity extends BaseProcedureDefModel {

    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;

    /**
     * 标准调试工时
     */
    @Schema(description = "标准调试工时")
    @TableField(value = "preparation_time")
    @OpLogField(name = "标准调试工时")
    private Double preparationTime;

    /**
     * 单件加工工时
     */
    @Schema(description = "单件加工工时")
    @TableField(value = "processing_hours")
    @OpLogField(name = "单件加工工时")
    private Double processingHours;

    /**
     * 难度系数
     */
    @Schema(description = "难度系数")
    @TableField(value = "degree_of_difficulty")
    @OpLogField(name = "难度系数")
    private Double degreeOfDifficulty;

    /**
     * 缺省工時
     */
    @Schema(description = "缺省工時")
    @TableField(value = "default_time")
    @OpLogField(name = "缺省工時")
    private Double defaultTime;


    /**
     * 是否按工時計算0-否，1-是
     */
    @Schema(description = "是否按工時計算0-否，1-是")
    @TableField(value = "is_by_work")
    @OpLogField(name = "是否按工时計算")
    private Boolean isByWork;


    /**
     * 标准调试工时单位
     */
    @Schema(description = "标准调试工时单位")
    @TableField(value = "preparation_time_unit")
    @OpLogField(name = "标准调试工时单位")
    private String preparationTimeUnit;

    /**
     * 加工工时单位
     */
    @Schema(description = "加工工时单位")
    @TableField(value = "processing_hours_unit")
    @OpLogField(name = "加工工时单位")
    private String processingHoursUnit;

    /**
     * 缺省工时单位
     */
    @Schema(description = "缺省工时单位")
    @TableField(value = "default_time_unit")
    @OpLogField(name = "缺省工时单位")
    private String defaultTimeUnit;

    /**
     * 投入人数
     */
    @Schema(description = "投入人数")
    @TableField(value = "input_num")
    @OpLogField(name = "投入人数")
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
