package com.yelink.dfs.entity.reporter.dto;


import com.yelink.dfs.open.v2.order.dto.ReportQueryDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 报工记录-请求DTO
 *
 * @author liangyurong
 * @date 2022-08-22
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ReporterRecordExportReq extends ReportQueryDTO {

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

}

