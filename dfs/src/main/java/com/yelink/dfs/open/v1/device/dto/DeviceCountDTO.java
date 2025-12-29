package com.yelink.dfs.open.v1.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class DeviceCountDTO {

    @Schema(description = "车间ID")
    private Integer gridId;

    @Schema(description = "产线ID")
    private Integer lineId;
}
