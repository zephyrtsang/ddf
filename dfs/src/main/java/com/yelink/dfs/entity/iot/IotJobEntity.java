package com.yelink.dfs.entity.iot;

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
 * @author zhuangweiqin
 * @Date 2021-07-15 10:03
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_iot_job")
public class IotJobEntity extends Model<IotJobEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模型编码
     */
    @TableField(value = "model_code")
    private String modelCode;

    /**
     * 任务编码
     */
    @TableField(value = "job_code")
    private String jobCode;

    /**
     * 任务ID
     */
    @TableField(value = "job_id")
    private Integer jobId;

    /**
     * 任务ID
     */
    @TableField(value = "device_code")
    private String deviceCode;

    /**
     * 任务ID
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 任务ID
     */
    @TableField(value = "type")
    private String type;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
