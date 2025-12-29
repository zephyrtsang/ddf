package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 时间段表(DfsEnergyTimeInterval)表
 *
 * @author makejava
 * @since 2022-07-05 17:03:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_energy_time_interval")
public class EnergyTimeIntervalEntity extends Model<EnergyTimeIntervalEntity> {
    private static final long serialVersionUID = -17614766499879116L;

    @TableId("id")
    private Integer id;
    /**
     * 开始时间，作为生效开始时间yyyy-MM-dd或时段配置开始时间HH:mm:ss
     */
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;
    /**
     * 结束时间，作为生效结束时间或时段配置结束时间
     */
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
    /**
     * 关联id，关联dfs_energy_time_period_config或dfs_energy_time_period表
     */
    @TableField("relate_id")
    private Integer relateId;
    /**
     * 关联id类型，生效时间或时段
     * {@link com.yelink.dfs.constant.energy.manage.EnergyTimeIntervalTypeEnum}
     */
    @TableField("relate_type")
    private String relateType;
}
