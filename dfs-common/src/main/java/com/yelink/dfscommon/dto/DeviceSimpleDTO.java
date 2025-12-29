package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备简单实体，去除非数据库字段
 * @author zengzhengfu
 * @Date 2021-03-03 14:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceSimpleDTO {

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
     * 模型id
     */
    @Schema(description = "模型id")
    private Integer modelId;

    /**
     * 类型1编码
     */
    @Schema(description = "类型1编码")
    private Integer typeCode;

    /**
     * 类型1名称
     */
    @Schema(description = "类型1名称")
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
     * 经纬度
     */
    @Schema(description = "经纬度")
    private Object location;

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
     * 设备类型（暂时没用）
     */
    @Schema(description = "排序")
    private String sort;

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
     * 关联的tagId
     */
    @Schema(description = "关联的tagId")
    private Integer tagId;

    /**
     * 维修态
     */
    @Schema(description = "维修态")
    private Boolean maintenanceState;


}
