package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.converter.DateConverter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @description: 导入方式添加的用户信息
 * @author: shuang
 * @time: 2022/10/21
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class UserImportDTO {


    /**
     *26个英文字母或者下划线，点或者中隔线隔开
     */
    @ExcelProperty("用户名*")
    private String username;


    /**
     * 1、不能有特殊字符和数字；
     * 2、可以输入英文，可以有空格，可以输入英文名字中的点；
     * 3、可以输入汉字；
     * 4、中文英文不能同时出现；
     * 5、长度在1-20；
     */
    @ExcelProperty("用户姓名*")
    private String nickname;


    /**
     * 不为空则必须是整数字且不能小于0
     */
    @ExcelProperty("年龄")
    private Integer age;

    /**
     * 不为空则枚举：男、女
     */
    @ExcelProperty("性别")
    private String sexName;

    @ExcelIgnore
    private Integer sex;

    /**
     * 必须是系统已存在的角色名称，允许存在多个角色名称，用英文逗号隔开
     */
    @ExcelProperty("用户角色*")
    private String roleNames;

    @ExcelIgnore
    private List<Integer> roleIds;

    /**
     * 校验电话号码是11位的
     */
    @ExcelProperty("手机号*")
    private String phone;

    /**
     * 密码
     */
    @ExcelProperty("密码")
    private String password;

    /**
     * 不为空则数字、26个英文字母或者下划线，点或者中隔线隔开
     */
    @ExcelProperty("工号")
    private String workNumber;


    /**
     * 必须是系统已存在的部门名称，注意部门是有多级的，用“/”隔开区分
     */
    @ExcelProperty("部门名称*")
    private String departmentName;

    @ExcelIgnore
    private String departmentId;


    @ExcelProperty("微信号")
    private String wechat;


    @ExcelProperty("职务")
    private String post;

    @JsonFormat(pattern = "yyyy/MM/dd", timezone = "GMT+8")
    @ExcelProperty(value = "入职日期",converter = DateConverter.class)
    private Date entryDate;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("导入结果")
    private String importResult;

}
