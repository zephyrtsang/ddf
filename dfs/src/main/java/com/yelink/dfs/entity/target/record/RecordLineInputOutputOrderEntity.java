package com.yelink.dfs.entity.target.record;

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
 * @author xiong
 * @Date 2021-10-19 14:24
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_line_input_output_order")
public class RecordLineInputOutputOrderEntity extends Model<RecordLineInputOutputOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order")
    private String workOrder;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 投入数
     */
    @TableField(value = "input")
    private Double input;
    /**
     * 产出数
     */
    @TableField(value = "output")
    private Double output;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 时间(字符串格式)
     */
    @TableField(exist = false)
    private String timeStr;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
