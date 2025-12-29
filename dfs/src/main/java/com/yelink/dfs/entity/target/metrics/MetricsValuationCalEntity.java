package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.valuation.ValuationCalResourceTypeEnum;
import com.yelink.dfs.constant.valuation.ValuationCalStateEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_metrics_valuation_cal")
public class MetricsValuationCalEntity extends Model<MetricsValuationCalEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工资配置id
     */
    @TableField(value = "valuation_config_id")
    @OpLogField(name = "工资配置id", isKey = true)
    private Integer valuationConfigId;

    /**
     * 用户名
     */
    @TableField(value = "username")
    @OpLogField(name = "用户名")
    private String username;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    @OpLogField(name = "工单号")
    private String workOrderNumber;

    /**
     * 工作中心id
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;
    @TableField(value = "work_center_name")
    @OpLogField(name = "工作中心名称")
    private String workCenterName;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;
    @TableField(value = "line_name")
    @OpLogField(name = "产线名称")
    private String lineName;


    @TableField(value = "device_name")
    @OpLogField(name = "设备名称")
    private String deviceName;


    @TableField(value = "team_name")
    @OpLogField(name = "班组名称")
    private String teamName;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    @OpLogField(name = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @TableField(value = "material_name")
    @OpLogField(name = "物料名称")
    private String materialName;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 算出的数量
     */
    @TableField(value = "cal_count")
    @OpLogField(name = "算出的数量")
    private BigDecimal calCount;

    /**
     * 算出的时长: h
     */
    @TableField(value = "cal_duration_h")
    @OpLogField(name = "算出的时长: h")
    private BigDecimal calDurationH;

    /**
     * 审核的数量
     */
    @TableField(value = "audit_count")
    @OpLogField(name = "审核的数量")
    private BigDecimal auditCount;

    /**
     * 审核的时长: h
     */
    @TableField(value = "audit_duration_h")
    @OpLogField(name = "审核的时长: h")
    private BigDecimal auditDurationH;

    /**
     * 工资
     */
    @TableField(value = "valuation")
    @OpLogField(name = "工资")
    private BigDecimal valuation;

    /**
     * 审核人
     */
    @TableField(value = "auditor")
    @OpLogField(name = "审核人")
    private String auditor;

    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "audit_time")
    @OpLogField(name = "审核时间", formatter = DateFormatter.class)
    private Date auditTime;

    /**
     * @see ValuationCalStateEnum
     * 工资状态
     */
    @TableField(value = "state")
    @OpLogField(name = "工资状态")
    private Integer state;

    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "record_date")
    @OpLogField(name = "记录日期", formatter = DateFormatter.class)
    private Date recordDate;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 数据来源类型
     */
    @TableField(value = "resource_type")
    private ValuationCalResourceTypeEnum resourceType;
    /**
     * 数据来源id集合
     */
    @TableField(value = "resource_ids")
    private String resourceIds;

    @TableField(value = "audit_unit_price")
    @OpLogField(name = "审核单价")
    private BigDecimal auditUnitPrice;
}
