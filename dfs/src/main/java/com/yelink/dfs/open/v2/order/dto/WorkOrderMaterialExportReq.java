package com.yelink.dfs.open.v2.order.dto;

import lombok.Data;

/**
 * ProductOrderExportReq.
 *
 * @author cwp
 * @date 2025/8/22 15:23
 */
@Data
public class WorkOrderMaterialExportReq extends WorkOrderMaterialListQueryDTO {
    /**
     * 导出模板的id
     */
    private Integer templateId;
    
}
