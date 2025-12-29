package com.yelink.dfs.open.v1.defect.dto;

import cn.hutool.json.JSONUtil;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectSchemeUpdateDTO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer schemeId;


    @Schema(description = "方案名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String schemeName;


    @Schema(description = "质检方案类型，详见枚举查询列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String schemeType;


    @Schema(description = "质检方案关联类型，详见枚举查询列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String type;


    @Schema(description = "状态, 详见枚举查询列表")
    private Integer status;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "方案的不良定义列表")
    private List<InnerDefectDefineDTO> defineEntities;


    @Schema(description = "合格检查: 0-否 1-是", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Boolean qualifiedCheck;



    @Data
    private static class InnerDefectDefineDTO {

        @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        private Integer defectId;


        @Schema(description = "备注信息")
        private String schemeRemark;
    }

    public DefectSchemeEntity convertToEntity() {
        return JSONUtil.toBean(JSONUtil.toJsonStr(this), DefectSchemeEntity.class);
    }

}

