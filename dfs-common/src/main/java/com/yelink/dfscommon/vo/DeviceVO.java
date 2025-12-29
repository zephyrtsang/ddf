package com.yelink.dfscommon.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceVO {

    private Integer deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备编号
     */
    private String deviceCode;

    /**
     * 单位id
     */
    private Integer cid;

    /**
     * 厂区id
     */
    private Integer aid;

    /**
     * 车间id
     */
    private Integer gid;

    /**
     * 工位id
     */
    private Integer fid;

    /**
     * 生产线id
     */
    private Integer productionLineId;

    /**
     * 模型id
     */
    private Integer modelId;


    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    private Integer state;

    /**
     * 设备地址
     */
    private String place;

    /**
     * 设备图片
     */
    private String img;

    /**
     * 模型图片
     */
    private String modelImg;

    /**
     * 仿真图
     */
    private String simulationImg;


    /**
     * 备注信息
     */
    private String remark;


    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;


    /**
     * 设备类型（暂时没用）
     */
    private String sort;

    /**
     * 生产数据指标id
     */
    private String proTargetId;

    /**
     * 设备管理指标id
     */
    private String admTargetId;

    /**
     * 状态修改时间
     */
    private Date stateUpdateTime;

}
