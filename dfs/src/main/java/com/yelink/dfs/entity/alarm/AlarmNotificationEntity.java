package com.yelink.dfs.entity.alarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Date 2021-11-02 19:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm_notification")
public class AlarmNotificationEntity extends Model<AlarmNotificationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键id")
    private Integer id;

    /**
     * 告警分类编号
     */
    @TableField(value = "alarm_classify_code")
    @Schema(description = "告警分类编号")
    private String alarmClassifyCode;

    /**
     * 告警定义编号
     */
    @TableField(value = "alarm_definition_code")
    @Schema(description = "告警定义编号")
    private String alarmDefinitionCode;

    /**
     * 告警定义名称
     */
    @TableField(value = "alarm_definition_name")
    @Schema(description = "告警定义名称")
    private String alarmDefinitionName;

    /**
     * 告警级别
     */
    @TableField(value = "alarm_level_code")
    @Schema(description = "告警级别")
    private String alarmLevelCode;

    /**
     * 通知方法
     */
    @TableField(value = "notice_method")
    @Schema(description = "通知方法")
    private Integer noticeMethod;

    /**
     * 状态
     */
    @TableField(value = "state")
    @Schema(description = "状态")
    private Integer state;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    private String remark;

    /**
     * 设备模型id
     */
    @TableField(value = "device_model_id")
    @Schema(description = "设备模型id")
    private Integer deviceModelId;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    @Schema(description = "设备id")
    private String deviceId;

    /**
     * 设备名称
     */
    @TableField(value = "device_name")
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 前端回显数据
     */
    @TableField(value = "contact_ids")
    @Schema(description = "前端回显数据")
    private String contactIds;

    /**
     * 设备模型名称
     */
    @TableField(exist = false)
    @Schema(description = "设备模型名称")
    private String deviceModelName;

    /**
     * 告警级别名称
     */
    @TableField(exist = false)
    @Schema(description = "告警级别名称")
    private String alarmLevelName;

    /**
     * 状态
     */
    @TableField(exist = false)
    @Schema(description = "状态")
    private String stateName;

    /**
     * 创建人
     */
    @TableField(exist = false)
    @Schema(description = "创建人")
    private String createByName;

    /**
     * 通知人
     */
    @TableField(exist = false)
    @Schema(description = "通知人列表")
    private List<AlarmNotificationContactEntity> contacts;

    /**
     * 通知人
     */
    @TableField(exist = false)
    @Schema(description = "通知人")
    private String contactNames;

    /**
     * 通知方法
     */
    @TableField(exist = false)
    @Schema(description = "通知方法")
    private String noticeMethodName;

    /**
     * 流转通知配置id
     */
    @TableField(value = "circulation_notice_config_id")
    private Integer circulationNoticeConfigId;
    @TableField(exist = false)
    private String circulationNoticeConfigName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }


}
