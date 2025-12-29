package com.yelink.dfs.open.v2.bom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author xuxinyu
 * @date 2025/10/17 9:27
 */
@Data
public class BomExportReq extends BomQueryDTO{

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 是否导出多级bom
     */
    @Schema(description = "是否导出多级bom")
    private Boolean exportMultiLevelBom;

    /**
     * 是否导出替代关系
     */
    @Schema(description = "是否导出替代关系")
    private Boolean exportReplaceMaterial = false;

}
