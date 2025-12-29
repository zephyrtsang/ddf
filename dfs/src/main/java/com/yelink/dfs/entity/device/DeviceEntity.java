package com.yelink.dfs.entity.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.device.DevicesUseStateEnum;
import com.yelink.dfscommon.constant.DeviceModelEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.dto.screen.DeviceWorkStateDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-03 14:52
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "deviceServiceImpl", method = "getByDeviceCode", param = "deviceCode")
@TableName("dfs_device")
public class DeviceEntity extends Model<DeviceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    @TableId(value = "device_id", type = IdType.AUTO)
    private Integer deviceId;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    // @LogTag(name = "设备名称")
    @OpLogField(name = "设备名称", isKey = true)
    @TableField(value = "device_name")
    private String deviceName;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    @TableField(value = "device_code")
    @OpLogField(name = "设备编号", isKey = true)
    private String deviceCode;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    @TableField(value = "cid")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    // @LogTag(name = "工位", bean = "facilitiesServiceImpl", method = "getNameById")
    @OpLogField(name = "工位id")
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    @TableField(value = "production_line_id")
    private Integer productionLineId;

    /**
     * 设备类型id
     */
    @Schema(description = "设备类型id", requiredMode = Schema.RequiredMode.REQUIRED)
    // @LogTag(name = "设备类型id", bean = "modelServiceImpl", method = "getModelNameById")
    @OpLogField(name = "设备类型id")
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 设备类型编码
     */
    @Schema(description = "设备类型编码")
    @TableField(exist = false)
    private String modelCode;

    /**
     * 设备分类
     */
    @Schema(description = "设备分类 (生产设备-1001 关键设备-1002 环境设备-1003 )", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "type_code")
    private Integer typeCode;

    /**
     * 设备分类名称
     */
    @Schema(description = "设备分类名称（生产设备、 关键设备、环境设备）", requiredMode = Schema.RequiredMode.REQUIRED)
    // @LogTag(name = "设备分类")
    @OpLogField(name = "设备分类")
    @TableField(value = "type_name")
    private String typeName;

    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    @Schema(description = "设备状态 0-停机 1-运行中 2-待机 3-故障")
    @TableField(value = "state")
    @OpLogField(name = "设备状态", enumClass = DevicesStateEnum.class)
    private Integer state;

    /**
     * 纬度y
     */
    /*@TableField(value = "lat")
    private String lat;*/

    /**
     * 经度x
     */
    /*@TableField(value = "lng")
    private String lng;*/

    /**
     * 海拔z
     */
    /*@TableField(value = "alt")
    private String alt;*/

    /**
     * 设备地址
     */
    @Schema(description = "设备地址")
    // @LogTag(name = "设备地址")
    @OpLogField(name = "设备地址")
    @TableField(value = "place")
    private String place;

    /**
     * 设备图片
     */
    @Schema(description = "设备图片")
    @TableField(value = "img")
    private String img;

    /**
     * 模型图片
     */
    @Schema(description = "模型图片")
    @TableField(value = "model_img")
    private String modelImg;

    /**
     * 仿真图
     */
    @Schema(description = "仿真图")
    @TableField(value = "simulation_img")
    private String simulationImg;

    /**
     * 负责人员工id
     */
    @Schema(description = "负责人员工id")
    @TableField(value = "mag_employee_id")
    private String magEmployeeId;

    /**
     * 管理人真实姓名
     */
    @Schema(description = "管理人真实姓名")
    // @LogTag(name = "管理人姓名")
    @OpLogField(name = "管理人姓名")
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 管理人账号
     */
    @Schema(description = "管理人账号")
    @TableField(value = "mag_name")
    @OpLogField(name = "管理人账号")
    private String magName;

    /**
     * 管理人手机号码
     */
    @Schema(description = "管理人手机号码")
    @TableField(value = "mag_phone")
    @OpLogField(name = "管理人手机号码")
    private String magPhone;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    @TableField(value = "remark")
    @OpLogField(name = "备注信息")
    private String remark;

    /**
     * 经纬度
     */
 /*   @Schema(description = "经纬度")
    @TableField(value = "location")
    private Object location;*/

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 设备类型（暂时没用）
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private String sort;

    /**
     * 生产数据指标id
     */
    @Schema(description = "生产数据指标id")
    @TableField(value = "pro_target_id")
    private String proTargetId;

    /**
     * 设备管理指标id
     */
    @Schema(description = "设备管理指标id")
    @TableField(value = "adm_target_id")
    private String admTargetId;

    /**
     * 状态修改时间
     */
    @Schema(description = "状态修改时间")
    @TableField(value = "state_update_time")
    private Date stateUpdateTime;

    /**
     * 绑定的设备列表
     */
    @Schema(description = "绑定的设备列表")
    @TableField(exist = false)
    private List<DeviceSensorEntity> sensorList;

    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    @Schema(description = "设备状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 模型名称
     */
    @Schema(description = "模型名称")
    @TableField(exist = false)
    private String modelName;

    /**
     * 告警描述
     */
    @Schema(description = "告警描述")
    @TableField(exist = false)
    private String alarmDesc;

    /**
     * 自动告警发生时间
     */
    @Schema(description = "自动告警发生时间")
    @TableField(exist = false)
    private Date alarmTime;

    /**
     * 状态持续时间/分钟
     */
    @Schema(description = "状态持续时间/分钟")
    @TableField(exist = false)
    private String inStateTime;

    /**
     * 设备型号
     */
    @Schema(description = "设备型号")
    @TableField(value = "sp_model")
    private String spModel;

    /**
     * 设备排序号
     *
     * @param
     * @return
     */
    @Schema(description = "设备排序号")
    @TableField(exist = false)
    private Integer seq;

    @Override
    public Serializable pkVal() {
        return this.deviceId;
    }

    /**
     * 附件地址
     */
    @Schema(description = "附件地址")
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 文件名称
     */
    @Schema(description = "文件名称")
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 关联的tagId
     */
    @Schema(description = "关联的tagId")
    @TableField(value = "tag_id")
    private Integer tagId;

    /**
     * 维修态
     */
    @Schema(description = "维修态")
    @TableField(value = "maintenance_state")
    @OpLogField(name = "维修态")
    private Boolean maintenanceState;

    /**
     * 设备使用状态 0在用、1闲置、2维修、3移交、4报废、5借出
     */
    @Schema(description = "设备使用状态code")
    @TableField(value = "use_state")
    @OpLogField(name = "设备使用状态", enumClass = DevicesUseStateEnum.class)
    private Integer useState;


    /**
     * 设备使用状态名称 在用、闲置、维修、移交、报废、借出
     */
    @Schema(description = "设备使用状态名称")
    @TableField(exist = false)
    private String useStateName;

    /**
     * 品牌型号
     */
    @Schema(description = "品牌型号")
    @TableField(value = "brand_model")
    @OpLogField(name = "品牌型号")
    private String brandModel;

    /**
     * 购置日期
     */
    @Schema(description = "购置日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "purchase_date")
    @OpLogField(name = "购置日期")
    private Date purchaseDate;

    /**
     * 供应商
     */
    @Schema(description = "供应商")
    @TableField(value = "supplier")
    @OpLogField(name = "供应商")
    private String supplier;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    @TableField(value = "supplier_contact_way")
    @OpLogField(name = "供应商联系方式")
    private String supplierContactWay;

    /**
     * 设备维护人
     */
    @Schema(description = "设备维护人账号")
    @TableField(value = "maintainer")
    @OpLogField(name = "设备维护人账号")
    private String maintainer;

    /**
     * 设备维护人中文名
     */
    @Schema(description = "设备维护人姓名")
    @TableField(exist = false)
    private String maintainerName;

    /**
     * 绑定日期
     */
    @Schema(description = "绑定日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "binding_date")
    @OpLogField(name = "绑定日期")
    private Date bindingDate;


    /**
     * 设备传感器，逗号隔开
     */
    @Schema(description = "设备传感器，逗号隔开")
    @TableField(exist = false)
    private String euis;

    /**
     * 计数指标名
     */
    @Schema(description = "计数指标名")
    @TableField(exist = false)
    private String targetName;

    /**
     * 附件列表
     */
    @Schema(description = "附件列表")
    @TableField(exist = false)
    private List<AppendixEntity> appendixEntity;

    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称")
    @TableField(exist = false)
    @OpLogField(name = "厂区名称")
    private String aname;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    @TableField(exist = false)
    @OpLogField(name = "车间名称")
    private String gname;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(exist = false)
    @OpLogField(name = "产线名称")
    private String productionLineName;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    @OpLogField(name = "工位名称")
    private String fname;

    /**
     * 采集器名称
     */
    @Schema(description = "采集器名称")
    @TableField(exist = false)
    @OpLogField(name = "采集器名称")
    private String euiNames;

    /**
     * 关联类型：grid、facility
     */
    @Schema(description = "关联类型：grid、facility")
    @TableField(value = "relate_type")
    @OpLogField(name = "关联类型", enumClass = DeviceModelEnum.class)
    private String relateType;

    /**
     * 关联类型名称：车间、工位
     */
    @Schema(description = "关联类型名称：车间、工位")
    @TableField(exist = false)
    private String relateTypeName;

    /**
     * 设备相关运行状态
     */
    @Schema(description = "设备相关运行状态")
    @TableField(exist = false)
    private List<DeviceWorkStateDTO> deviceWorkStateDTOS;

    /**
     * 关联的工作中心
     */
    @Schema(description = "关联的工作中心")
    @TableField(exist = false)
    private List<WorkCenterEntity> workCenterEntities;

    /**
     * 是否为权限隔离的生产基本单元
     */
    @Schema(description = "是否为权限隔离的生产基本单元")
    @TableField(exist = false)
    private Boolean isIsolateProductBasicUnit;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    @TableField(value = "device_extend_one")
    @OpLogField(name = "扩展字段1")
    private Object deviceExtendOne;
    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    @TableField(value = "device_extend_two")
    @OpLogField(name = "扩展字段2")
    private Object deviceExtendTwo;
    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    @TableField(value = "device_extend_three")
    @OpLogField(name = "扩展字段3")
    private Object deviceExtendThree;
    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    @TableField(value = "device_extend_four")
    @OpLogField(name = "扩展字段4")
    private Object deviceExtendFour;
    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    @TableField(value = "device_extend_five")
    @OpLogField(name = "扩展字段5")
    private Object deviceExtendFive;
    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    @TableField(value = "device_extend_six")
    @OpLogField(name = "扩展字段6")
    private Object deviceExtendSix;
    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    @TableField(value = "device_extend_seven")
    @OpLogField(name = "扩展字段7")
    private Object deviceExtendSeven;
    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    @TableField(value = "device_extend_eight")
    @OpLogField(name = "扩展字段8")
    private Object deviceExtendEight;
    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    @TableField(value = "device_extend_nine")
    @OpLogField(name = "扩展字段9")
    private Object deviceExtendNine;
    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    @TableField(value = "device_extend_ten")
    @OpLogField(name = "扩展字段10")
    private Object deviceExtendTen;
    public class Update {
    }

}
