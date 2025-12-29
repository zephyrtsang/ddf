package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectDefineDTO {

    @Schema(name = "质检方案id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer schemeId;

    @Schema(name = "不良项id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer defectId;

    @Schema(name = "不良项名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defectName;

    @Schema(name = "不良项类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defectType;

    @Schema(description = "不良项图片地址")
    private List<String> picUrls;

    @Schema(description = "备注")
    private String remark;

}
