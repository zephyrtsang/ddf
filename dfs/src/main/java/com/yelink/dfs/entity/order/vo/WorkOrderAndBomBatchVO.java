package com.yelink.dfs.entity.order.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.vo.ProcedureImportVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 【中山泛华】批量导出工单以及BOM信息 VO
 * @author liangyurong
 * @date 2022-9-28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderAndBomBatchVO {
    /**
     * 工单名称
     */
    @ExcelProperty(value = "工单名称")
    private String workOrderName;
    /**
     * 工单号
     */
    @ExcelProperty(value = "工单号")
    private String workOrderNumber;
    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;
    /**
     * 物料编号
     */
    @ExcelProperty(value = "物料编号")
    private String materialCode;
    /**
     * 计划数量
     */
    @ExcelProperty(value = "数量")
    private Double planQuantity;
    /**
     * 规格单位（单位）
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 物料规格（不在工单表，物料表的standard）
     */
    @ExcelProperty(value = "物料规格")
    private String materialStandard;
    /**
     * 关联生产订单号，用逗号隔开
     */
    @ExcelProperty(value = "关联生产订单号")
    private String orderNumber;
    /**
     * 关联销售订单号，用逗号隔开
     */
    @ExcelProperty(value = "关联销售订单号")
    private String saleOrderNumber;
    /**
     * 计划员真实姓名
     */
    @ExcelProperty(value = "计划员")
    private String magNickname;
    /**
     * 计划员手机号
     */
    @ExcelProperty(value = "计划员联系方式")
    private String magPhone;
    /**
     * 单据类型
     */
    @ExcelProperty(value = "单据类型")
    private String orderTypeName;
    /**
     * 业务类型
     */
    @ExcelProperty(value = "业务类型")
    private String businessTypeName;
    /**
     * 创建时间
     */
    @ExcelProperty(value = "工单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;
    /**
     * 计划开始时间
     */
    @ExcelProperty(value = "计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;
    /**
     * 计划完成时间
     */
    @ExcelProperty(value = "计划完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;
    /**
     * 制造单元名称
     */
    @ExcelProperty(value = "制造单元名称")
    private String lineName;
    /**
     * 工单完成定义
     */
   /* @ExcelProperty(value = "工单完成定义")
    private Double actualQuantity;*/
    /**
     * 工单状态名称 0-创建 1-发放 2-完成 3-关闭 4-取消 （WorkOrderStateEnum转字符串）
     */
    @ExcelProperty(value = "工单状态")
    private String stateName;
    /**
     * 优先级
     */
    @ExcelProperty(value = "优先级")
    private String priority;
    /**
     * 已完成数量
     */
    @ExcelProperty(value = "完成数量")
    private Double finishCount;
    /**
     * 不合格数量
     */
    @ExcelProperty(value = "不合格数量")
    private Double unqualified;
    /**
     * 实际开始时间
     */
    @ExcelProperty(value = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;
    /**
     * 实际结束时间
     */
    @ExcelProperty(value = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;
    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;
    /**
     * 客户物料编码
     */
    @ExcelProperty(value = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @ExcelProperty(value = "客户物料名称")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @ExcelProperty(value = "客户物料规格")
    private String customerSpecification;

    /**
     * 物料当前库存
     */
    @ExcelProperty(value = "物料当前库存")
    private Double currentInventory;

    /**
     * 业务单元编码
     */
    @ExcelProperty("业务单元编码")
    private String businessUnitCode;
    /**
     * 业务单元名称
     */
    @ExcelProperty("业务单元名称")
    private String businessUnitName;

    /**
     * bom物料vo列表
     */
    @ExcelIgnore
    private List<BomMaterialVO> bomMaterialVos;

    /**
     * 工序信息
     */
    @ExcelIgnore
    private List<ProcedureImportVO> procedureImportVOS;

    /**
     * 批次信息
     */
    @ExcelIgnore
    private List<WorkOrderAndBarCodeVO> workOrderAndBarCodeVOS;
}
