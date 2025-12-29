package com.yelink.dfs.open.v2.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 工单绑定的工单计划列表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPlanVO {

    @Schema(description = "时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date time;

    @UnitFormatColumn
    @Schema(description = "计划数")
    private Double planQuantity;

    @Schema(description = "生产资源类型(即制造单元/设备/班组，line/device/team)")
    private String productionBasicUnitType;

    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    @Schema(description = "是否主生产基本单元")
    private Boolean isMain;

    @UnitFormatColumn
    @Schema(description = "完成数")
    private Double finishCount;

    @UnitColumn
    @Schema(hidden = true)
    private String materialCode;

}