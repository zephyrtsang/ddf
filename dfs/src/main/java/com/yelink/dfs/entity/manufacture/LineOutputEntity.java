package com.yelink.dfs.entity.manufacture;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-01-18 16:26
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_line_output")
public class LineOutputEntity extends Model<LineOutputEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 产量id
     */
    @TableId(value = "output_id", type = IdType.AUTO)
    private Integer outputId;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 时间
     */
    @TableField(value = "time")
    private Date time;

    /**
     * 所在年份的周数
     */
    @TableField(value = "week_of_year")
    private Integer weekOfYear;

    /**
     * 产量（小时）
     */
    @TableField(value = "output")
    private Integer output;

    /**
     * 当周平均产量（小时）
     */
    @TableField(value = "week_average_output")
    private Double weekAverageOutput;

    /**
     * 当月平均产量（小时）
     */
    @TableField(value = "month_average_output")
    private Double monthAverageOutput;

    /**
     * 当周最高产量（小时）
     */
    @TableField(value = "week_max_output")
    private Integer weekMaxOutput;

    /**
     * 当月最高产量（小时）
     */
    @TableField(value = "month_max_output")
    private Integer monthMaxOutput;

    /**
     * 产量最高记录（小时）
     */
    @TableField(value = "max_record_output")
    private Integer maxRecordOutput;

    /**
     * 一周产量
     */
    @TableField(exist = false)
    private Integer weekSum;

    /**
     * 一周产量
     */
    @TableField(exist = false)
    private Integer monthSum;


    @Override
    public Serializable pkVal() {
        return this.outputId;
    }

}
