package com.yelink.dfs.entity.furnace;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022-04-01 17:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_refining_furnace_record")
public class RefiningFurnaceRecordEntity extends Model<RefiningFurnaceRecordEntity> {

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
     * 设备编号
     */
    @TableField(value = "device_code")
    private String deviceCode;

    /**
     * 电炉环节绑定工位
     */
    @TableField(value = "fid")
    private Integer fid;
    /**
     * 精炼炉环节绑定工位
     */
    @TableField(value = "refining_furnace_fid")
    private Integer refiningFurnaceFid;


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
     * 炉次责任人
     */
    @TableField(value = "furnace_user_id")
    private Integer furnaceUserId;

    /**
     * 炉次状态（1-未开始，2-冶炼中，3-已完成）
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 本炉冶炼累计耗时时间（秒）
     */
    @TableField(value = "cumulative_time")
    private Long cumulativeTime;

    /**
     * 是否确认(false-未确认 true-已确认)
     */
    @TableField(value = "is_confirm")
    private Boolean isConfirm;

    /**
     * 电炉出钢量
     */
    @TableField(value = "electric_furnace_tapping_capacity_val")
    private Double electricFurnaceTappingCapacityVal;

    /**
     * 精炼炉出钢量
     */
    @TableField(value = "refining_furnace_tapping_capacity_val")
    private Double refiningFurnaceTappingCapacityVal;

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
    /**
     * 产品规格
     */
    @TableField(exist = false)
    private String materialStandard;
    /**
     * 设备名称
     */
    @TableField(exist = false)
    private String deviceName;
    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 辅料集合
     */
    @TableField(exist = false)
    private List<SecondaryMaterialEntity> secondMaterials;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public class Update {
    }
}
