package com.yelink.dfs.entity.furnace;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-08-03 12:02
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_furnace")
@LogTag(bean = "furnaceServiceImpl", method = "getDetail", param = "id")
public class FurnaceEntity extends Model<FurnaceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 炉次编号
     */
    @TableField(value = "furnace_code")
    private String furnaceCode;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 工位id
     */
    @TableField(value = "fid")
    private Integer fid;


    /**
     * 设备编号
     */
    @TableField(value = "device_code")
    private String deviceCode;
    /**
     * 设备名称
     */
    @TableField(exist = false)
    private String deviceName;

    /**
     * 开始时间
     */
    @TableField(value = "start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @TableField(value = "end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 班次类型
     */
    @TableField(value = "shift_type")
    private String shiftType;

    /**
     * 炉次责任人
     */
    @TableField(value = "furnace_user_id")
    private Integer furnaceUserId;

    /**
     * 调度人
     */
    @TableField(value = "dispatcher")
    private Integer dispatcher;

    /**
     * 炉次状态（1-未开始，2-冶炼中,3-已完成）
     */
    @TableField(value = "state")
    private Integer state;
    /**
     * 炉次状态（1-未开始，2-冶炼中）
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 当班炉次顺序
     */
    @TableField(value = "shift_furnace_seq")
    private String shiftFurnaceSeq;

    /**
     * 当日炉次顺序
     */
    @TableField(value = "day_furnace_seq")
    private String dayFurnaceSeq;

    /**
     * 当班产量
     */
    @TableField(value = "shift_count")
    private Double shiftCount;

    /**
     * 当日产量
     */
    @TableField(value = "day_count")
    private Double dayCount;

    /**
     * 本炉冶炼累计耗时时间（秒）
     */
    @TableField(value = "cumulative_time")
    private Long cumulativeTime;

    /**
     * 本炉冶炼累计耗时时间（分钟）
     */
    @TableField(exist = false)
    private String cumulativeTimeString;

    /**
     * 是否确认(false-未确认 true-已确认)
     */
    @TableField(value = "is_confirm")
    @LogTag(name = "是否确认")
    private Boolean isConfirm;

    /**
     * 当前炉次装入量
     */
    @TableField(value = "load_quantity")
    private Double loadQuantity;

    /**
     * 当前炉次装入量(前端展示)
     */
    @TableField(exist = false)
    private String loadQuantityString;


    /**
     * 上炉留钢量
     */
    @TableField(value = "steel_quantity")
    private Double steelQuantity;

    /**
     * 本炉累计耗电量
     */
    @TableField(value = "electric_quantity")
    private Double electricQuantity;

    /**
     * 本炉累计耗电量
     */
    @TableField(exist = false)
    private String electricQuantityString;

    /**
     * 氧气使用量
     */
    @TableField(value = "oxygen_quantity")
    private Double oxygenQuantity;

    /**
     * CreateBy
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * UpdateBy
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * CreateTime
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * UpdateTime
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public class Update {
    }
}
