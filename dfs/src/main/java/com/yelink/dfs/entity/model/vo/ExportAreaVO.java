package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 厂区导入导出
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExportAreaVO {

    @ExcelProperty("*厂区名称")
    private String aname;

    @ExcelProperty("厂区编码")
    private String acode;

    @ExcelProperty("位置")
    private String addr;

    @ExcelProperty("*负责人姓名")
    private String magNickname;

    @ExcelProperty("控制校验级别：强、弱")
    private String networkStatusName;
}
