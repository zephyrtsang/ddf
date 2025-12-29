package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 生产工单报表-汇总统计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkOrderTotalStatisticsSelectDTO extends CommSelectPageDTO {

    @Schema(description = "产品编码")
    private String materialCode;

    @Schema(description = "产品名称")
    private String materialName;

    @Schema(description = "生产单元名称")
    private String productionBasicUnitName;

    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 生产单元
     */
    private Integer productionBasicUnitId;

    private String dateRange;

    /**
     * 记录日期开始时间
     */
    private String recordDateStart;
    /**
     * 记录日期结束时间
     */
    private String recordDateEnd;

    /**
     * 工作中心
     */
    private Integer workCenterId;

    /**
     * 生产单元
     */
    private List<Integer> productionBasicUnitIds;

    /**
     * 工作中心
     */
    private List<Integer> workCenterIds;

    /**
     * 物料编码
     */
    private List<String> materialCodes;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;
}
