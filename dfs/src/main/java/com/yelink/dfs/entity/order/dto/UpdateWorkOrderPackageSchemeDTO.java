package com.yelink.dfs.entity.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @Date 2022/4/22 10:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UpdateWorkOrderPackageSchemeDTO {

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;
    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String packageSchemeCode;

}
