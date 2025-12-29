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

/**
 * 工单履历能耗
 * @author shiqidi
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_work_order_resume_consumption")
public class RecordWorkOrderResumeConsumptionEntity extends Model<RecordWorkOrderResumeConsumptionEntity> {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单履历id
     */
    @TableField(value = "resume_id")
    private Integer resumeId;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;


    /**
     * 起始值
     */
    @TableField(value = "start_val")
    private Double startVal;

    /**
     * 截止值
     */
    @TableField(value = "end_val")
    private Double endVal;
}
