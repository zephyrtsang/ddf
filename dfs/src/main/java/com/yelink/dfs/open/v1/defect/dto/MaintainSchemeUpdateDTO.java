package com.yelink.dfs.open.v1.defect.dto;

import cn.hutool.json.JSONUtil;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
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
public class MaintainSchemeUpdateDTO {

    @Schema(description = "主键")
    @NotNull
    private Integer schemeId;


    @Schema(description = "维修方案名称")
    @NotNull
    private String schemeName;


    @Schema(description = "维修方案类型, 详见枚举查询列表")
    @NotNull
    private String schemeType;


    @Schema(description = "维修方案关联类型, 详见枚举查询列表")
    @NotNull
    private String type;


    @Schema(description = "状态, 详见枚举查询列表")
    private Integer status;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "维修定义列表")
    private List<InnerMaintainDefineDTO> defineEntities;


    @Schema(description = "故障工位列表")
    @NotEmpty
    private List<FacDTO> facDTOS;


    @Schema(description = "故障类型列表")
    @NotEmpty
    private List<TypeEnumDTO> faultTypes;


    @Data
    private static class InnerMaintainDefineDTO {

        @Schema(description = "主键")
        @NotNull
        private Integer maintainId;

        @Schema(description = "备注")
        private String remark;
    }


    public MaintainSchemeEntity convertToEntity() {
        return JSONUtil.toBean(JSONUtil.toJsonStr(this), MaintainSchemeEntity.class);
    }


}

