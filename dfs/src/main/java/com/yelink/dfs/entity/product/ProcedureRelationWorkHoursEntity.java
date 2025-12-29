package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 16:37
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_relation_work_hours")
public class ProcedureRelationWorkHoursEntity extends Model<ProcedureRelationWorkHoursEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    @TableField(value = "procedure_id")
    @OpLogField(name = "关联的工艺工序id", isKey = true)
    private Integer procedureId;

    /**
     * 标准调试工时
     */
    @Schema(description = "标准调试工时")
    @TableField(value = "preparation_time")
    // @LogTag(name = "标准调试工时")
    @OpLogField(name = "标准调试工时")
    private Double preparationTime;

    /**
     * 单件加工工时
     */
    @Schema(description = "单件加工工时")
    @TableField(value = "processing_hours")
    // @LogTag(name = "单件加工工时")
    @OpLogField(name = "单件加工工时")
    private Double processingHours;

    /**
     * 难度系数
     */
    @Schema(description = "难度系数")
    @TableField(value = "degree_of_difficulty")
    // @LogTag(name = "难度系数")
    @OpLogField(name = "难度系数")
    private Double degreeOfDifficulty;

    /**
     * 缺省工時
     */
    @Schema(description = "缺省工時")
    @TableField(value = "default_time")
    // @LogTag(name = "缺省工時")
    @OpLogField(name = "缺省工時")
    private Double defaultTime;


    /**
     * 是否按工時計算0-否，1-是
     */
    @Schema(description = "是否按工時計算0-否，1-是")
    @TableField(value = "is_by_work")
    // @LogTag(name = "是否按工時計算0-否，1-是")
    @OpLogField(name = "是否按工時計算0-否，1-是")
    private Boolean isByWork;


    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    @TableField(exist = false)
    private String craftCode;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String procedureName;

    /**
     * 标准调试工时单位
     */
    @Schema(description = "标准调试工时单位")
    @TableField(value = "preparation_time_unit")
    // @LogTag(name = "标准调试工时单位")
    @OpLogField(name = "标准调试工时单位")
    private String preparationTimeUnit;

    /**
     * 加工工时单位
     */
    @Schema(description = "加工工时单位")
    @TableField(value = "processing_hours_unit")
    // @LogTag(name = "加工工时单位")
    @OpLogField(name = "加工工时单位")
    private String processingHoursUnit;

    /**
     * 缺省工时单位
     */
    @Schema(description = "缺省工时单位")
    @TableField(value = "default_time_unit")
    // @LogTag(name = "缺省工时单位")
    @OpLogField(name = "缺省工时单位")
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


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
