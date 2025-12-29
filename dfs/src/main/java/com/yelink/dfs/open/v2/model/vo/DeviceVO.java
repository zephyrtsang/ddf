package com.yelink.dfs.open.v2.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 工单绑定的客户对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DeviceVO {

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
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
     * 设备类型id
     */
    @Schema(description = "设备类型id")
    private Integer modelId;

    /**
     * 设备分类
     */
    @Schema(description = "设备分类 (生产设备-1001 关键设备-1002 环境设备-1003 )")
    private Integer typeCode;

    /**
     * 设备分类名称
     */
    @Schema(description = "设备分类名称（生产设备、 关键设备、环境设备）")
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
     * 负责人员工id
     */
    @Schema(description = "负责人员工id")
    private String magEmployeeId;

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
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String createByName;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    private String updateByName;

    /**
     * 状态修改时间
     */
    @Schema(description = "状态修改时间")
    private Date stateUpdateTime;

    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    @Schema(description = "设备状态名称")
    private String stateName;

    /**
     * 模型名称
     */
    @Schema(description = "模型名称")
    private String modelName;

    /**
     * 模型编码
     */
    @Schema(description = "模型编码")
    private String modelCode;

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
     * 设备使用状态 0在用、1闲置、2维修、3移交、4报废、5借出
     */
    @Schema(description = "0-在用、1-闲置、2-维修、3-移交、4-报废、5-借出")
    private Integer useState;


    /**
     * 设备使用状态名称 在用、闲置、维修、移交、报废、借出
     */
    @Schema(description = "设备使用状态名称")
    private String useStateName;

    /**
     * 品牌型号
     */
    @Schema(description = "品牌型号")
    private String brandModel;

    /**
     * 购置日期
     */
    @Schema(description = "购置日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseDate;

    /**
     * 供应商
     */
    @Schema(description = "供应商")
    private String supplier;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    private String supplierContactWay;

    /**
     * 设备维护人
     */
    @Schema(description = "设备维护人账号")
    private String maintainer;

    /**
     * 设备维护人中文名
     */
    @Schema(description = "设备维护人姓名")
    private String maintainerName;

    /**
     * 绑定日期
     */
    @Schema(description = "绑定日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date bindingDate;

    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称")
    private String aname;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    private String gname;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String productionLineName;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String fname;

    /**
     * 采集器名称
     */
    @Schema(description = "采集器名称")
    private String euiNames;

    /**
     * 关联类型：grid、facility
     */
    @Schema(description = "关联类型：grid、facility")
    private String relateType;

    /**
     * 关联类型名称：车间、工位
     */
    @Schema(description = "关联类型名称：车间、工位")
    private String relateTypeName;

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
