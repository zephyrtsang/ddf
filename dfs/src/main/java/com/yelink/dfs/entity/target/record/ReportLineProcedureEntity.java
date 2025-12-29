package com.yelink.dfs.entity.target.record;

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

import java.util.Date;

/**
 * 工单工序报工
 * @author shiqidi
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_report_line_procedure")
public class ReportLineProcedureEntity extends Model<ReportLineProcedureEntity> {


    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "上报方式")
    @TableField(value = "type")
    private String type;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 是否最后一道工序
     */
    @Schema(description = "是否最后一道工序")
    @TableField(value = "last_procedure")
    private Boolean lastProcedure;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    @TableField(value = "line_id")
    private Integer lineId;

    @Schema(description = "班组id")
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    @TableField(value = "shift_id")
    private Integer shiftId;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    @TableField(value = "quality_level")
    private String qualityLevel;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 上报日期
     */
    @Schema(description = "上报日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "record_date")
    private Date recordDate;

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * （工单）操作员 多个逗号隔开
     */
    @Schema(description = "操作员")
    @TableField(value = "operator")
    private String operator;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    @TableField(value = "user_name")
    private String userName;

    /**
     * 批次
     */
    @Schema(description = "批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 批次备注
     */
    @Schema(description = "批次备注")
    @TableField(value = "batch_remark")
    private String batchRemark;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    @TableField(value = "effective_hours")
    private Double effectiveHours;

    /**
     * 单重
     */
    @TableField(value = "scale_factor")
    private Double scaleFactor;
    /**
     * 总重
     */
    @TableField(value = "total_scale")
    private Double totalScale;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    @TableField(value = "defect_desc")
    private String defectDesc;

    @Schema(description = "图片地址, 按逗号分隔")
    @TableField(value = "pic_urls")
    private String picUrls;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
    @TableField(value = "resource_device_code")
    private String resourceDeviceCode;

    /**
     * 关联资源-设备名称
     */
    @Schema(description = "关联资源-设备名称")
    @TableField(value = "resource_device_name")
    private String resourceDeviceName;

    /**
     * 关联资源-班组code
     */
    @Schema(description = "关联资源-班组编码")
    @TableField(value = "resource_team_code")
    private String resourceTeamCode;

    /**
     * 关联资源-班组名称
     */
    @Schema(description = "关联资源-班组名称")
    @TableField(value = "resource_team_name")
    private String resourceTeamName;

    /**
     * 关联资源-产线Code
     */
    @Schema(description = "关联资源-制造单元编码")
    @TableField(value = "resource_line_code")
    private String resourceLineCode;

    /**
     * 关联资源-产线名称
     */
    @Schema(description = "关联资源-产线名称")
    @TableField(value = "resource_line_name")
    private String resourceLineName;

    @TableField("work_center_type")
    private String workCenterType;


}
