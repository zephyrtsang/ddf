package com.yelink.dfs.entity.target.record.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import com.yelink.dfs.config.unit.ReportLineProcedure2MaterialFormatter;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
public class ReportLineProcedureUpdateDTO {

    @NotNull
    @UnitColumn(formatClass = ReportLineProcedure2MaterialFormatter.class)
    private Integer id;
//
//    private Integer lineId;
//
//    private Integer deviceId;

    private Integer shiftId;

    private String qualityLevel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @NotNull
    @Min(0)
    @UnitFormatColumn
    private Double finishCount;
    @UnitFormatColumn
    private Double unqualified;

    private String operator;

    private String batch;

    private Double scaleFactor;

    private Double totalScale;

    private String defectDesc;

    private List<String> picUrlList;
}
