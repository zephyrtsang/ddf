package com.yelink.dfs.entity.defect.dto;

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
public class DefectStatementDTO {


    /**
     * 工单号
     */
    @ExcelProperty(value = "生产工单号", order = 1)
    private String workOrder;
    
    @ExcelIgnore
    private Integer lineId;
    /**
     * 制造单元
     */
    @ExcelProperty(value = "制造单元名称", order = 2)
    private String lineName;
    
    @ExcelIgnore
    private Integer fid;
    /**
     * 上报工位
     */
    @ExcelProperty(value = "工位名称", order = 3)
    private String fname;
    /**
     * 物料编号
     */
    @ExcelProperty(value = "物料编号", order = 4)
    private String materialCode;
    /**
     * 完成数量
     */
    @ExcelProperty(value = "完成数量", order = 5)
    private Double finishCount;
    
    /**
     * 上报数量
     */
    @ExcelProperty(value = "上报数量", order = 6)
    private Integer reportCount;

    /**
     * 上报日期
     */
    @ExcelProperty(value = "上报日期", order = 7)
    private String date;

}
