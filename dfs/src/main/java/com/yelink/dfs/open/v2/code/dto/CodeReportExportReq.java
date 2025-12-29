package com.yelink.dfs.open.v2.code.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 *
 * @author shiqidi
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CodeReportExportReq extends CodeReportQueryDTO {

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

}
