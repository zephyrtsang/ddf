package com.yelink.dfs.entity.management.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021/11/17 16:11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class PackageRecordExportDTO {

    /**
     * 工单编号
     */
    @ExcelProperty(value = "工单编号")
    private String workOrderNumber;

    /**
     * 产品S/N
     */
    @ExcelProperty(value = "产品S/N")
    private String productSn;

    /**
     * 操作类型
     */
    @ExcelProperty(value = "操作类型")
    private String packTypeName;

    /**
     * 包装层级
     */
    @ExcelProperty(value = "包装层级")
    private Integer packageLevel;

    /**
     * 容器S/N
     */
    @ExcelProperty(value = "容器S/N")
    private String containerSn;

    /**
     * 物料编号
     */
    @ExcelProperty(value = "物料编号")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 操作时间
     */
    @ExcelProperty(value = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 操作人
     */
    @ExcelProperty(value = "操作人")
    private String operatorName;


}
