package com.yelink.dfs.entity.order.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfscommon.constant.dfs.order.PriorityTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderScheduleStateEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工单排程对象")
public class WorkOrderScheduleDTO{
    /**
     * 工单id
     */
    @Schema(description = "工单id")
    private Integer workOrderId;
    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;
    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    private String workOrderName;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String productOrderNumber;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;


    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    protected String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    protected String materialName;
    @Schema(description = "物料规格")
    protected String materialStandard;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 工作中心关联资源type
     */
    @TableField(exist = false)
    private String workCenterRelevanceType;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planQuantity;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;

    /**
     * 截止时间
     */
    @Schema(description = "截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    private String priority;

    /**
     * 优先级编码
     */
    @Schema(description = "优先级编码")
    private Integer priorityCode;

    /**
     * 单位
     */
    @Schema(description = "单位")
    protected String comp;
    /**
     * 单位2
     */
    @Schema(description = "单位2")
    protected String unit;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 排产状态(0-不可排,1-待排产,2-已排产，5-部分排产)
     */
    @Schema(description = "排产状态")
    private Integer planState;

    /**
     * 拓展字段中文名
     */
    @TableField(exist = false)
    private String workOrderExtendFieldOneName;
    @TableField(exist = false)
    private String workOrderExtendFieldTwoName;
    @TableField(exist = false)
    private String workOrderExtendFieldThreeName;
    @TableField(exist = false)
    private String workOrderExtendFieldFourName;
    @TableField(exist = false)
    private String workOrderExtendFieldFiveName;
    @TableField(exist = false)
    private String workOrderExtendFieldSixName;
    @TableField(exist = false)
    private String workOrderExtendFieldSevenName;
    @TableField(exist = false)
    private String workOrderExtendFieldEightName;
    @TableField(exist = false)
    private String workOrderExtendFieldNineName;
    @TableField(exist = false)
    private String workOrderExtendFieldTenName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldOneName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldTwoName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldThreeName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldFourName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldFiveName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldSixName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldSevenName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldEightName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldNineName;
    @TableField(exist = false)
    private String workOrderMaterialExtendFieldTenName;


    /**
     * 排程状态
     */
    private Integer schedulingState;

    /**
     * 排程状态
     */
    private String schedulingStateName;

    /**
     * 理论工作时长
     */
    private Double theoreticalWorkingHours;

    /**
     * 生产基本单元id
     */
    private Integer productionBasicUnitId;

    /**
     * 工作中心type
     */
    private String workCenterType;


    /**
     * 计划理论工时
     */
    private Double planTheoryHour;

    /**
     * 订单计划完成时间
     */
    @Schema(description = "订单计划完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planProductEndTime;

    /**
     * 销售订单的下单日期
     */
    @Schema(description = "下单日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date orderDate;
    /**
     * 销售订单的要货日期
     */
    @Schema(description = "交货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date requireGoodsDate;


    /**
     * 产线ID
     */
    private Integer lineId;

    /**
     * 班组ID
     */
    private Integer teamId;

    /**
     * 设备ID
     */
    private Integer deviceId;

    /**
     * 工单关联班组id
     */
    @TableField(exist = false)
    private List<Integer> relevanceTeamIds;

    /**
     * 工单关联设备id
     */
    @TableField(exist = false)
    private List<Integer> relevanceDeviceIds;

    /**
     * 工单关联制造单元id
     */
    @TableField(exist = false)
    private List<Integer> relevanceLineIds;

    /**
     * 工单拓展字段1
     */
    @Schema(description = "工单拓展字段1")
    @TableField(value = "work_order_extend_field_one")
    private String workOrderExtendFieldOne;
    /**
     * 工单拓展字段2
     */
    @Schema(description = "工单拓展字段2")
    @TableField(value = "work_order_extend_field_two")
    private String workOrderExtendFieldTwo;
    /**
     * 工单拓展字段3
     */
    @Schema(description = "工单拓展字段3")
    @TableField(value = "work_order_extend_field_three")
    private String workOrderExtendFieldThree;
    /**
     * 工单拓展字段4
     */
    @Schema(description = "工单拓展字段4")
    @TableField(value = "work_order_extend_field_four")
    private String workOrderExtendFieldFour;
    /**
     * 工单拓展字段5
     */
    @Schema(description = "工单拓展字段5")
    @TableField(value = "work_order_extend_field_five")
    private String workOrderExtendFieldFive;

    /**
     * 工单拓展字段6
     */
    @Schema(description = "工单拓展字段6")
    @TableField(value = "work_order_extend_field_six")
    private String workOrderExtendFieldSix;
    /**
     * 工单拓展字段7
     */
    @Schema(description = "工单拓展字段7")
    @TableField(value = "work_order_extend_field_seven")
    private String workOrderExtendFieldSeven;
    /**
     * 工单拓展字段8
     */
    @Schema(description = "工单拓展字段8")
    @TableField(value = "work_order_extend_field_eight")
    private String workOrderExtendFieldEight;
    /**
     * 工单拓展字段9
     */
    @Schema(description = "工单拓展字段9")
    @TableField(value = "work_order_extend_field_nine")
    private String workOrderExtendFieldNine;
    /**
     * 工单拓展字段10
     */
    @Schema(description = "工单拓展字段10")
    @TableField(value = "work_order_extend_field_ten")
    private String workOrderExtendFieldTen;
    /**
     * 工单物料拓展字段1
     */
    @Schema(description = "工单物料拓展字段1")
    @TableField(value = "work_order_material_extend_field_one")
    private String workOrderMaterialExtendFieldOne;
    /**
     * 工单物料拓展字段2
     */
    @Schema(description = "工单物料拓展字段2")
    @TableField(value = "work_order_material_extend_field_two")
    private String workOrderMaterialExtendFieldTwo;
    /**
     * 工单物料拓展字段3
     */
    @Schema(description = "工单物料拓展字段3")
    @TableField(value = "work_order_material_extend_field_three")
    private String workOrderMaterialExtendFieldThree;
    /**
     * 工单物料拓展字段4
     */
    @Schema(description = "工单物料拓展字段4")
    @TableField(value = "work_order_material_extend_field_four")
    private String workOrderMaterialExtendFieldFour;
    /**
     * 工单物料拓展字段5
     */
    @Schema(description = "工单物料拓展字段5")
    @TableField(value = "work_order_material_extend_field_five")
    private String workOrderMaterialExtendFieldFive;
    /**
     * 工单物料拓展字段6
     */
    @Schema(description = "工单物料拓展字段6")
    @TableField(value = "work_order_material_extend_field_six")
    private String workOrderMaterialExtendFieldSix;
    /**
     * 工单物料拓展字段7
     */
    @Schema(description = "工单物料拓展字段7")
    @TableField(value = "work_order_material_extend_field_seven")
    private String workOrderMaterialExtendFieldSeven;
    /**
     * 工单物料拓展字段8
     */
    @Schema(description = "工单物料拓展字段8")
    @TableField(value = "work_order_material_extend_field_eight")
    private String workOrderMaterialExtendFieldEight;
    /**
     * 工单物料拓展字段9
     */
    @Schema(description = "工单物料拓展字段9")
    @TableField(value = "work_order_material_extend_field_nine")
    private String workOrderMaterialExtendFieldNine;
    /**
     * 工单物料拓展字段10
     */
    @Schema(description = "工单物料拓展字段10")
    @TableField(value = "work_order_material_extend_field_ten")
    private String workOrderMaterialExtendFieldTen;

    /**
     * 计划天数
     */
    private Double planDays;

    /**
     * 原工单号
     */
    @Schema(description = "原工单号")
    @TableField(value = "original_work_order_number")
    private String originalWorkOrderNumber;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号")
    private String customerCode;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    private String customerMaterialName;

    /**
     * 已完成数量
     */
    @Schema(description = "已完成数量")
    private Double finishCount;

    /**
     * 排产数量
     */
    @Schema(description = "已排产数量")
    private Double productCount;

    /**
     * 待排数量
     */
    @Schema(description = "待排数量")
    private Double pendentQuantity;

    /**
     * 产能
     */
    @Schema(description = "产能")
    private Double capacity;
    /**
     * 工单日计划
     */
    @Schema(description = "工单日计划")
    private List<WorkOrderPlanEntity> workOrderPlanList;

    public static WorkOrderScheduleDTO convertToDTO(WorkOrderEntity workOrderEntity) {
        return WorkOrderScheduleDTO.builder()
                .workOrderId(workOrderEntity.getWorkOrderId())
                .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                .workOrderName(workOrderEntity.getWorkOrderName())
                .state(workOrderEntity.getState())
                .stateName(WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()))
                .productOrderNumber(workOrderEntity.getProductOrderNumber())
                .saleOrderNumber(workOrderEntity.getSaleOrderNumber())
                .materialCode(workOrderEntity.getMaterialCode())
                //.materialName(workOrderEntity.getMaterialCode())
                //.comp(workOrderEntity.getMaterialFields().getComp())
                //.unit(workOrderEntity.getMaterialFields().getUnit())
                .workCenterId(workOrderEntity.getWorkCenterId())
                .workCenterName(workOrderEntity.getWorkCenterName())
                //.workCenterRelevanceType(workOrderEntity.getWorkCenterRelevanceType())
                //.workCenterType(workOrderEntity.getWorkCenterType())
                //.procedureName(workOrderEntity.getProcedureName())
                .planQuantity(workOrderEntity.getPlanQuantity())
                .startDate(workOrderEntity.getStartDate())
                .endDate(workOrderEntity.getEndDate())
                .priority(workOrderEntity.getPriority())
                .priorityCode(PriorityTypeEnum.getCodeByName(workOrderEntity.getPriority()))
                .remark(workOrderEntity.getRemark())
                .schedulingState(workOrderEntity.getSchedulingState())
                .schedulingStateName(WorkOrderScheduleStateEnum.getNameByCode(workOrderEntity.getSchedulingState()))
                .theoreticalWorkingHours(workOrderEntity.getTheoreticalWorkingHours())
                .productionBasicUnitId(workOrderEntity.getProductionBasicUnitId())
                //.planTheoryHour(workOrderEntity.getPlanTheoryHour())
                //.planProductEndTime(productOrderEntity.getProductOrderMaterial().getPlanProductEndTime())
                .lineId(workOrderEntity.getLineId())
                .teamId(workOrderEntity.getTeamId())
                .deviceId(workOrderEntity.getDeviceId())
                //.relevanceTeamIds(workOrderEntity.getRelevanceTeamIds())
                //.relevanceDeviceIds(workOrderEntity.getRelevanceDeviceIds())
                //.relevanceLineIds(workOrderEntity.getRelevanceLineIds())
                .workOrderExtendFieldOne(workOrderEntity.getWorkOrderExtendFieldOne())
                .workOrderExtendFieldTwo(workOrderEntity.getWorkOrderExtendFieldTwo())
                .workOrderExtendFieldThree(workOrderEntity.getWorkOrderExtendFieldThree())
                .workOrderExtendFieldFour(workOrderEntity.getWorkOrderExtendFieldFour())
                .workOrderExtendFieldFive(workOrderEntity.getWorkOrderExtendFieldFive())
                .workOrderExtendFieldSix(workOrderEntity.getWorkOrderExtendFieldSix())
                .workOrderExtendFieldSeven(workOrderEntity.getWorkOrderExtendFieldSeven())
                .workOrderExtendFieldEight(workOrderEntity.getWorkOrderExtendFieldEight())
                .workOrderExtendFieldNine(workOrderEntity.getWorkOrderExtendFieldNine())
                .workOrderExtendFieldTen(workOrderEntity.getWorkOrderExtendFieldTen())
                .workOrderMaterialExtendFieldOne(workOrderEntity.getWorkOrderMaterialExtendFieldOne())
                .workOrderMaterialExtendFieldTwo(workOrderEntity.getWorkOrderMaterialExtendFieldTwo())
                .workOrderMaterialExtendFieldThree(workOrderEntity.getWorkOrderMaterialExtendFieldThree())
                .workOrderMaterialExtendFieldFour(workOrderEntity.getWorkOrderMaterialExtendFieldFour())
                .workOrderMaterialExtendFieldFive(workOrderEntity.getWorkOrderMaterialExtendFieldFive())
                .workOrderMaterialExtendFieldSix(workOrderEntity.getWorkOrderMaterialExtendFieldSix())
                .workOrderMaterialExtendFieldSeven(workOrderEntity.getWorkOrderMaterialExtendFieldSeven())
                .workOrderMaterialExtendFieldEight(workOrderEntity.getWorkOrderMaterialExtendFieldEight())
                .workOrderMaterialExtendFieldNine(workOrderEntity.getWorkOrderMaterialExtendFieldNine())
                .workOrderMaterialExtendFieldTen(workOrderEntity.getWorkOrderMaterialExtendFieldTen())
                .workOrderExtendFieldOneName(workOrderEntity.getWorkOrderExtendFieldOneName())
                .workOrderExtendFieldTwoName(workOrderEntity.getWorkOrderExtendFieldTwoName())
                .workOrderExtendFieldThreeName(workOrderEntity.getWorkOrderExtendFieldThreeName())
                .workOrderExtendFieldFourName(workOrderEntity.getWorkOrderExtendFieldFourName())
                .workOrderExtendFieldFiveName(workOrderEntity.getWorkOrderExtendFieldFiveName())
                .workOrderExtendFieldSixName(workOrderEntity.getWorkOrderExtendFieldSixName())
                .workOrderExtendFieldSevenName(workOrderEntity.getWorkOrderExtendFieldSevenName())
                .workOrderExtendFieldEightName(workOrderEntity.getWorkOrderExtendFieldEightName())
                .workOrderExtendFieldNineName(workOrderEntity.getWorkOrderExtendFieldNineName())
                .workOrderExtendFieldTenName(workOrderEntity.getWorkOrderExtendFieldTenName())
                .workOrderMaterialExtendFieldOneName(workOrderEntity.getWorkOrderMaterialExtendFieldOneName())
                .workOrderMaterialExtendFieldTwoName(workOrderEntity.getWorkOrderMaterialExtendFieldTwoName())
                .workOrderMaterialExtendFieldThreeName(workOrderEntity.getWorkOrderMaterialExtendFieldThreeName())
                .workOrderMaterialExtendFieldFourName(workOrderEntity.getWorkOrderMaterialExtendFieldFourName())
                .workOrderMaterialExtendFieldFiveName(workOrderEntity.getWorkOrderMaterialExtendFieldFiveName())
                .workOrderMaterialExtendFieldSixName(workOrderEntity.getWorkOrderMaterialExtendFieldSixName())
                .workOrderMaterialExtendFieldSevenName(workOrderEntity.getWorkOrderMaterialExtendFieldSevenName())
                .workOrderMaterialExtendFieldEightName(workOrderEntity.getWorkOrderMaterialExtendFieldEightName())
                .workOrderMaterialExtendFieldNineName(workOrderEntity.getWorkOrderMaterialExtendFieldNineName())
                .workOrderMaterialExtendFieldTenName(workOrderEntity.getWorkOrderMaterialExtendFieldTenName())
                //.planDays()
                .originalWorkOrderNumber(workOrderEntity.getOriginalWorkOrderNumber())
                .customerName(workOrderEntity.getCustomerName())
                .customerCode(workOrderEntity.getCustomerCode())
                .customerMaterialCode(workOrderEntity.getCustomerMaterialCode())
                .customerMaterialName(workOrderEntity.getCustomerMaterialName())
                .finishCount(workOrderEntity.getFinishCount())
                .productCount(workOrderEntity.getProductCount())
                .pendentQuantity(workOrderEntity.getPendentQuantity())
                .workOrderPlanList(workOrderEntity.getWorkOrderPlanList())
                .build();
    }
}
