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
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_invest_check_result")
public class WorkOrderInvestCheckResultEntity extends Model<WorkOrderInvestCheckResultEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 生产工单投产检查结果明细
     */
    @TableField(value = "invest_check_result_detail")
    private String investCheckResultDetail;

    /**
     * 投产检查人
     */
    @Schema(description = "投产检查人")
    @TableField(value = "result_by")
    private String resultBy;

    /**
     * 投产检查时间
     */
    @Schema(description = "投产检查时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "result_time")
    private Date resultTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
