package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单同步DTO
 *
 * 同步逻辑说明：
 * - 根据用料清单编号判断：不存在则新增，存在则更新
 * - 新增用料清单：所有子物料都作为新增处理
 * - 更新用料清单：
 *   * 有ID的子物料：进行更新操作，智能合并现有数据
 *   * 无ID的子物料：进行新增操作，作为新的子物料行
 *   * 支持混合操作：同一个用料清单可以同时包含更新和新增的子物料
 *   * 数据保护：现有子物料的未更新字段会被自动保留
 *
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListSyncDTO {

    /**
     * 生产工单用料清单列表
     */
    @Schema(description = """
            生产工单用料清单列表，支持同步操作（新增或更新）。
            根据用料清单编号自动判断是新增还是更新操作。
            更新时支持子物料的混合操作（有ID更新，无ID新增）。
            """, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "生产工单用料清单列表不能为空")
    @Valid
    private List<WorkOrderMaterialListUpdateInsertDTO> materialLists;

}
