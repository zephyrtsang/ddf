package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产工单每10min的快照
 */
@Data
@ToString
@TableName("dfs_work_order_10min_sum")
public class WorkOrder10minSumEntity {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @MetricsColumn(comment = "主键")
    private Integer id;

    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    @MetricsColumn(comment = "工单号", filedDefine = FieldDefine.DIMENSION)
    private String workOrderNumber;

    /**
     * 记录时间(取整10分)
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录时间", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.HOUR_DOWN)
    private Date recordTime;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "最新统计时间")
    private Date time;


    /**
     * 产出数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "完成数", remark = MetricsRemark.PRODUCE_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedQuantity;

    /**
     * 投入数量
     */
    @TableField(value = "input_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "投入数", remark = MetricsRemark.INPUT_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double inputQuantity;
}
