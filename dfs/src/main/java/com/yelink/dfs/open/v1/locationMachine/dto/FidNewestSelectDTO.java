package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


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
public class FidNewestSelectDTO {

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
     * 生产工单编号
     */
    @Schema(description = "生产工单编号")
    private String workOrderNumber;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private  Integer craftProcedureId;
}
