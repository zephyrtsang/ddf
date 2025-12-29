package com.yelink.dfs.open.v1.defect.dto;

import cn.hutool.json.JSONUtil;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TypeEnumInsertDTO {

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String code;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String name;

    @Schema(description = "创建人")
    private String createByName;

    public TypeEnumDTO convertToEntity() {
        return JSONUtil.toBean(JSONUtil.toJsonStr(this), TypeEnumDTO.class);
    }

}
