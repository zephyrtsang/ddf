package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.screen.dto.ScreenDeviceDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 * 设备运行记录（设备详情中添加）
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "recordDeviceDayRunServiceImpl", method = "getDetail", param = "id")
@TableName("dfs_record_device_day_run")
public class RecordDeviceDayRunEntity extends Model<RecordDeviceDayRunEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @NotBlank(message = "设备id不可为空")
    @TableField(value = "device_id")
    @OpLogField(name = "设备id", isKey = true)
    private Integer deviceId;

    /**
     * 新增数据类型
     */
    @NotBlank(message = "新增类型不可为空")
    @TableField(value = "add_type")
    @OpLogField(name = "新增类型", isKey = true)
    private String addType;

    /**
     * 单号/批次号
     */
    @TableField(value = "order_number")
    @OpLogField(name = "单号")
    private String orderNumber;

    /**
     * 工单名称
     */
    // @LogTag(name = "工单名称")
    @OpLogField(name = "工单名称")
    @TableField(value = "order_name")
    private String orderName;

    /**
     * 停机类型
     */
    // @LogTag(name = "停机类型")
    @OpLogField(name = "停机类型")
    @TableField(value = "stop_type")
    private String stopType;

    /**
     * 状态
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 开始时间
     */
    // @LogTag(name = "开始时间")
    @OpLogField(name = "开始时间")
    @TableField(value = "start_time")
    private String startTime;

    /**
     * 结束时间
     */
    // @LogTag(name = "结束时间")
    @OpLogField(name = "结束时间")
    @TableField(value = "end_time")
    private String endTime;

    /**
     * 持续时长
     */
    @TableField(value = "duration")
    private Double duration;

    /**
     * 备注
     */
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "record_date")
    private Date recordDate;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 创建人名称
     */
    @TableField(exist = false)
    private String updateByName;

    /**
     * 开始时间
     */
    @TableField(exist = false)
    private Date startDate;

    /**
     * 设备实体类
     */
    @TableField(exist = false)
    private DeviceEntity deviceEntity;

    /**
     * 设备指标、告警、OEE等数据
     */
    @TableField(exist = false)
    private List<ScreenDeviceDTO> deviceDtos;

    /**
     * 设备名称
     */
    @TableField(exist = false)
    private String deviceName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
