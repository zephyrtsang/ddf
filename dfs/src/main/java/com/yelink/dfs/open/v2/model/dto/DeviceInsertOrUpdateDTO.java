package com.yelink.dfs.open.v2.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 设备新增或更新DTO
 * 新增场景：设备编码非必填，不填则自动生成UUID
 * 更新场景：设备编码必填，用于定位要更新的设备
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceInsertOrUpdateDTO {

    /**
     * 设备名称
     */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    /**
     * 设备编码
     * 新增场景：非必填，不填则后台自动通过UUID生成，填了需要校验重复
     * 更新场景：必填，用于定位要更新的设备
     */
    @Schema(description = "设备编码")
    private String deviceCode;

    /**
     * 设备类型名称
     */
    @Schema(description = "设备类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备类型名称不能为空")
    private String deviceTypeName;

    /**
     * 使用状态（必填，需要校验包不包含在设备状态枚举内）
     */
    @Schema(description = "使用状态（在用、闲置、维修、移交、报废、借出）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "使用状态不能为空")
    private String useState;

    /**
     * 设备地址
     */
    @Schema(description = "设备地址")
    private String place;

    /**
     * 管理人账号（非必填，通过此账号带出管理人姓名和手机号码）
     */
    @Schema(description = "管理人账号")
    private String magName;

    /**
     * 品牌型号
     */
    @Schema(description = "品牌型号")
    private String brandModel;

    /**
     * 购置日期
     */
    @Schema(description = "购置日期")
    private Date purchaseDate;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 是否有告警
     */
    @Schema(description = "是否有告警")
    private Boolean alarm;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 设备扩展字段1
     */
    @Schema(description = "设备扩展字段1")
    private String deviceExtendFieldOne;

    /**
     * 设备扩展字段2
     */
    @Schema(description = "设备扩展字段2")
    private String deviceExtendFieldTwo;

    /**
     * 设备扩展字段3
     */
    @Schema(description = "设备扩展字段3")
    private String deviceExtendFieldThree;

    /**
     * 设备扩展字段4
     */
    @Schema(description = "设备扩展字段4")
    private String deviceExtendFieldFour;

    /**
     * 设备扩展字段5
     */
    @Schema(description = "设备扩展字段5")
    private String deviceExtendFieldFive;

    /**
     * 设备扩展字段6
     */
    @Schema(description = "设备扩展字段6")
    private String deviceExtendSix;
    /**
     * 设备扩展字段7
     */
    @Schema(description = "设备扩展字段7")
    private String deviceExtendSeven;
    /**
     * 设备扩展字段8
     */
    @Schema(description = "设备扩展字段8")
    private String deviceExtendEight;
    /**
     * 设备扩展字段9
     */
    @Schema(description = "设备扩展字段9")
    private String deviceExtendNine;
    /**
     * 设备扩展字段10
     */
    @Schema(description = "设备扩展字段10")
    private String deviceExtendTen;

}
