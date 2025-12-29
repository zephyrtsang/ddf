package com.yelink.dfs.open.v1.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordSelectDTO {

    @Schema(description = "工单号")
    private String workOrder;
    @Schema(description = "工单号s")
    private List<String> workOrderNumbers;

    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "不良类型")
    private String defectType;
    /**
     * 是否过滤合格记录
     */
    @Schema(description = "是否过滤合格记录")
    private Boolean isFilterQualified;

    @Schema(description = "创建时间起始")
    private String start;

    @Schema(description = "创建时间截止")
    private String end;

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "分页大小")
    private Integer size;

}

