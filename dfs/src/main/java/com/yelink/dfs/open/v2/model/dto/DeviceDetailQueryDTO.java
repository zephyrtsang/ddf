package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 设备详情查询DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDetailQueryDTO {

    /**
     * 设备编码（优先使用）
     */
    @Schema(description = "设备编码（优先使用）")
    private String deviceCode;

    /**
     * 设备ID（编码为空时使用）
     */
    @Schema(description = "设备ID（编码为空时使用）")
    private Integer deviceId;

}
