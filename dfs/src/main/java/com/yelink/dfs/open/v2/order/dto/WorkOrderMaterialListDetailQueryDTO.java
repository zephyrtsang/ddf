package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单详情查询DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListDetailQueryDTO {

    /**
     * 附加查询信息
     */
    @Schema(description = """
            relatedMaterialList:关联的物料列表
            materialFields:物料字段信息
            """)
    private List<String> queryAddition;

    /**
     * 生产工单用料清单编号（优先使用）
     */
    @Schema(description = "生产工单用料清单编号（优先使用）")
    private String materialListCode;

    /**
     * 生产工单用料清单ID（编号为空时使用）
     */
    @Schema(description = "生产工单用料清单ID（编号为空时使用）")
    private Integer materialListId;

}
