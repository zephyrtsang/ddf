package com.yelink.dfs.entity.target.record.dto;

import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * 报工记录审核入参
 * @author idea
 */
@Data
@ToString
public class ReportLineAuditDTO{

    @Schema(description = "报工记录id")
    @NotNull
    @OpLogField(name = "报工记录id", isKey = true)
    private Integer reportLineId;

    @Schema(description = "审核完成数")
    private Double auditCount;

    @Schema(description = "审核不良数")
    private Double auditUnqualified;

    @Schema(description = "审核人员工时")
    private Double auditHumanHour;

}
