package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/8/23 16:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnqualifiedExportDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "关联工位")
    private String fname;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "质检时间")
    private Date recordDate;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线")
    private String lineName;

    /**
     * 不合格原因名字
     */
    @ExcelProperty(value = "不良项目")
    private String abnormalName;

    /**
     * 不良类型
     */
    @ExcelProperty(value = "不良类型")
    private String defectTypeName;

    /**
     * CreateBy
     */
    @ExcelProperty(value = "质检员")
    private String createByName;

    /**
     * 工位号
     */
    @ExcelIgnore
    private Integer fid;

}
