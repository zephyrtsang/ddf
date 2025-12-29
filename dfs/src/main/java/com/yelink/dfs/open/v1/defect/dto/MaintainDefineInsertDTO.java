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
public class MaintainDefineInsertDTO {



    @Schema(description = "维修编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainCode;


    @Schema(description = "维修名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainName;


    @Schema(description = "维修类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainType;


    @Schema(description = "维修描述")
    private String description;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "创建人")
    private String createBy;



    public static MaintainDefineEntity convertToEntity(MaintainDefineInsertDTO dto) {
        return MaintainDefineEntity.builder()
                .maintainCode(dto.getMaintainCode())
                .maintainName(dto.getMaintainName())
                .maintainType(dto.getMaintainType())
                .description(dto.getDescription())
                .remark(dto.getRemark())
                .createBy(dto.getCreateBy())
                .build();
    }


}

