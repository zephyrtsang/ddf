package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 导入方式添加的部门信息
 * @author: shuang
 * @time: 2022/10/21
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentImportDTO {

    /**
     * 部门编码
     */
    @ExcelProperty("部门编码")
    private String departmentCode;

    /**
     * 1、不能有特殊字符和数字；
     * 2、可以输入英文，可以有空格，可以输入英文名字中的点；
     * 3、可以输入汉字；
     * 4、中文英文不能同时出现；
     * 5、长度在1-20；
     */
    @ExcelProperty("部门名称*")
    private String departmentName;

    /**
     * 负责人
     */
    @ExcelProperty("负责人")
    private String responsibleNickName;

    /**
     * 负责人
     */
    @ExcelIgnore
    private String responsibleUserName;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty("导入结果")
    private String importResult;

}
