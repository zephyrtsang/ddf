package com.yelink.dfscommon.dto.pushdown.item;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownTreeInsertDTO {

    /**
     * 编码
     */
    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 父编码
     */
    @Schema(description = "父路径", requiredMode = Schema.RequiredMode.REQUIRED)
    private String parentFullPathCode;

    /**
     * appId
     */
    @Schema(description = "applicationId,即小程序id")
    private String appId;

    /**
     * url
     */
    @Schema(description = "前端路由")
    private String url;

    /**
     * 类型编码
     */
    @Schema(description = "单据类型编码，一般和编码相同", requiredMode = Schema.RequiredMode.REQUIRED)
    private String typeCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;


}
