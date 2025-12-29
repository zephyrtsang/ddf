package com.yelink.dfs.open.v2.code.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author Generated
 * @Description 条码扩展表实体类
 * @Date 2024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeExtendDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成品入库，0-否，1-是
     */
    @Schema(description = "是否成品入库，0-否，1-是")
    @TableField(value = "inner_extend_field_one")
    private String innerExtendFieldOne;

    /**
     * 入库状态，1-待入库，2-已入库
     */
    @Schema(description = "入库状态，1-待入库，2-已入库")
    @TableField(value = "inner_extend_field_two")
    private String innerExtendFieldTwo;

    /**
     * 内部扩展字段3
     */
    @Schema(description = "内部扩展字段3")
    @TableField(value = "inner_extend_field_three")
    private String innerExtendFieldThree;

    /**
     * 内部扩展字段4
     */
    @Schema(description = "内部扩展字段4")
    @TableField(value = "inner_extend_field_four")
    private String innerExtendFieldFour;

    /**
     * 内部扩展字段5
     */
    @Schema(description = "内部扩展字段5")
    @TableField(value = "inner_extend_field_five")
    private String innerExtendFieldFive;

    /**
     * 内部扩展字段6
     */
    @Schema(description = "内部扩展字段6")
    @TableField(value = "inner_extend_field_six")
    private String innerExtendFieldSix;

    /**
     * 内部扩展字段7
     */
    @Schema(description = "内部扩展字段7")
    @TableField(value = "inner_extend_field_seven")
    private String innerExtendFieldSeven;

    /**
     * 内部扩展字段8
     */
    @Schema(description = "内部扩展字段8")
    @TableField(value = "inner_extend_field_eight")
    private String innerExtendFieldEight;

    /**
     * 内部扩展字段9
     */
    @Schema(description = "内部扩展字段9")
    @TableField(value = "inner_extend_field_nine")
    private String innerExtendFieldNine;

    /**
     * 内部扩展字段10
     */
    @Schema(description = "内部扩展字段10")
    @TableField(value = "inner_extend_field_ten")
    private String innerExtendFieldTen;

    /**
     * 内部扩展字段11
     */
    @Schema(description = "内部扩展字段11")
    @TableField(value = "inner_extend_field_eleven")
    private String innerExtendFieldEleven;

    /**
     * 内部扩展字段12
     */
    @Schema(description = "内部扩展字段12")
    @TableField(value = "inner_extend_field_twelve")
    private String innerExtendFieldTwelve;

    /**
     * 内部扩展字段13
     */
    @Schema(description = "内部扩展字段13")
    @TableField(value = "inner_extend_field_thirteen")
    private String innerExtendFieldThirteen;

    /**
     * 内部扩展字段14
     */
    @Schema(description = "内部扩展字段14")
    @TableField(value = "inner_extend_field_fourteen")
    private String innerExtendFieldFourteen;

    /**
     * 内部扩展字段15
     */
    @Schema(description = "内部扩展字段15")
    @TableField(value = "inner_extend_field_fifteen")
    private String innerExtendFieldFifteen;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;
}
