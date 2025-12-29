package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_procedure_inspect_result")
public class WorkOrderProcedureInspectResultEntity extends Model<WorkOrderProcedureInspectResultEntity> {

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    @TableField(value = "craft_code")
    private String craftCode;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 检验代号
     */
    @Schema(description = "检验代号")
    @TableField(value = "inspection_code")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @Schema(description = "检验项目")
    @TableField(value = "inspection_name")
    private String inspectionName;

    /**
     * 标准值
     */
    @Schema(description = "标准值")
    @TableField(value = "standard_value")
    private String standardValue;

    @Schema(description = "检验结果1")
    @TableField(value = "inspection_result_one")
    private String inspectionResultOne;

    @Schema(description = "检验结果2")
    @TableField(value = "inspection_result_two")
    private String inspectionResultTwo;

    @Schema(description = "检验结果3")
    @TableField(value = "inspection_result_three")
    private String inspectionResultThree;

    @Schema(description = "检验结果4")
    @TableField(value = "inspection_result_four")
    private String inspectionResultFour;

    @Schema(description = "检验结果5")
    @TableField(value = "inspection_result_five")
    private String inspectionResultFive;

    @Schema(description = "检验结果6")
    @TableField(value = "inspection_result_six")
    private String inspectionResultSix;

    @Schema(description = "检验结果7")
    @TableField(value = "inspection_result_seven")
    private String inspectionResultSeven;

    @Schema(description = "检验结果8")
    @TableField(value = "inspection_result_eight")
    private String inspectionResultEight;

    @Schema(description = "检验结果9")
    @TableField(value = "inspection_result_nine")
    private String inspectionResultNine;

    @Schema(description = "检验结果10")
    @TableField(value = "inspection_result_ten")
    private String inspectionResultTen;

    @Schema(description = "检验结果11")
    @TableField(value = "inspection_result_eleven")
    private String inspectionResultEleven;

    @Schema(description = "检验结果12")
    @TableField(value = "inspection_result_twelve")
    private String inspectionResultTwelve;

    @Schema(description = "检验结果13")
    @TableField(value = "inspection_result_thirteen")
    private String inspectionResultThirteen;

    @Schema(description = "检验结果14")
    @TableField(value = "inspection_result_fourteen")
    private String inspectionResultFourteen;

    @Schema(description = "检验结果15")
    @TableField(value = "inspection_result_fifteen")
    private String inspectionResultFifteen;

    @Schema(description = "检验结果16")
    @TableField(value = "inspection_result_sixteen")
    private String inspectionResultSixteen;

    @Schema(description = "检验结果17")
    @TableField(value = "inspection_result_seventeen")
    private String inspectionResultSeventeen;

    @Schema(description = "检验结果18")
    @TableField(value = "inspection_result_eighteen")
    private String inspectionResultEighteen;

    @Schema(description = "检验结果19")
    @TableField(value = "inspection_result_nineteen")
    private String inspectionResultNineteen;

    @Schema(description = "检验结果20")
    @TableField(value = "inspection_result_twenty")
    private String inspectionResultTwenty;

    @Schema(description = "检验结果21")
    @TableField(value = "inspection_result_twenty_one")
    private String inspectionResultTwentyOne;

    @Schema(description = "检验结果22")
    @TableField(value = "inspection_result_twenty_two")
    private String inspectionResultTwentyTwo;

    @Schema(description = "检验结果23")
    @TableField(value = "inspection_result_twenty_three")
    private String inspectionResultTwentyThree;

    @Schema(description = "检验结果24")
    @TableField(value = "inspection_result_twenty_four")
    private String inspectionResultTwentyFour;

    @Schema(description = "检验结果25")
    @TableField(value = "inspection_result_twenty_five")
    private String inspectionResultTwentyFive;

    @Schema(description = "检验结果26")
    @TableField(value = "inspection_result_twenty_six")
    private String inspectionResultTwentySix;

    @Schema(description = "检验结果27")
    @TableField(value = "inspection_result_twenty_seven")
    private String inspectionResultTwentySeven;

    @Schema(description = "检验结果28")
    @TableField(value = "inspection_result_twenty_eight")
    private String inspectionResultTwentyEight;

    @Schema(description = "检验结果29")
    @TableField(value = "inspection_result_twenty_nine")
    private String inspectionResultTwentyNine;

    @Schema(description = "检验结果30")
    @TableField(value = "inspection_result_thirty")
    private String inspectionResultThirty;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
