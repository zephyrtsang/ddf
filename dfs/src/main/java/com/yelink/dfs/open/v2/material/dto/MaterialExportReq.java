package com.yelink.dfs.open.v2.material.dto;

import lombok.Data;

/**
 * ProductOrderExportReq.
 *
 * @author cwp
 * @date 2025/8/22 15:23
 */
@Data
public class MaterialExportReq extends MaterialQueryDTO {
    /**
     * 导出模板的id
     */
    private Integer templateId;
    
}
