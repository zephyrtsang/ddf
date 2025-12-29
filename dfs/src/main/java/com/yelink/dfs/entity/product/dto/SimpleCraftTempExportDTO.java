package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工艺模板导出对象
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SimpleCraftTempExportDTO {

    /**
     * 工艺编号
     */
    @ExcelProperty("工艺编号")
    private String craftCode;

    /**
     * 工艺名称
     */
    @ExcelProperty("工艺名称")
    private String craftName;

    /**
     * 工艺版本号
     */
    @ExcelProperty("工艺版本号")
    private String craftVersion;

    /**
     * 工艺描述
     */
    @ExcelProperty("工艺描述")
    private String craftDesc;

    /**
     * 工艺状态（1-创建 2-已审核 3-已批准 4-发放）
     */
    @ExcelProperty("工艺状态")
    private String stateName;

    @ExcelProperty("生产状态")
    private String productionStateName;

    /**
     * 更新时间
     */
    @ExcelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @ExcelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 创建人中文名
     */
    @ExcelProperty("创建人")
    private String createByNickname;

    /**
     * 修改人中文名
     */
    @ExcelProperty("修改人")
    private String updateByNickname;

    /**
     * 审核人名字
     */
    @ExcelProperty("审核人")
    private String approverName;

    /**
     * 编制人中文名
     */
    @ExcelProperty("编制人")
    private String editorName;

    /**
     * 审批状态名称
     */
    @ExcelProperty("审批状态")
    private String approvalStatusName;


}
