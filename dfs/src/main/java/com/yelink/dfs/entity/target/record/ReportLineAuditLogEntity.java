package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 报工记录审核日志
 * @author shiqidi
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag
@TableName("dfs_report_line_audit_log")
public class ReportLineAuditLogEntity extends Model<ReportLineAuditLogEntity> {


    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "报工记录id")
    @TableField(value = "report_line_Id")
    @OpLogField(name = "报工记录id", isKey = true)
    private Integer reportLineId;

    @Schema(description = "审核完成数")
    @TableField("audit_count")
    @OpLogField(name = "审核完成数")
    private Double auditCount;

    @Schema(description = "审核不良数")
    @TableField("audit_unqualified")
    @OpLogField(name = "审核不良数")
    private Double auditUnqualified;

    @Schema(description = "审核人员工时")
    @TableField("audit_human_hour")
    @OpLogField(name = "审核人员工时")
    private Double auditHumanHour;

    @Schema(description = "审核人")
    @TableField("auditor")
    @OpLogField(name = "审核人")
    private String auditor;

    @Schema(description = "审核时间")
    @TableField("audit_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @OpLogField(name = "审核时间", formatter = DateFormatter.class)
    private Date auditTime;


}
