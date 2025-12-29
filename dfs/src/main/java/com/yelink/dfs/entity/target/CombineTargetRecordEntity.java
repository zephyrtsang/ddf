package com.yelink.dfs.entity.target;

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

/**
 * @author zengzhengfu
 * @Date 2021-03-17 16:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_combine_target_record")
public class CombineTargetRecordEntity extends Model<CombineTargetRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 组合指标名
     */
    @TableField(value = "combine_target")
    private String combineTarget;

    /**
     * 组合指标中文名
     */
    @TableField(value = "combine_target_name")
    private String combineTargetName;

    /**
     * 主指标名
     */
    @TableField(value = "key_target")
    private String keyTarget;

    /**
     * 主指标中文名
     */
    @TableField(value = "key_target_name")
    private String keyTargetName;

    /**
     * 主指标值
     */
    @TableField(value = "key_value")
    private String keyValue;

    /**
     * 主指标值的记录时间
     */
    @TableField(value = "key_record_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date keyRecordTime;

    /**
     * 关联指标名
     */
    @TableField(value = "related_target")
    private String relatedTarget;

    /**
     * 关联指标中文名
     */
    @TableField(value = "related_target_name")
    private String relatedTargetName;

    /**
     * 关联指标值
     */
    @TableField(value = "related_value")
    private String relatedValue;


    /**
     * 关联指标值的记录时间
     */
    @TableField(value = "related_record_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date relatedRecordTime;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 主指标上报时间过滤 开始
     */
    @TableField(exist = false)
    private String keyStartDate;

    /**
     * 主指标上报时间过滤 开始
     */
    @TableField(exist = false)
    private String keyEndDate;

    /**
     * 当前页
     */
    @TableField(exist = false)
    private Integer current;

    /**
     * 当前页大小
     */
    @TableField(exist = false)
    private Integer size;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
