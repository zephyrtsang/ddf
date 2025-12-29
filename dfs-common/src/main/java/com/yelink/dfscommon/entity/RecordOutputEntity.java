package com.yelink.dfscommon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-07-21 17:39
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_output")
public class RecordOutputEntity extends Model<RecordOutputEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 计划数量
     */
    @TableField(value = "planQuantity")
    private Double planQuantity;

    /**
     * 完成数量
     */
    @TableField(value = "completed")
    private Double completed;

    /**
     * 计划完成的工单的工单数
     */
    @TableField(value = "order_plan_Quantity")
    private Double orderPlanQuantity;

    /**
     * 完成的工单的工单数
     */
    @TableField(value = "order_completed")
    private Double orderCompleted;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date time;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 参考值（yml配置）
     */
    @TableField(exist = false)
    private Double referenceValue;

    @TableField(exist = false)
    private Double workOrderFinishRate;

    @TableField(exist = false)
    private Double outputFinishRate;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
