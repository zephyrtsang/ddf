package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSelectDTO {
    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;

    /**
     * 工位编号
     */
    @Schema(description = "工位编号")
    private String fcode;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    private String deviceCode;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    private String teamCode;


    /**
     * 条码号
     */
    @Schema(description = "条码号")
    private String code;
}
