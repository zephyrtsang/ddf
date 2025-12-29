package com.yelink.dfs.open.v1.defect.dto;

import com.yelink.dfs.entity.defect.DefectDefineEntity;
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
public class DefectDefineInsertDTO {



    @Schema(description = "不良编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String defectCode;


    @Schema(description = "不良名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String defectName;


    @Schema(description = "不良类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String defectType;


    @Schema(description = "不良描述")
    private String description;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "创建人")
    private String createBy;




    public static DefectDefineEntity convertToEntity(DefectDefineInsertDTO dto) {
        return DefectDefineEntity.builder()
                .defectCode(dto.getDefectCode())
                .defectName(dto.getDefectName())
                .defectType(dto.getDefectType())
                .description(dto.getDescription())
                .remark(dto.getRemark())
                .createBy(dto.getCreateBy())
                .build();
    }



}

