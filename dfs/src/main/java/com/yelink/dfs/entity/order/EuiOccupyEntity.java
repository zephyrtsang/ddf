package com.yelink.dfs.entity.order;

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

import java.util.Date;



/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/29
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_eui_occupy")
public class EuiOccupyEntity extends Model<EuiOccupyEntity> {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * eui
     */
    @TableField(value = "eui")
    private String eui;
    /**
     * 开始时间
     */
    @TableField(value = "start_time")
    private Date startTime;
    /**
     * 结束时间
     */
    @TableField(value = "end_time")
    private Date endTime;
    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;
    /**
     * 产线编码
     */
    @TableField(value = "line_code")
    private String lineCode;
    /**
     * 产线名称
     */
    @TableField(value = "line_name")
    private String lineName;
    /**
     * 单号
     */
    @TableField(value = "number")
    private String number;
    /**
     * 类型 workOrder/operationOrder
     */
    @TableField(value = "type")
    private String type;

}
