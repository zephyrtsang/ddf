package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderNumbersDTO {

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> workOrderNumbers;

    /**
     * 工艺配置过滤条件(craftTemplate--关联工艺模板  craft--关联工艺  noCraft--无工艺配置)
     */
    private String craftConditionFilter;

}
