package com.yelink.dfs.entity.oplog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 操作日志导出请求DTO
 *
 * @author cwp
 */
@Data
public class OpLogExportReq extends OpLogListQueryDTO {

    /**
     * 导出模板的id
     */
    @Schema(description = "导出模板的id")
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    @Schema(description = "导出模板要填充数据的sheetName")
    private String templateSheetName;
}

