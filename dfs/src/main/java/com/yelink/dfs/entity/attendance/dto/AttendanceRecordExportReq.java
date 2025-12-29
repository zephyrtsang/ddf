package com.yelink.dfs.entity.attendance.dto;

import com.yelink.dfs.open.v2.user.dto.AttendanceRecordQueryDTO;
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
public class AttendanceRecordExportReq extends AttendanceRecordQueryDTO {

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

}
