package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.common.sort.SortDTO;
import com.yelink.dfscommon.dto.MaterialEntityOpenSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderOpenSelectDTO {
    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;
    /**
     * 多个工单编号
     */
    @Schema(description = "多个工单编号")
    private List<String> workOrderNumbers;
    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    private String workOrderName;
    /**
     * 状态
     */
    @Schema(description = "状态 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消")
    private String state;

    /**
     * 派工状态（toBeAssigned  未派工  assigned 已派工）
     */
    @Schema(description = "派工状态")
    private String assignmentState;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;
    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * 创建开始时间
     */
    @Schema(description = "创建开始时间")
    private String startTime;
    /**
     * 创建结束时间
     */
    @Schema(description = "创建结束时间")
    private String endTime;
    /**
     * 计划开始时间
     */
    @Schema(description = "计划开始时间")
    private String planStartTime;
    /**
     * 计划结束时间
     */
    @Schema(description = "计划结束时间")
    private String planEndTime;
    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    private String actualStartTime;
    /**
     * 实际结束时间
     */
    @Schema(description = "实际结束时间")
    private String actualEndTime;
    /**
     * 计划完成开始时间
     */
    @Schema(description = "计划完成开始时间")
    private String planCompleteStartTime;
    /**
     * 计划完成结束时间
     */
    @Schema(description = "计划完成结束时间")
    private String planCompleteEndTime;
    /**
     * 实际完成开始时间
     */
    @Schema(description = "实际完成开始时间")
    private String actualCompleteStartTime;
    /**
     * 实际完成结束时间
     */
    @Schema(description = "实际完成结束时间")
    private String actualCompleteEndTime;
    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private String lineId;
    /**
     * 产线编号
     */
    @Schema(description = "产线编号 (多个逗号分割)")
    private String lineCodes;
    /**
     * 工作中心id (多个逗号分割)
     */
    @Schema(description = "工作中心id (多个逗号分割)")
    private String workCenterId;
    /**
     * 分页参数
     */
    @Schema(description = "分页参数")
    private Integer current;
    /**
     * 分页参数
     */
    @Schema(description = "分页参数")
    private Integer size;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    private String saleOrderNumber;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号（精准匹配）")
    private String fullSaleOrderNumber;

    /**
     * 执行状态
     */
    @Schema(description = "执行状态")
    private String executionStatus;

    /**
     * 更新开始时间
     */
    @Schema(description = "更新开始时间")
    private String updateStartTime;
    /**
     * 更新结束时间
     */
    @Schema(description = "更新结束时间")
    private String updateEndTime;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 进度（完成率）
     */
    @Schema(description = "进度（完成率）")
    private String completionRate;

    private List<SortDTO> sortList;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    private String productOrderNumber;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称，多个工序按英文逗号分隔")
    private String procedureNames;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntityOpenSelectDTO materialFields;

    /**
     * 是否支持作业工单
     */
    @Schema(description = "是否支持作业工单")
    private Boolean isAssignment;

    /**
     * 排产状态(0-不可排,1-待排产,2-已排产)
     */
    @Schema(description = "排产状态(0-不可排,1-待排产,2-已排产)")
    private Integer planState;

    /**
     * 工作中心基本生产单元类型
     */
    @Schema(description = "工作中心基本生产单元类型")
    private String workCenterType;

    /**
     * 排程顺序
     */
    @Schema(description = "排程顺序")
    private Integer schedulingSequence;

    /**
     * 工序编码
     */
    @Schema(description = "工序编码")
    private String procedureCode;

    /**
     * 班组id（逗号隔开）
     */
    @Schema(description = "班组id（逗号隔开）")
    private String teamIds;

    /**
     * 班组成员账号
     */
    @Schema(description = "班组成员账号")
    private String memberName;

    /**
     * 工艺工序ids
     *
     * @param
     * @return
     */
    @Schema(description = "工艺工序Ids")
    private List<Integer> craftProcedureIds;

    /**
     * 多个生产订单id
     */
    @Schema(description = "多个生产订单id")
    private List<Integer> productOrderIds;

    /**
     * 状态 多个逗号分割
     */
    @Schema(description = "状态 多个逗号分割")
    private String states;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;

    /**
     * 设备编码
     */
    @Schema(description = "设备编码s")
    private String deviceCode;
    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

    @Schema(description = "是否已打印")
    private Boolean isPrint;

    @Schema(description = "领料状态名称")
    private String pickingStateName;

    @Schema(description = "关联资源id，多个按英文逗号分隔")
    private String relevanceResourceIds;

    @Schema(description = "关联资源类型(line-制造单元 team-班组 device-设备)")
    private String relevanceResourceType;

    @Schema(description = "投产检查结果(true--通过  false--不通过)")
    private Boolean investCheckResult;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

    /**
     * 排程状态
     */
    @Schema(description = "排程状态,0-不可排\n" +
            "1-待排产\n" +
            "2-已排产\n" +
            "3-已完成")
    private Integer schedulingState;

    /**
     * 工单拓展字段1
     */
    @Schema(description = "工单拓展字段1")
    private String workOrderExtendFieldOne;
    /**
     * 工单拓展字段2
     */
    @Schema(description = "工单拓展字段2")
    private String workOrderExtendFieldTwo;
    /**
     * 工单拓展字段3
     */
    @Schema(description = "工单拓展字段3")
    private String workOrderExtendFieldThree;
    /**
     * 工单拓展字段4
     */
    @Schema(description = "工单拓展字段4")
    private String workOrderExtendFieldFour;
    /**
     * 工单拓展字段5
     */
    @Schema(description = "工单拓展字段5")
    private String workOrderExtendFieldFive;

    /**
     * 工单拓展字段6
     */
    @Schema(description = "工单拓展字段6")
    private String workOrderExtendFieldSix;
    /**
     * 工单拓展字段7
     */
    @Schema(description = "工单拓展字段7")
    private String workOrderExtendFieldSeven;
    /**
     * 工单拓展字段8
     */
    @Schema(description = "工单拓展字段8")
    private String workOrderExtendFieldEight;
    /**
     * 工单拓展字段9
     */
    @Schema(description = "工单拓展字段9")
    private String workOrderExtendFieldNine;
    /**
     * 工单拓展字段10
     */
    @Schema(description = "工单拓展字段10")
    private String workOrderExtendFieldTen;
    /**
     * 工单物料拓展字段1
     */
    @Schema(description = "工单物料拓展字段1")
    private String workOrderMaterialExtendFieldOne;
    /**
     * 工单物料拓展字段2
     */
    @Schema(description = "工单物料拓展字段2")
    private String workOrderMaterialExtendFieldTwo;
    /**
     * 工单物料拓展字段3
     */
    @Schema(description = "工单物料拓展字段3")
    private String workOrderMaterialExtendFieldThree;
    /**
     * 工单物料拓展字段4
     */
    @Schema(description = "工单物料拓展字段4")
    private String workOrderMaterialExtendFieldFour;
    /**
     * 工单物料拓展字段5
     */
    @Schema(description = "工单物料拓展字段5")
    private String workOrderMaterialExtendFieldFive;
    /**
     * 工单物料拓展字段6
     */
    @Schema(description = "工单物料拓展字段6")
    private String workOrderMaterialExtendFieldSix;
    /**
     * 工单物料拓展字段7
     */
    @Schema(description = "工单物料拓展字段7")
    private String workOrderMaterialExtendFieldSeven;
    /**
     * 工单物料拓展字段8
     */
    @Schema(description = "工单物料拓展字段8")
    private String workOrderMaterialExtendFieldEight;
    /**
     * 工单物料拓展字段9
     */
    @Schema(description = "工单物料拓展字段9")
    private String workOrderMaterialExtendFieldNine;
    /**
     * 工单物料拓展字段10
     */
    @Schema(description = "工单物料拓展字段10")
    private String workOrderMaterialExtendFieldTen;


}
