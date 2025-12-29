package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 物料替代方案关联的物料
 *
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_inspect_sheet_check_record")
public class WorkOrderInspectSheetCheckRecordEntity extends Model<WorkOrderInspectSheetCheckRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 送检单编码
     */
    @TableField(value = "inspect_sheet_code")
    private String inspectSheetCode;

    /**
     * 送检触发条件
     */
    @TableField(value = "inspect_trigger_condition_code")
    private String inspectTriggerConditionCode;

    /**
     * 校验时间
     */
    @TableField(value = "time")
    private Date time;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
