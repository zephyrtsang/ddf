package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitRelationInsertDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 工单导入传输数据对象
 *
 * @author xiong
 * @Date 2021/12/15 16:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderExcelDTO {


    /**
     * 工单号
     */
    @ExcelProperty("工单编号*")
    private String workOrderNumber;

    /**
     * 物料编号
     */
    @ExcelProperty("物料编码*")
    private String materialCode;

    @ExcelIgnore
    private String materialName;

    /**
     * 规格单位
     */
    @ExcelProperty("单位")
    private String unit;


    /**
     * 制造单元id
     */
    @ExcelIgnore
    private Integer lineId;


    /**
     * 制造单元编码
     */
    @ExcelIgnore
    private String lineCode;

    /**
     * 制造单元名称
     */
    @ExcelProperty("制造单元名称")
    private String lineName;

    /**
     * 工序名称
     * 可能多个,多个逗号分割
     */
    @ExcelProperty("工序名称")
    private String procedureName;
    /**
     * 关联工艺工序
     */
    @ExcelIgnore
    List<CraftProcedureEntity> relateCraftProcedures;
    /**
     * 工作中心ID
     */
    @ExcelIgnore
    private Integer workCenterId;


    /**
     * 计划数量
     */
    @ExcelProperty("计划数量*")
    private Double planQuantity;

    /**
     * 计划开始时间
     */
    @ExcelProperty("计划开始时间*")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;

    /**
     * 计划完成时间
     */
    @ExcelProperty("计划完成时间*")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;


    /**
     * 关联订单类型
     */
    @ExcelProperty("关联订单类型")
    private String relatedOrderType;

    /**
     * 关联订单编码
     */
    @ExcelProperty("关联订单编码")
    private String relatedOrder;

    /**
     * 关联的销售订单物料行号
     */
    @ExcelProperty("关联的销售订单物料行号")
    private Integer relatedSaleOrderMaterialLineNumber;

    /**
     * 关联的生产订单物料行号
     */
    @ExcelProperty("关联的生产订单物料行号")
    private Integer relatedProductOrderMaterialLineNumber;


    /**
     * 工单创建时间
     */
    @ExcelProperty("工单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;


    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    /**
     * 工单状态
     */
    @ExcelIgnore
    private Integer state;

    /**
     * 派工状态
     */
    @ExcelIgnore
    private String assignmentState;

    /**
     * 派工状态名称
     */
    @ExcelProperty("派工状态")
    private String assignmentStateName;

    /**
     * 工单修改时间
     */
    @ExcelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;


    /**
     * 工作中心名称
     */
    @ExcelProperty("工作中心*")
    private String workCenterName;

    /**
     * 工单状态名称
     */
    @ExcelProperty("状态*")
    private String stateName;


    /**
     * 班组id
     */
    @ExcelIgnore
    private Integer teamId;

    /**
     * 班组名称
     */
    @ExcelProperty("班组名称")
    private String teamName;


    @ExcelIgnore
    List<Integer> relevanceTeamIds;

    /**
     * 工单关联班组名称
     */
    @ExcelProperty("关联班组名称")
    private String relevanceTeamNames;

    /**
     * 管理设备名称ID
     */
    @ExcelIgnore
    List<Integer> relevanceDeviceIds;
    /**
     * 工单关联设备名称
     */
    @ExcelProperty("关联设备名称")
    private String relevanceDeviceNames;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    /**
     * 客户物料编码
     */
    @ExcelProperty(value = "客户物料编码")
    private String customerMaterialCode;

    @ExcelProperty(value = "客户物料名称")
    private String customerMaterialName;

    @ExcelProperty(value = "客户物料规格")
    private String customerSpecification;


    /**
     * 是否更新（TRUE ：更新； FALSE: 新增）
     */
    @ExcelIgnore
    private Boolean isUpdate;

    /**
     * 设备名称
     */
    @ExcelProperty("设备名称")
    private String deviceName;

    /**
     * 关联的生产基本单元列表
     */
    @ExcelIgnore
    private List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits;

    /**
     * 设备名称
     */
    @ExcelProperty("工艺编码")
    private String craftCode;
    @ExcelIgnore
    private Integer craftId;

    /**
     * 单据类型
     */
    @ExcelProperty(value = {"工单类型", "单据类型"})
    private String orderTypeName;
    @ExcelIgnore
    private String orderType;
    @ExcelIgnore
    private String businessType;

    @ExcelProperty(value = "客户编码")
    private String customerCode;

    @ExcelProperty(value = "客户名称")
    private String customerName;
    /**
     * 包装方案编码
     */
    @ExcelProperty(value = "包装方案")
    private String packageSchemeCode;
    /**
     * 计划批数
     */
    @ExcelProperty(value = "计划批数")
    private Double plannedBatches;
    /**
     * 每批计划数
     */
    @ExcelProperty(value = "每批计划数")
    private Double plansPerBatch;

    /**
     * 工单拓展字段1
     */
    @ExcelProperty(value = {"工单拓展字段1", "工单扩展字段1"})
    private String workOrderExtendFieldOne;
    /**
     * 工单拓展字段2
     */
    @ExcelProperty(value = {"工单拓展字段2", "工单扩展字段2"})
    private String workOrderExtendFieldTwo;
    /**
     * 工单拓展字段3
     */
    @ExcelProperty(value = {"工单拓展字段3", "工单扩展字段3"})
    private String workOrderExtendFieldThree;
    /**
     * 工单拓展字段4
     */
    @ExcelProperty(value = {"工单拓展字段4", "工单扩展字段4"})
    private String workOrderExtendFieldFour;
    /**
     * 工单拓展字段5
     */
    @ExcelProperty(value = {"工单拓展字段5", "工单扩展字段5"})
    private String workOrderExtendFieldFive;

    /**
     * 工单拓展字段6
     */
    @ExcelProperty(value = {"工单拓展字段6", "工单扩展字段6"})
    private String workOrderExtendFieldSix;
    /**
     * 工单拓展字段7
     */
    @ExcelProperty(value = {"工单拓展字段7", "工单扩展字段7"})
    private String workOrderExtendFieldSeven;
    /**
     * 工单拓展字段8
     */
    @ExcelProperty(value = {"工单拓展字段8", "工单扩展字段8"})
    private String workOrderExtendFieldEight;
    /**
     * 工单拓展字段9
     */
    @ExcelProperty(value = {"工单拓展字段9", "工单扩展字段9"})
    private String workOrderExtendFieldNine;
    /**
     * 工单拓展字段10
     */
    @ExcelProperty(value = {"工单拓展字段10", "工单扩展字段10"})
    private String workOrderExtendFieldTen;
    /**
     * 工单物料拓展字段1
     */
    @ExcelProperty(value = {"工单物料拓展字段1", "工单物料扩展字段1"})
    private String workOrderMaterialExtendFieldOne;
    /**
     * 工单物料拓展字段2
     */
    @ExcelProperty(value = {"工单物料拓展字段2", "工单物料扩展字段2"})
    private String workOrderMaterialExtendFieldTwo;
    /**
     * 工单物料拓展字段3
     */
    @ExcelProperty(value = {"工单物料拓展字段3", "工单物料扩展字段3"})
    private String workOrderMaterialExtendFieldThree;
    /**
     * 工单物料拓展字段4
     */
    @ExcelProperty(value = {"工单物料拓展字段4", "工单物料扩展字段4"})
    private String workOrderMaterialExtendFieldFour;
    /**
     * 工单物料拓展字段5
     */
    @ExcelProperty(value = {"工单物料拓展字段5", "工单物料扩展字段5"})
    private String workOrderMaterialExtendFieldFive;
    /**
     * 工单物料拓展字段6
     */
    @ExcelProperty(value = {"工单物料拓展字段6", "工单物料扩展字段6"})
    private String workOrderMaterialExtendFieldSix;
    /**
     * 工单物料拓展字段7
     */
    @ExcelProperty(value = {"工单物料拓展字段7", "工单物料扩展字段7"})
    private String workOrderMaterialExtendFieldSeven;
    /**
     * 工单物料拓展字段8
     */
    @ExcelProperty(value = {"工单物料拓展字段8", "工单物料扩展字段8"})
    private String workOrderMaterialExtendFieldEight;
    /**
     * 工单物料拓展字段9
     */
    @ExcelProperty(value = {"工单物料拓展字段9", "工单物料扩展字段9"})
    private String workOrderMaterialExtendFieldNine;
    /**
     * 工单物料拓展字段10
     */
    @ExcelProperty(value = {"工单物料拓展字段10", "工单物料扩展字段10"})
    private String workOrderMaterialExtendFieldTen;

    /**
     * 业务单元编码
     */
    @ExcelProperty("业务单元编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @ExcelIgnore
    private String businessUnitName;

    /**
     * 设备id
     */
    @ExcelIgnore
    private Integer deviceId;

    @ExcelProperty(value = "导入结果")
    private String importResult;

}
