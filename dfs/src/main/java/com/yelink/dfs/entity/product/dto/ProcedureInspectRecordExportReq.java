package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.open.v2.procedure.dto.ProcedureInspectRecordQueryDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 20:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectRecordExportReq extends ProcedureInspectRecordQueryDTO {

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

}
