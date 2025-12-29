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
public class MaintainRecordExportDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "关联工位")
    private String fname;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "维修时间")
    private Date createTime;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线")
    private String lineName;

    /**
     * 维修定义名称
     */
    @ExcelProperty(value = "维修项目")
    private String maintainName;


    /**
     * 维修定义类型
     */
    @ExcelProperty(value = "维修类型")
    private String maintainTypeName;

    /**
     * 故障类型
     */
    @ExcelProperty(value = "问题类别")
    private String faultTypeName;

    /**
     * CreateBy
     */
    @ExcelProperty(value = "质检员")
    private String createByName;

    /**
     * 关联上报位置id
     */
    @ExcelIgnore
    private Integer fid;

}
