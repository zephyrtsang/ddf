package com.yelink.dfs.entity.video;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description: 视频设备实体类
 * @author: shuang
 * @time: 2022/1/19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("dfs_video")
public class VideoEntity extends Model<VideoEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     *设备名称
     */
    @NotNull(message = "设备名称不能为空")
    @TableField(value = "device_name")
    private String deviceName;

    /**
     *设备编号
     */
    @NotNull(message = "设备编号不能为空")
    @TableField(value = "device_code")
    private String deviceCode;

    /**
     * 厂区id
     */
    @TableField(value = "aid", updateStrategy = FieldStrategy.ALWAYS)
    private Integer aid;
    /**
     * 车间id
     */
    @TableField(value = "gid", updateStrategy = FieldStrategy.ALWAYS)
    private Integer gid;
    /**
     * 产线id
     */
    @TableField(value = "line_id", updateStrategy = FieldStrategy.ALWAYS)
    private Integer lineId;
    /**
     * 工位id
     */
    @TableField(value = "fid", updateStrategy = FieldStrategy.ALWAYS)
    private Integer fid;
    /**
     * 详细地址
     */
    @TableField(value = "address")
    private String address;
    /**
     *在线状态
     */
    @TableField(value = "online")
    private Boolean online;
    /**
     *是否支持云台控制
     */
    @TableField(value = "support_control")
    private Boolean supportControl;
    /**
     *快照访问地址
     */
    @TableField(value = "image_url")
    private String imageUrl;
    /**
     *设备心跳时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "heart_time")
    private Date heartTime;
    /**
     *是否支持回放
     */
    @TableField(value = "back_play")
    private Boolean backPlay;
    /**
     *备注
     */
    @TableField(value = "remark")
    private String remark;
    /**
     *添加时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "add_time")
    private Date addTime;
    /**
     *更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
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
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 负责人账号
     */
    @Schema(description = "负责人账号")
    @TableField(value = "mag_name")
    private String magName;

}
