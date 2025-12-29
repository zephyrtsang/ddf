package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
public class ExportLineVO {

    @ExcelProperty("*制造单元类型名称")
    private String modelName;

    @ExcelProperty("车间名称")
    private String gname;

    @ExcelProperty("制造单元编号")
    private String productionLineCode;

    @ExcelProperty("*制造单元名称")
    private String productionLineName;

    @ExcelProperty("*负责人姓名")
    private String magNickname;

    @ExcelProperty("控制校验级别：强、弱")
    private String networkStatusName;

    @ExcelProperty("位置")
    private String place;

    @ExcelProperty("计算oee: 是、否")
    private String isCalOeeStr;

    @ExcelProperty("计算节拍: 是、否")
    private String isCalBeatStr;
}
