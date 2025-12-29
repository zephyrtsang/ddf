package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 制造单元更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionLineUpdateDTO {

    /**
     * 制造单元编码（用于定位要更新的制造单元）
     */
    @Schema(description = "制造单元编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "制造单元编码不能为空")
    private String productionLineCode;

    /**
     * 制造单元名称
     */
    @Schema(description = "制造单元名称")
    private String productionLineName;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    private Integer gid;

    /**
     * 制造单元类型id
     */
    @Schema(description = "制造单元类型id")
    private Integer modelId;

    /**
     * 制造单元状态 0-停机 1-运行中 2-暂停 3-故障
     */
    @Schema(description = "制造单元状态 0-停机 1-运行中 2-暂停 3-故障")
    private Integer state;

    /**
     * 是否带传感器
     */
    @Schema(description = "是否带传感器")
    private Boolean withSensor;

    /**
     * 纬度x
     */
    @Schema(description = "纬度x")
    private String lat;

    /**
     * 经度y
     */
    @Schema(description = "经度y")
    private String lng;

    /**
     * 海拔z
     */
    @Schema(description = "海拔z")
    private String alt;

    /**
     * 制造单元地址
     */
    @Schema(description = "制造单元地址")
    private String place;

    /**
     * 制造单元图片
     */
    @Schema(description = "制造单元图片")
    private String img;

    /**
     * 管理人真实姓名
     */
    @Schema(description = "管理人真实姓名")
    private String magNickname;

    /**
     * 管理人账号
     */
    @Schema(description = "管理人账号")
    private String magName;

    /**
     * 管理人手机号码
     */
    @Schema(description = "管理人手机号码")
    private String magPhone;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 制造单元顺序
     */
    @Schema(description = "制造单元顺序")
    private Integer seq;

    /**
     * 是否有告警
     */
    @Schema(description = "是否有告警")
    private Boolean alarm;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 网络状态
     */
    @Schema(description = "网络状态")
    private Integer networkStatus;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    private Boolean enabled;

    /**
     * 产能（件/小时）
     */
    @Schema(description = "产能（件/小时）")
    private Double capacity;

    /**
     * 效率百分比
     */
    @Schema(description = "效率百分比")
    private Double efficiency;

}
