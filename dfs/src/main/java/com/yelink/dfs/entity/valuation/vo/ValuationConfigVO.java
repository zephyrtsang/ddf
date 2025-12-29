package com.yelink.dfs.entity.valuation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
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
public class ValuationConfigVO {

    @Schema(description = "配置id")
    @OpLogField(name = "配置id", isKey = true)
    private Integer id;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @OpLogField(name = "物料编码")
    private String materialCode;


    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @OpLogField(name = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @OpLogField(name = "物料规格")
    private String materialStandard;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @OpLogField(name = "工艺工序id")
    private Integer craftProcedureId;


    @Schema(description = "工序id")
    @OpLogField(name = "工序id")
    private Integer procedureId;

    @Schema(description = "工序名称")
    @OpLogField(name = "工序名称")
    private String procedureName;

    @Schema(description = "工艺id")
    @OpLogField(name = "工艺id")
    private Integer craftId;

    @Schema(description = "工艺编码")
    @OpLogField(name = "工艺编码")
    private String craftCode;

    @Schema(description = "工艺名称")
    @OpLogField(name = "工艺名称")
    private String craftName;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @Schema(description = "计价类型：material-物料, procedure-工序")
    private String valuationType;
    @Schema(description = "计价类型名称")
    @OpLogField(name = "计价类型名称")
    private String valuationTypeName;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @Schema(description = "计价方式：duration-计时, count-计件")
    private String valuationMethod;
    @Schema(description = "计价方式名称")
    @OpLogField(name = "计价方式名称")
    private String valuationMethodName;

    @Schema(description = "计算方式： AUTO-自动计算, MANUAL-接口导入")
    private ValuationCalMethodEnum calMethod;
    @Schema(description = "计算方式名称")
    @OpLogField(name = "计算方式名称")
    private String calMethodName;
    public String getCalMethodName() {
        return calMethod == null ? null : calMethod.getName();
    }

    /**
     * 单价: 元/件  或 元/h
     */
    @Schema(description = "单价")
    @OpLogField(name = "单价")
    private BigDecimal unitPrice;

    /**
     * @see ValuationConfigStateEnum
     * 配置状态:
     */
    @Schema(description = "状态: 0-失效, 1-生效")
    private Integer state;
    @Schema(description = "状态名称")
    @OpLogField(name = "状态名称")
    private String stateName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;
    @Schema(description = "创建人昵称")
    private String createByName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;
    @Schema(description = "更新人昵称")
    private String updateByName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "修改时间")
    private Date updateTime;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    @OpLogField(name = "备注")
    private String remark;

    @Schema(description = "方案名称")
    @OpLogField(name = "方案名称")
    private String customizeName;

    @Schema(description = "扩展字段1")
    @OpLogField(name = "扩展字段1")
    private String extendFieldOne;

    @Schema(description = "扩展字段2")
    @OpLogField(name = "扩展字段2")
    private String extendFieldTwo;

    @Schema(description = "扩展字段3")
    @OpLogField(name = "扩展字段3")
    private String extendFieldThree;
}
