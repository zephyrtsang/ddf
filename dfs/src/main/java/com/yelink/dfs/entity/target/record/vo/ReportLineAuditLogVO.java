package com.yelink.dfs.entity.target.record.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工单工序报工出参
 *
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportLineAuditLogVO {


    @Schema(description = "Id")
    private Integer id;

    @Schema(description = "报工记录id")
    private Integer reportLineId;

    @Schema(description = "审核完成数")
    private Double auditCount;

    @Schema(description = "审核不良数")
    private Double auditUnqualified;

    @Schema(description = "审核人员工时")
    private Double auditHumanHour;

    @Schema(description = "审核人")
    private String auditor;

    @Schema(description = "审核人中文名")
    private String auditorName;

    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date auditTime;

}
