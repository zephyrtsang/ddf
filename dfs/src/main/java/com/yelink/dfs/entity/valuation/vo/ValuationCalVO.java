package com.yelink.dfs.entity.valuation.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfs.constant.valuation.ValuationCalStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValuationCalVO {

    @ExcelIgnore
    private Integer id;

    /**
     * 工资配置id
     */
    @ExcelIgnore
    private Integer valuationConfigId;

    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty("物料名称")
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @ExcelProperty("物料规格")
    @Schema(description = "物料规格")
    private String materialStandard;

    @ExcelIgnore
    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @ExcelIgnore
    private String valuationType;
    @ExcelProperty("计价类型")
    private String valuationTypeName;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @ExcelIgnore
    private String valuationMethod;
    @ExcelProperty("计价方式")
    private String valuationMethodName;

    /**
     * @see ValuationCalStateEnum
     * 工资状态:
     */
    @ExcelIgnore
    private Integer state;
    @ExcelProperty("状态")
    private String stateName;

    /**
     * 单价: 元/件  或 元/h
     */
    @ExcelProperty("单价")
    private BigDecimal unitPrice;
    @ExcelIgnore
    private BigDecimal auditUnitPrice;

    /**
     * 算出的数量
     */
    @ExcelProperty("生产件数")
    private BigDecimal calCount;

    /**
     * 算出的时长: h
     */
    @ExcelProperty("生产时长")
    private BigDecimal calDurationH;

    /**
     * 审核的数量
     */
    @ExcelProperty("审核件数")
    private BigDecimal auditCount;

    /**
     * 审核的时长: h
     */
    @ExcelProperty("审核时长")
    private BigDecimal auditDurationH;

    /**
     * 工资： 审核后计算出来的
     */
    @ExcelProperty("工资总计")
    private BigDecimal valuation;

    /**
     * 审核时间
     */
    @ExcelIgnore
    private Date auditTime;

    /**
     * 审核
     */
    @ExcelIgnore
    private String auditor;
    @ExcelProperty("审核人")
    private String auditorName;

    /**
     * 用户名
     */
    @ExcelIgnore
    private String username;
    @ExcelProperty("用户名")
    private String userNickname;

    /**
     * 记录日期
     */
    @ExcelProperty("日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @ExcelProperty("工序名称")
    private String procedureName;

    /**
     * 创建人
     */
    @ExcelIgnore
    private String createBy;
    @ExcelIgnore
    private String createByName;

    /**
     * 更新人
     */
    @ExcelIgnore
    private String updateBy;
    @ExcelIgnore
    private String updateByName;

    /**
     * 创建时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    /**
     * 工作中心id
     */
    @ExcelIgnore
    private Integer workCenterId;
    @ExcelProperty("工作中心")
    private String workCenterName;

    /**
     * 产线id
     */
    @ExcelIgnore
    private Integer lineId;
    @ExcelIgnore
    private String lineName;

    /**
     * 设备id
     */
    @ExcelIgnore
    private String deviceId;
    @ExcelIgnore
    private String deviceName;

    /**
     * 班组id
     */
    @ExcelIgnore
    private String teamId;
    @ExcelIgnore
    private String teamName;

    /**
     * 工艺工序id
     */
    @ExcelIgnore
    private Integer craftProcedureId;

    @ExcelIgnore
    private Integer procedureId;

    /**
     * 工艺
     */
    @ExcelIgnore
    private Integer craftId;
    @ExcelIgnore
    private String craftName;

    /**
     * 车间
     */
    @ExcelIgnore
    private Integer gid;
    @ExcelIgnore
    private String gname;

    @ExcelIgnore
    private String customizeName;
}
