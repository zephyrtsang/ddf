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
public class CraftExcelDTO {

    /**
     * 工艺编号
     */
    @ExcelProperty(value = "工艺编号")
    private String craftCode;

    /**
     * 工艺名称
     */
    @ExcelProperty(value = "工艺名称")
    private String name;

    /**
     * 描述
     */
    @ExcelProperty(value = "工艺描述")
    private String craftDesc;


    /**
     * 生产品物料编号
     */
    @ExcelProperty(value = "物料编号")
    private String materialCode;

    /**
     * 生产品名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;


    /**
     * 工艺状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 创建人中文名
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
