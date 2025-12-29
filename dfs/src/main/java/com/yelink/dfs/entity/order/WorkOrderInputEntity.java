package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 工单投入记录表
 *
 * @author Chensn
 * @Date 2022-06-21 09:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_input")
public class WorkOrderInputEntity extends Model<WorkOrderInputEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 投入数
     */
    @Schema(description = "投入数")
    @TableField(value = "input")
    private Double input;

    /**
     * 操作时间
     */
    @Schema(description = "操作时间")
    @TableField(value = "create_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;


    /**
     * 归属日期
     */
    @Schema(description = "归属日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "report_date")
    private Date reportDate;


    /**
     * 操作人
     */
    @Schema(description = "操作人")
    @TableField(value = "operation")
    private String operation;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
