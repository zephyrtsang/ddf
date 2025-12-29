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
public class PurchaseRequestExcelDTO {

    /**
     * 采购需求单号
     */
    @ExcelProperty(value = "采购需求单号")
    private String requestNum;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态")
    private String stateName;


    /**
     * 创建人姓名
     */
    @ExcelProperty(value = "创建人")
    private String createByNickname;

    /**
     * 审核人名字
     */
    @ExcelProperty(value = "审批人")
    private String approverName;


    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "修改时间")
    private Date updateTime;
    
}
