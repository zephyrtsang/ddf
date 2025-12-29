package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.constant.EnergyTimePeriodEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Optional;

/**
 * 用电时段表(DfsEnergyTimePeriod)表
 *
 * @author makejava
 * @since 2022-07-05 17:02:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_energy_time_period")
public class EnergyTimePeriodEntity extends Model<EnergyTimePeriodEntity> {
    private static final long serialVersionUID = 536758454699192944L;

    @TableId("id")
    private Integer id;
    /**
     * 时段名称类型，尖0、峰1、平2、谷3
     */
    @TableField("name_type")
    private Integer nameType;
    /**
     * 关联dfs_energy_time_period_config表id
     */
    @TableField("config_id")
    private Integer configId;

    /**
     * 该时段的电能量电费
     */
    @TableField("electricity")
    private Double electricity;
    /**
     * 该时段的输配电费
     */
    @TableField("transmission_electricity")
    private Double transmissionElectricity;

    /**
     * 时段
     */
    @TableField(exist = false)
    private List<EnergyTimeIntervalEntity> timePeriods;

    public String getNameTypeName() {
        return Optional.ofNullable(EnergyTimePeriodEnum.toEnum(nameType)).map(EnergyTimePeriodEnum::getText).orElse(null);
    }
}
