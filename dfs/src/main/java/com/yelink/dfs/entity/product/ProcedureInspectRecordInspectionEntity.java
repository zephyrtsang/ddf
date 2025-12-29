package com.yelink.dfs.entity.product;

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
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yangyang
 * @Description 工序检验记录检验项表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspect_record_inspection")
public class ProcedureInspectRecordInspectionEntity extends Model<ProcedureInspectRecordInspectionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录id
     */
    @Schema(description = "记录id")
    @TableField(value = "record_id")
    private Integer recordId;

    /**
     * 关联的工序id
     */
    @Schema(description = "关联的工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 关联的工序检验项id
     */
    @Schema(description = "关联的工序检验项id")
    @TableField(value = "procedure_inspection_id")
    private Integer procedureInspectionId;

    /**
     * 检验代号
     */
    @TableField(value = "inspection_code")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @TableField(value = "inspection_name")
    private String inspectionName;

    /**
     * 检验标准
     */
    @TableField(value = "inspection_standard")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @TableField(value = "inspection_instrument")
    private String inspectionInstrument;

    /**
     * 检验类型 (selfInspection--自检、mutualInspection--互检、specialInspection--专检)
     */
    @Schema(description = "检验类型 (selfInspection--自检、mutualInspection--互检、specialInspection--专检)")
    @TableField(value = "inspect_type")
    private String inspectType;

    /**
     * 检验类型名称
     */
    @Schema(description = "检验类型名称")
    @TableField(exist = false)
    private String inspectTypeName;

    /**
     * 检验说明
     */
    @Schema(description = "检验说明")
    @TableField(value = "description")
    private String description;

    /**
     * 数据类型
     */
    @TableField(value = "data_type")
    private String dataType;

    /**
     * 数据类型名称
     */
    @TableField(exist = false)
    private String dataTypeName;
    /**
     * 比较符
     */
    @Schema(description = "比较符")
    @TableField(value = "comparator")
    private String comparator;

    /**
     * 比较符
     */
    @Schema(description = "比较符")
    @TableField(exist = false)
    private String comparatorName;

    /**
     * 标准值
     */
    @Schema(description = "标准值")
    @TableField(value = "standard_value")
    private String standardValue;

    /**
     * 上限值
     */
    @Schema(description = "上限值")
    @TableField(value = "upper_limit")
    private String upperLimit;

    /**
     * 下限值
     */
    @Schema(description = "下限值")
    @TableField(value = "down_limit")
    private String downLimit;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 默认值
     */
    @Schema(description = "默认值")
    @TableField(value = "default_value")
    private String defaultValue;

    /**
     * 检测值
     */
    @Schema(description = "检测值")
    @TableField(exist = false)
    private String value;

    /**
     * 结果
     */
    @Schema(description = "结果")
    @TableField(exist = false)
    private Boolean result;

    /**
     * 工序互检
     */
    @Schema(description = "工序互检")
    @TableField(value = "value_check")
    private Boolean valueCheck;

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

    /**
     * 检验项目组编码
     */
    @Schema(description = "检验项目组编码")
    @TableField(value = "group_code")
    private String groupCode;

    /**
     * 检验项目组名称
     */
    @Schema(description = "检验项目组名称")
    @TableField(exist = false)
    private String groupName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
