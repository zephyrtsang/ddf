package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 工位更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FacilitiesUpdateDTO {

    /**
     * 工位编码（用于定位要更新的工位）
     */
    @Schema(description = "工位编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工位编码不能为空")
    private String fcode;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String fname;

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
     * 生产线id
     */
    @Schema(description = "生产线id")
    private Integer productionLineId;

    /**
     * 生产线分支id
     */
    @Schema(description = "生产线分支id")
    private Integer sublineId;

    /**
     * 产线上顺序
     */
    @Schema(description = "产线上顺序")
    private Integer lineOrder;

    /**
     * 类型1编码
     */
    @Schema(description = "类型1编码")
    private Integer typeOneCode;

    /**
     * 类型1名称
     */
    @Schema(description = "类型1名称")
    private String typeOneName;

    /**
     * 类型2编码
     */
    @Schema(description = "类型2编码")
    private Integer typeTwoCode;

    /**
     * 类型2名称
     */
    @Schema(description = "类型2名称")
    private String typeTwoName;

    /**
     * 工位状态 0-停机 1-运行中 2-暂停 3-故障
     */
    @Schema(description = "工位状态 0-停机 1-运行中 2-暂停 3-故障")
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
     * 工位地址
     */
    @Schema(description = "工位地址")
    private String place;

    /**
     * 工位图片
     */
    @Schema(description = "工位图片")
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
     * 工位类型id
     */
    @Schema(description = "工位类型id")
    private Integer modelId;

    /**
     * 工位顺序
     */
    @Schema(description = "工位顺序")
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
     * 是否作为不合格检测设备
     */
    @Schema(description = "是否作为不合格检测设备")
    private Boolean isDefective;

    /**
     * 是否计算产线投入量
     */
    @Schema(description = "是否计算产线投入量")
    private Boolean isInput;

    /**
     * 是否支持同时采集多个工单
     */
    @Schema(description = "是否支持同时采集多个工单")
    private Boolean isCalConcurrently;

    /**
     * 条码合格状态校验
     */
    @Schema(description = "条码合格状态校验")
    private Boolean codeStateCheck;

    /**
     * 绑定的员工账号
     */
    @Schema(description = "绑定的员工账号")
    private List<String> employeeName;

}
