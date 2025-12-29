package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 工单不良总览表实体类
 */
@Schema(description = "工单不良总览表实体类")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_work_order_unqualified_sum")
public class RecordWorkOrderUnqualifiedSumEntity implements Serializable {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录号
     */
    @Schema(description = "记录号")
    @TableField("serial_number")
    @OpLogField(name = "记录号", isKey = true)
    private String serialNumber;

    /**
     * 不良追溯码
     */
    @Schema(description = "不良追溯码")
    @TableField("sequence_id")
    private String sequenceId;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField("work_order_number")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    @TableField("work_order_name")
    private String workOrderName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField("material_code")
    private String materialCode;

    /**
     * 不良总数
     */
    @Schema(description = "不良总数")
    @TableField("unqualified")
    private Double unqualified;

    /**
     * 维修总数
     */
    @Schema(description = "维修总数")
    @TableField("maintain_count")
    private Double maintainCount;

    /**
     * 维修成功数
     */
    @Schema(description = "维修成功数")
    @TableField("maintain_success_count")
    private Double maintainSuccessCount;

    /**
     * 维修报废数
     */
    @Schema(description = "维修报废数")
    @TableField("maintain_fail_count")
    private Double maintainFailCount;

    /**
     * 维修处理结果
     */
    @Schema(description = "维修处理结果")
    @TableField("state")
    private Integer state;

    /**
     * 维修处理结果名称
     */
    @Schema(description = "维修处理结果名称")
    @TableField(exist = false)
    private String stateName;

    public String getStateName() {
        return Optional.ofNullable(state).map(MaintainTypeEnum::getNameByCode).orElse(null);
    }

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    @TableField("work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(exist = false)
    private String workCenterName;

    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型")
    @TableField("work_center_type")
    private String workCenterType;

    /**
     * 工作中心类型名称
     */
    @Schema(description = "工作中心类型名称")
    @TableField(exist = false)
    private String workCenterTypeName;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    @TableField("production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元编码
     */
    @Schema(description = "生产基本单元编码")
    @TableField("production_basic_unit_code")
    private String productionBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @TableField("production_basic_unit_name")
    private String productionBasicUnitName;

    /**
     * 上报工艺工序ID
     */
    @Schema(description = "上报工艺工序ID")
    @TableField("craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 上报工艺工序名称
     */
    @Schema(description = "上报工艺工序名称")
    @TableField(exist = false)
    private String craftProcedureName;

    /**
     * 工位号
     */
    @Schema(description = "工位号")
    @TableField("fcode")
    private String fcode;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    private String fname;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    @TableField("create_by")
    private String createBy;

    /**
     * CreateBy
     */
    @Schema(description = "CreateBy")
    @TableField(exist = false)
    private String createByName;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @TableField("create_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 记录日期
     */
    @Schema(description = "记录日期")
    @TableField("record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 扫码记录id
     */
    @Schema(description = "扫码记录id")
    @TableField("code_record_id")
    private Integer codeRecordId;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    @TableField("extend_field_one")
    private String extendFieldOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    @TableField("extend_field_two")
    private String extendFieldTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    @TableField("extend_field_three")
    private String extendFieldThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    @TableField("extend_field_four")
    private String extendFieldFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    @TableField("extend_field_five")
    private String extendFieldFive;

    /**
     * 不良项列表
     */
    @Schema(description = "不良项列表")
    @TableField(exist = false)
    private List<RecordWorkOrderUnqualifiedEntity> unqualifiedItems;

    /**
     * 工单信息
     */
    @Schema(description = "工单信息")
    @TableField(exist = false)
    private WorkOrderEntity workOrderEntity;

    /**
     * 物料信息
     */
    @Schema(description = "物料信息")
    @TableField(exist = false)
    private MaterialEntity materialFields;

}
