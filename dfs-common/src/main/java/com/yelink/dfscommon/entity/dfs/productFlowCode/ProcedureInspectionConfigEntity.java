package com.yelink.dfscommon.entity.dfs.productFlowCode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Description 工序检验配置表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspection_config")
public class ProcedureInspectionConfigEntity extends Model<ProcedureInspectionConfigEntity> {
    private static final long serialVersionUID = 1L;


    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联的工序检验项id
     */
    @Schema(description = "关联的工序检验项id")
    @TableField(value = "procedure_inspection_id")
    private Integer procedureInspectionId;

    /**
     * 检验代号
     */
    @Schema(description = "检验代号")
    @TableField(value = "inspection_code")
    @OpLogField(name = "检验代号")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @Schema(description = "检验项目")
    @TableField(value = "inspection_name")
    @OpLogField(name = "检验项目")
    private String inspectionName;

    /**
     * 检验标准
     */
    @Schema(description = "检验标准")
    @TableField(value = "inspection_standard")
    @OpLogField(name = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @Schema(description = "检验仪器")
    @TableField(value = "inspection_instrument")
    @OpLogField(name = "检验仪器")
    private String inspectionInstrument;
    /**
     * 关联的工序id
     */
    @Schema(description = "关联的工序id")
    @TableField(value = "craft_procedure_id")
    @OpLogField(name = "关联的工序id", isKey = true)
    private Integer craftProcedureId;

    /**
     * 关联的工艺id
     */
    @Schema(description = "关联的工艺id")
    @TableField(value = "craft_id")
    private Integer craftId;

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
    @OpLogField(name = "检验类型名称")
    private String inspectTypeName;

    /**
     * 检验说明
     */
    @Schema(description = "检验说明")
    @TableField(value = "description")
    @OpLogField(name = "检验说明")
    private String description;

    /**
     * 数据类型
     */
    @TableField(value = "data_type")
    private String dataType;

    /**
     * 数据类型名称
     */
    @Schema(description = "数据类型名称")
    @TableField(exist = false)
    @OpLogField(name = "数据类型名称")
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
    @OpLogField(name = "比较符")
    private String comparatorName;

    /**
     * 标准值
     */
    @Schema(description = "标准值")
    @TableField(value = "standard_value")
    @OpLogField(name = "标准值")
    private String standardValue;


    /**
     * 上限值
     */
    @Schema(description = "上限值")
    @TableField(value = "upper_limit")
    @OpLogField(name = "上限值")
    private String upperLimit;

    /**
     * 下限值
     */
    @Schema(description = "下限值")
    @TableField(value = "down_limit")
    @OpLogField(name = "下限值")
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
    @OpLogField(name = "默认值")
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
    @OpLogField(name = "工序互检")
    private Boolean valueCheck;

    /**
     * 序号
     */
    @Schema(description = "序号")
    @TableField(exist = false)
    private Integer seq;

    /**
     * 是否需要检查（false表示不进行结果检查）
     */
    @Schema(description = "序号")
    @TableField(exist = false)
    private Boolean isCheck;

    /**
     * ng控制项
     */
    @Schema(description = "ng控制项")
    @TableField(value = "ng_controller")
    @OpLogField(name = "ng控制项")
    private Boolean ngController;

    /**
     * 是否关联不良
     */
    @Schema(description = "是否关联不良")
    @TableField(value = "is_defect")
    @OpLogField(name = "是否关联不良")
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
    @OpLogField(name = "不良定义名称")
    private String defectName;

    /**
     * 不良判断类型
     */
    @Schema(description = "不良判断类型")
    @TableField(value = "defect_judge_type")
    private String defectJudgeType;

    /**
     * 不良定义列表
     */
    @Schema(description = "不良定义列表")
    @TableField(exist = false)
    private List<ProcedureInspectionConfigDefectEntity> defectEntities;

    /**
     * 结果是否支持修改
     */
    @Schema(description = "结果是否支持修改")
    @TableField(value = "result_update")
    private Boolean resultUpdate;

    /**
     * 条码
     */
    @Schema(description = "条码")
    @TableField(exist = false)
    private String code;

    /**
     * 文件地址
     */
    @Schema(description = "文件地址")
    @TableField(exist = false)
    private String url;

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
    @OpLogField(name = "检验项目组编码")
    private String groupCode;

    /**
     * 检验项目组名称
     */
    @Schema(description = "检验项目组名称")
    @TableField(exist = false)
    @OpLogField(name = "检验项目组名称")
    private String groupName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
