package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序用料
 * @author idea
 */
@Data
@ToString
public class CraftProcedureDeviceTypeVO {

    @Schema(description = "Id")
    private Integer id;

    @Schema(description = "工艺id")
    private Integer craftId;

    @Schema(description = "工艺工序ID")
    private Integer procedureId;

    @Schema(description = "设备类型id")
    private Integer deviceModelId;

    @Schema(description = "设备类型名称")
    private String deviceTypeName;

}
