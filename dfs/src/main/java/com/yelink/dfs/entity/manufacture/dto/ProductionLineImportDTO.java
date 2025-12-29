package com.yelink.dfs.entity.manufacture.dto;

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
 * @author sunwu
 * @Date 2023/11/28 11:00
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class ProductionLineImportDTO {
    /**
     * 制造单元类型名称
     */
    @ExcelProperty("制造单元类型*")
    public String modelName;
    @ExcelIgnore
    private Integer modelId;

    /**
     * 工作中心名称
     */
    @ExcelProperty("工作中心")
    private String workCenterName;
    /**
     * 工作中心id
     */
    @ExcelIgnore
    private Integer workCenterId;


    @ExcelProperty("所属车间")
    public String gname;
    @ExcelIgnore
    private Integer gid;

//    @ExcelProperty("制造单元编号*")
    @ExcelProperty(value = {"制造单元编号*", "制造单元编号"})
    private String productionLineCode;

    @ExcelProperty("制造单元名称*")
    private String productionLineName;

    /**
     * 负责人真实姓名
     */
    @ExcelProperty("负责人*")
    private String magNickname;
    /**
     * 负责人账户
     */
    @ExcelIgnore
    private String magName;
    /**
     * 负责人电话
     */
    @ExcelIgnore
    private String magPhone;

    @ExcelProperty("控制校验级别")
    private String networkStatusName;
    /**
     * 控制校验级别：1-强、2-弱
     */
    @ExcelIgnore
    private Integer networkStatus;

    /**
     * 位置
     */
    @ExcelProperty("位置")
    private String place;

    /**
     * 是否计算oee
     */
    @ExcelProperty("是否计算oee")
    private String isCalOeeStr;
    /**
     * 是否计算oee, 默认为false
     */
    @ExcelIgnore
    private Boolean isCalOee;

    /**
     * 是否计算节拍
     */
    @ExcelProperty("是否计算节拍")
    private String isCalBeatStr;
    /**
     * 是否计算节拍, 默认为false
     */
    @ExcelIgnore
    private Boolean isCalBeat;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;

}
