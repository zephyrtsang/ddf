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
public class DefectDefineUpdateDTO {


    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer defectId;


    @Schema(description = "不良编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String defectCode;


    @Schema(description = "不良名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String defectName;


    @Schema(description = "不良类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String defectType;


    @Schema(description = "状态, 详见枚举查询列表")
    private Integer state;


    @Schema(description = "不良描述")
    private String description;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "修改人")
    private String updateBy;



    public static DefectDefineEntity convertToEntity(DefectDefineUpdateDTO dto) {
        return DefectDefineEntity.builder()
                .defectId(dto.getDefectId())
                .defectCode(dto.getDefectCode())
                .defectName(dto.getDefectName())
                .defectType(dto.getDefectType())
                .state(dto.getState())
                .description(dto.getDescription())
                .remark(dto.getRemark())
                .updateBy(dto.getUpdateBy())
                .build();
    }



}

