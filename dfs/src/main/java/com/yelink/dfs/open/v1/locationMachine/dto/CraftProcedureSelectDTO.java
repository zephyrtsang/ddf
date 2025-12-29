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
public class CraftProcedureSelectDTO {
    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "工位code")
    String fcode;

    /**
     * 生产工单编号
     */
    @Schema(description = "生产工单编号")
    private String workOrderNumber;
}
