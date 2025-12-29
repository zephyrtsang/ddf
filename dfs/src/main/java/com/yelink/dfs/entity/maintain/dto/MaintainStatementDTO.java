package com.yelink.dfs.entity.maintain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainStatementDTO {
    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称",order = 6)
    private String materialName;

    /**
     * 工单名称
     */
    @ExcelProperty(value = "工单名称",order = 4)
    private String workOrderName;
    /**
     * 工厂型号
     */
    @ExcelProperty(value = "工厂型号",order = 8)
    private String factoryModel;
    /**
     * 关联生产订单
     */
    @ExcelProperty(value = "关联生产订单",order = 2)
    private String productOrderNumber;
    /**
     * 关联销售订单
     */
    @ExcelProperty(value = "关联销售订单",order = 3)
    private String saleOrderNumber;

    /**
     * 物料规格
     */
    @ExcelProperty(value = "物料规格",order = 7)
    private String standard;
    /**
     * 上报日期
     */
    @ExcelProperty(value = "上报日期",order = 13)
    private String date;
    
    /**
     * 工单号
     */
    @ExcelProperty(value = "生产工单号",order = 1)
    private String workOrder;

    @ExcelIgnore
    private Integer lineId;
    
    
    /**
     * 制造单元名称
     */
    @ExcelProperty(value = "制造单元名称",order = 9)
    private String lineName;

    @ExcelIgnore
    private Integer fid;

    /**
     * 维修工位
     */
    @ExcelProperty(value = "工位名称",order = 10)
    private String fname;

    /**
     * 物料编号
     */
    @ExcelProperty(value = "物料编码",order = 5)
    private String materialCode;

    /**
     * 完成数量
     */
    @ExcelProperty(value = "完成数量",order = 11)
    private Double finishCount;

    /**
     * 维修数量
     */
    @ExcelProperty(value = "维修数量",order = 12)
    private Integer maintainCount;



}
