package com.yelink.dfs.open.v1.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shenzm
 * @Date 2022/10/11 20:12
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CraftTemplatePushDownDTO {
    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String craftCode;
    /**
     * 模板编号
     */
    @Schema(description = "模板编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String templateCode;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

}
