package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021-03-17 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_work_order_line_day_count")
public class RecordWorkOrderLineDayCountEntity extends Model<RecordWorkOrderLineDayCountEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 投入数
     */
    @TableField(value = "input")
    private Double input;

    /**
     * 完成数量
     */
    @TableField(value = "count")
    private Double count;

    /**
     * 不合格数量
     */
    @TableField(value = "unqualified")
    private Double unqualified;
    /**
     * 返修良品数
     */
    @TableField(value = "repair_qualified_number")
    private Double repairQualifiedNumber;
    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;
    /**
     * 产线名称
     */
    @TableField(exist = false)
    private String lineName;
    /**
     * 物料编号
     */
    @TableField(value = "material_code")
    private String materialCode;
    /**
     * 上报人
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;
    /**
     * 时间
     */
    @TableField(exist = false)
    private String date;

    /**
     * 班组id
     */
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;


    @TableField(exist = false)
    @JsonIgnore
    private Double directAccessQuantity;

    @TableField(exist = false)
    @JsonIgnore
    private Double flowCodeReportQuantity;
}
