package com.yelink.dfscommon.vo.dfs;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Schema(description = "")
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RecordWorkOrderUnqualifiedSumV2VO {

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
    @TableField(value = "serial_number")
    private String serialNumber;

    /**
     * 不良追溯码
     */
    @Schema(description = "不良追溯码")
    @TableField(value = "sequence_id")
    private String sequenceId;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    @TableField(value = "work_order_name")
    private String workOrderName;

    /**
     * 物料code
     */
    @Schema(description = "物料code")
    @TableField(value = "material_code")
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
     * 状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）
     */
    @Schema(description = "状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）")
    @TableField(value = "state")
    private Integer state;

    /**
     * 状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）
     */
    @Schema(description = "状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）")
    @TableField(exist = false)
    private String stateName;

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
    @TableField(value = "fcode")
    private String fcode;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    private String fname;

    /**
     * 记录时间
     */
    @Schema(description = "记录时间")
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @TableField(value = "create_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 扫码记录id
     */
    @Schema(description = "扫码记录id")
    @TableField(value = "code_record_id")
    private Integer codeRecordId;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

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
    private List<RecordWorkOrderUnqualifiedSimpleVO> unqualifiedItems;

    /**
     * 物料信息
     */
    @Schema(description = "物料信息")
    private MaterialFieldVO materialFields;

    /**
     * 工单信息
     */
    @Schema(description = "工单信息")
    private WorkOrderVO workOrderEntity;

    @Schema
    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderVO extends WorkOrderSimpleVO {

        @Schema(description = "关联资源列表")
        @TableField(exist = false)
        private List<WorkOrderRelevanceVO> workOrderRelevanceVOS;

        @Schema(description = "关联资源名称")
        private String relevanceResourceName;

        public String getRelevanceResourceName() {
            if (CollUtil.isEmpty(workOrderRelevanceVOS)) {
                return null;
            }
            return workOrderRelevanceVOS.stream().map(WorkOrderRelevanceVO::getRelevanceName).filter(Objects::nonNull).collect(Collectors.joining(","));
        }

    }
}
