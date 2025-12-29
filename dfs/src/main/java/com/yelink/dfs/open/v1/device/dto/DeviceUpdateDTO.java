package com.yelink.dfs.open.v1.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;


/**
 * @Description: 生产设备新增DTO
 * @Author: Chensn
 * @Date: 2022/11/29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceUpdateDTO implements Serializable {

    /**
     * 设备id
     */
    @Schema(description = "设备id",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备id不能为空")
    private Integer deviceId;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备编号不能为空")
    private String deviceCode;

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
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    private Integer productionLineId;

    /**
     * 模型id
     */
    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "模型id不能为空")
    private Integer modelId;

    /**
     * 类型1编码
     */
    @Schema(description = "类型1编码 (生产设备-1001 关键设备-1002 环境设备-1003 )", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "类型1编码不能为空")
    private Integer typeCode;

    /**
     * 类型1名称
     */
    @Schema(description = "类型1名称（生产设备、 关键设备、环境设备）")
    private String typeName;

    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    @Schema(description = "设备状态 0-停机 1-运行中 2-待机 3-故障")
    private Integer state;

    /**
     * 设备地址
     */
    @Schema(description = "设备地址")
    private String place;

    /**
     * 设备图片
     */
    @Schema(description = "设备图片")
    private String img;

    /**
     * 模型图片
     */
    @Schema(description = "模型图片")
    private String modelImg;

    /**
     * 仿真图
     */
    @Schema(description = "仿真图")
    private String simulationImg;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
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
     * 生产数据指标id
     */
    @Schema(description = "生产数据指标id")
    private String proTargetId;

    /**
     * 设备管理指标id
     */
    @Schema(description = "设备管理指标id")
    private String admTargetId;

    /**
     * 状态修改时间
     */
    @Schema(description = "状态修改时间")
    private Date stateUpdateTime;

    /**
     * 设备型号
     */
    @Schema(description = "设备型号")
    private String spModel;

    /**
     * 附件地址
     */
    @Schema(description = "附件地址")
    private String fileUrl;

    /**
     * 文件名称
     */
    @Schema(description = "文件名称")
    private String fileName;

    /**
     * 维修态
     */
    @Schema(description = "维修态")
    private Boolean maintenanceState;

    /**
     * 设备采集器，逗号隔开
     */
    @Schema(description = "设备采集器，逗号隔开")
    private String euis;


    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object deviceExtendOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private Object deviceExtendTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private Object deviceExtendThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private Object deviceExtendFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private Object deviceExtendFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private Object deviceExtendSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private Object deviceExtendSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private Object deviceExtendEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private Object deviceExtendNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private Object deviceExtendTen;
}

