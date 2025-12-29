package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 销售报表-汇总统计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleOrderTotalStatisticsSelectDTO extends CommSelectPageDTO {
    /**
     * 客户名称
     */
    private String customerName;

    private String saleOrderNumber;

    private String salesmanCode;

    private String salesmanName;

    private String materialCode;

    private String materialName;

    /**
     * 记录日期开始时间
     */
    private String recordDateStart;
    /**
     * 记录日期结束时间
     */
    private String recordDateEnd;

    private String dateRange;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;
}
