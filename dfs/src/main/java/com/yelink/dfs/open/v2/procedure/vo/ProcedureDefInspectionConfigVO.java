package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zhuang
 * @Description 工序定义检验配置表
 * @Date 2023/1/31 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工序定义检验配置VO")
public class ProcedureDefInspectionConfigVO {

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "Id")
    private Integer id;

    /**
     * 工序编号
     */
    @TableField(value = "procedure_code")
    @Schema(description = "工序编号")
    private String procedureCode;

    /**
     * 关联的工序检验项id
     */
    @TableField(value = "procedure_inspection_id")
    @Schema(description = "关联的工序检验项id")
    private Integer procedureInspectionId;

    /**
     * 检验类型 (selfInspection--自检、mutualInspection--互检、specialInspection--专检)
     */
    @TableField(value = "inspect_type")
    @Schema(description = "检验类型 (selfInspection--自检、mutualInspection--互检、specialInspection--专检)")
    private String inspectType;

    /**
     * 检验类型名称
     */
    @TableField(exist = false)
    @Schema(description = "检验类型名称")
    private String inspectTypeName;

    /**
     * 检验说明
     */
    @TableField(value = "description")
    @Schema(description = "检验说明")
    private String description;

    /**
     * 比较符
     */
    @TableField(value = "comparator")
    @Schema(description = "比较符")
    private String comparator;

    /**
     * 比较符名称
     */
    @TableField(exist = false)
    @Schema(description = "比较符名称")
    private String comparatorName;

    /**
     * 标准值
     */
    @TableField(value = "standard_value")
    @Schema(description = "标准值")
    private String standardValue;

    /**
     * 上限值
     */
    @TableField(value = "upper_limit")
    @Schema(description = "上限值")
    private String upperLimit;

    /**
     * 下限值
     */
    @TableField(value = "down_limit")
    @Schema(description = "下限值")
    private String downLimit;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 默认值
     */
    @TableField(value = "default_value")
    @Schema(description = "默认值")
    private String defaultValue;

    /**
     * 检验代号
     */
    @TableField(exist = false)
    @Schema(description = "检验代号")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @TableField(exist = false)
    @Schema(description = "检验项目")
    private String inspectionName;

    /**
     * 检验标准
     */
    @TableField(exist = false)
    @Schema(description = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @TableField(exist = false)
    @Schema(description = "检验仪器")
    private String inspectionInstrument;

    /**
     * 数据类型
     */
    @TableField(exist = false)
    @Schema(description = "数据类型")
    private String dataType;

    /**
     * 检测值
     */
    @TableField(exist = false)
    @Schema(description = "检测值")
    private String value;

    /**
     * 结果
     */
    @TableField(exist = false)
    @Schema(description = "结果")
    private Boolean result;

    /**
     * ng控制项
     */
    @Schema(description = "ng控制项")
    @TableField(value = "ng_controller")
    private Boolean ngController;

    /**
     * 是否关联不良
     */
    @Schema(description = "是否关联不良")
    @TableField(value = "is_defect")
    private Boolean isDefect;

    /**
     * 不良定义id
     */
    @Schema(description = "不良定义id")
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良定义名称
     */
    @Schema(description = "不良定义名称")
    @TableField(exist = false)
    private String defectName;

    /**
     * 不良判断类型
     */
    @Schema(description = "不良判断类型")
    @TableField(value = "defect_judge_type")
    private String defectJudgeType;

    /**
     * 结果是否支持修改
     */
    @Schema(description = "结果是否支持修改")
    @TableField(value = "result_update")
    private Boolean resultUpdate;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    private String unit;
}