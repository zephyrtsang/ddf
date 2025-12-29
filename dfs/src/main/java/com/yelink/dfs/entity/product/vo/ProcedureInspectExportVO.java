package com.yelink.dfs.entity.product.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工序检验项导出
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectExportVO {

    /**
     * 检验代号
     */
    @ExcelProperty(value = "检验代号")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @ExcelProperty(value = "检验项目")
    private String inspectionName;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态")
    private String statusName;

    /**
     * 检验标准
     */
    @ExcelProperty(value = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @ExcelProperty(value = "检验仪器")
    private String inspectionInstrument;

    /**
     * 数据类型名称
     */
    @ExcelProperty(value = "数据类型")
    private String dataTypeName;


    /**
     * 检验类型
     */
    @ExcelProperty(value = "检验类型")
    private String inspectTypeName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "修改时间")
    private Date updateTime;

    /**
     * 修改人
     */
    @ExcelProperty(value = "修改人")
    private String updateBy;

    /**
     * 检验项目组编码
     */
    @ExcelProperty(value = "检验项目组编码")
    private String groupCode;

    /**
     * 检验项目组名称
     */
    @ExcelProperty(value = "检验项目组名称")
    private String groupName;
}
