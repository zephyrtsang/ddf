package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 制造单元详情查询DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionLineDetailQueryDTO {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    employeeList:绑定员工信息
                    lineFileUrlList:产线附件地址列表
                    producingWorkOrderList:正在生产的工单列表
                    """)
    private List<String> queryAddition;

    /**
     * 制造单元编码（优先使用）
     */
    @Schema(description = "制造单元编码（优先使用）")
    private String productionLineCode;

    /**
     * 制造单元ID（编码为空时使用）
     */
    @Schema(description = "制造单元ID（编码为空时使用）")
    private Integer productionLineId;

}
