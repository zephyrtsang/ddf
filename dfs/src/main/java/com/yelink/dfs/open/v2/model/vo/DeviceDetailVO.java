package com.yelink.dfs.open.v2.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 设备台账详情VO
 * 包含设备基础信息和扩展信息
 *
 * @author xuxinyu
 * @date 2025/10/11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DeviceDetailVO {

    @Schema(description = "设备id")
    private Integer deviceId;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "设备编号")
    private String deviceCode;

    @Schema(description = "单位id")
    private Integer cid;

    @Schema(description = "厂区id")
    private Integer aid;

    @Schema(description = "车间id")
    private Integer gid;

    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "生产线id")
    private Integer productionLineId;

    @Schema(description = "设备类型id")
    private Integer modelId;

    @Schema(description = "设备分类编码")
    private Integer typeCode;

    @Schema(description = "设备分类名称")
    private String typeName;

    @Schema(description = "设备状态")
    private Integer state;

    @Schema(description = "设备状态名称")
    private String stateName;

    @Schema(description = "使用状态")
    private Integer useState;

    @Schema(description = "使用状态名称")
    private String useStateName;

    @Schema(description = "设备地址")
    private String place;

    @Schema(description = "设备图片")
    private String img;

    @Schema(description = "模型图片")
    private String modelImg;

    @Schema(description = "仿真图")
    private String simulationImg;

    @Schema(description = "负责人员工ID")
    private String magEmployeeId;

    @Schema(description = "管理人真实姓名")
    private String magNickname;

    @Schema(description = "管理人账号")
    private String magName;

    @Schema(description = "管理人手机号码")
    private String magPhone;

    @Schema(description = "设备类型")
    private String sort;

    @Schema(description = "备注信息")
    private String remark;

    @Schema(description = "状态更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date stateUpdateTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    // ========== 扩展字段 ==========
    @Schema(description = "扩展字段1")
    private String deviceExtendOne;

    @Schema(description = "扩展字段2")
    private String deviceExtendTwo;

    @Schema(description = "扩展字段3")
    private String deviceExtendThree;

    @Schema(description = "扩展字段4")
    private String deviceExtendFour;

    @Schema(description = "扩展字段5")
    private String deviceExtendFive;

    @Schema(description = "扩展字段6")
    private String deviceExtendSix;

    @Schema(description = "扩展字段7")
    private String deviceExtendSeven;

    @Schema(description = "扩展字段8")
    private String deviceExtendEight;

    @Schema(description = "扩展字段9")
    private String deviceExtendNine;

    @Schema(description = "扩展字段10")
    private String deviceExtendTen;

    // ========== 附加信息字段 ==========

    @Schema(description = "设备模型名称")
    private String modelName;

    @Schema(description = "关联的传感器信息")
    private List<DeviceSensorEntity> sensorList;

    @Schema(description = "关联的附件信息")
    private List<AppendixDTO> appendixEntity;

    @Schema(description = "关联的工作中心信息")
    private List<WorkCenterEntity> workCenterEntities;

    @Schema(description = "设备维护人姓名")
    private String maintainerName;

    @Schema(description = "组织架构信息")
    private DeviceOrganizationInfoVO organizationInfo;

    @Schema(description = "厂区名称")
    private String areaName;

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "车间名称")
    private String gname;

    @Schema(description = "工位名称")
    private String fname;

    @Schema(description = "产线名称")
    private String productionLineName;

    @Schema(description = "创建人姓名")
    private String createByName;

    @Schema(description = "更新人姓名")
    private String updateByName;

    @Schema(description = "传感器EUI名称")
    private String euiNames;

    @Schema(description = "品牌型号")
    private String brandModel;

    @Schema(description = "供应商")
    private String supplier;

    @Schema(description = "供应商联系方式")
    private String supplierContactWay;

    @Schema(description = "绑定日期")
    private Date bindingDate;

    @Schema(description = "购置日期")
    private Date purchaseDate;
}