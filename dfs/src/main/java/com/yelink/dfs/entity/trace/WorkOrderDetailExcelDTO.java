package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderDetailExcelDTO {

    /**
     * 工单名称
     */
    @ExcelProperty(value = "工单名称", order = 0)
    private String workOrderName;

    /**
     * 工单号
     */
    @ExcelProperty(value = "工单号", order = 1)
    private String workOrderNumber;

    /**
     * 工单状态
     */
    @ExcelProperty(value = "工单状态", order = 2)
    private String stateName;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称", order = 3)
    private String materialName;

    /**
     * 物料编号
     */
    @ExcelProperty(value = "物料编号", order = 4)
    private String materialCode;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量", order = 5)
    private Double planQuantity;

    /**
     * 销售订单号，用逗号隔开
     */
    @ExcelProperty(value = "关联销售订单号", order = 6)
    private String saleOrderNumber;

    /**
     * 订单号，用逗号隔开
     */
    @ExcelProperty(value = "关联生产订单号", order = 7)
    private String productOrderNumber;

    /**
     * 计划员真实姓名
     */
    @ExcelProperty(value = "计划员", order = 8)
    private String magNickname;
    /**
     * 计划员手机号
     */
    @ExcelProperty(value = "计划员联系方式", order = 9)
    private String magPhone;

    /**
     * 单据类型
     */
    @ExcelProperty(value = "单据类型", order = 10)
    private String orderTypeName;

    /**
     * 业务类型
     */
    @ExcelProperty(value = "业务类型", order = 11)
    private String businessTypeName;

    /**
     * 工单创建时间
     */
    @ExcelProperty(value = "工单创建时间", order = 12)
    private Date createDate;

    /**
     * 开始时间
     */
    @ExcelProperty(value = "计划开始时间", order = 13)
    private Date startDate;

    /**
     * 截止时间
     */
    @ExcelProperty(value = "计划完成时间", order = 14)
    private Date endDate;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "制造单元名称", order = 15)
    private String lineName;

    /**
     * 优先级
     */
    @ExcelProperty(value = "优先级", order = 16)
    private String priority;

    /**
     * 已完成数量
     */
    @ExcelProperty(value = "完成数量", order = 17)
    private Double finishCount;

    /**
     * 不合格量
     */
    @ExcelProperty(value = "不合格数量", order = 18)
    private Double unqualified;

    /**
     * 实际开始时间
     */
    @ExcelProperty(value = "实际开始时间", order = 19)
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @ExcelProperty(value = "实际完成时间", order = 20)
    private Date actualEndDate;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注", order = 21)
    private String remark;

}
