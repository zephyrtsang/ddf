package com.yelink.dfs.open.v2.defect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 获取打卡记录入参
 * @author shiqidi
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RecordWorkOrderUnqualifiedExportReq extends RecordWorkOrderUnqualifiedQueryDTO {

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

    /**
     * 导出类型：不良总览defect.record.sum,不良明细defect.record.detail
     */
    private String exportType;

}
