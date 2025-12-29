package com.yelink.dfs.open.v2.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
public class AppLineSelectV2DTO {

    /**
     * 小程序id
     */
    @Schema(description = "小程序id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "小程序id不能为空")
    private String appId;

    /**
     * 制造单元编号
     */
    @Schema(description = "制造单元编号")
    private String productionLineCode;

    /**
     * 制造单元名称
     */
    @Schema(description = "制造单元名称")
    private String name;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    public String gname;

    /**
     * 制造单元类型名称
     */
    @Schema(description = "制造单元类型")
    public String modelName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

}
