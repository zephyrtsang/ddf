package com.yelink.dfs.open.v1.defect.dto;

import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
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
public class MaintainDefineUpdateDTO {



    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer maintainId;


    @Schema(description = "维修编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainCode;


    @Schema(description = "维修名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainName;


    @Schema(description = "维修类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainType;


    @Schema(description = "状态, 详见枚举查询列表")
    private Integer state;


    @Schema(description = "维修描述")
    private String description;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "修改人")
    private String updateBy;


    public static MaintainDefineEntity convertToEntity(MaintainDefineUpdateDTO dto) {
        return MaintainDefineEntity.builder()
                .maintainId(dto.getMaintainId())
                .maintainCode(dto.getMaintainCode())
                .maintainName(dto.getMaintainName())
                .maintainType(dto.getMaintainType())
                .state(dto.getState())
                .description(dto.getDescription())
                .remark(dto.getRemark())
                .updateBy(dto.getUpdateBy())
                .build();
    }


}

