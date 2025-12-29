package com.yelink.dfs.open.v2.customer.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 客户物料详情VO
 * @Date 2025-07-25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialDetailVO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    private String customerCode;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;

    /**
     * 状态(1-创建 2-生效 3-停用 4-废弃)
     */
    @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    private String customerMaterialStandard;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 价格
     */
    @Schema(description = "价格")
    private Double price;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    private String updateByName;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private String customerMaterialExtendFieldOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private String customerMaterialExtendFieldTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private String customerMaterialExtendFieldThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private String customerMaterialExtendFieldFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private String customerMaterialExtendFieldFive;

    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private String customerMaterialExtendFieldSix;

    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private String customerMaterialExtendFieldSeven;

    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private String customerMaterialExtendFieldEight;

    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private String customerMaterialExtendFieldNine;

    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private String customerMaterialExtendFieldTen;
}
