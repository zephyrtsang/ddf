package com.yelink.dfscommon.entity.dfs.dto;

import com.yelink.filter.domain.QueryDTO;
import lombok.Data;

/**
 * ProductOrderExportReq.
 *
 * @author cwp
 * @date 2025/8/22 15:23
 */
@Data
public class OrderSelectReq extends QueryDTO {
    /**
     * 按单查询或者按物料查询
     */
    private String showType;
    
}
