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
import java.util.List;

/**
 * 用电时段配置表(DfsEnergyTimePeriodConfig)表
 *
 * @author makejava
 * @since 2022-07-05 17:01:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_energy_time_period_config")
public class EnergyTimePeriodConfigEntity extends Model<EnergyTimePeriodConfigEntity> {
    private static final long serialVersionUID = 820197515503215975L;

    /**
     * 自增id
     */
    @TableId("id")
    private Integer id;
    /**
     * 用电时段配置说明
     */
    @TableField("description")
    private String description;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 创建人
     */
    @TableField("create_by")
    private String createBy;
    /**
     * 更新人
     */
    @TableField("update_by")
    private String updateBy;
    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 更新时间
     */
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 生效时间段
     */
    @TableField(exist = false)
    private List<EnergyTimeIntervalEntity> effectiveTimes;

}
