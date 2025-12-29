package com.yelink.dfs.open.v1.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectDefineDTO {


    @Schema(description = "主键")
    private Integer defectId;


    @Schema(description = "不良编号")
    private String defectCode;


    @Schema(description = "不良名称")
    private String defectName;


    @Schema(description = "不良类型")
    private String defectType;


    @Schema(description = "状态")
    private Integer state;


    @Schema(description = "不良描述")
    private String description;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Schema(description = "状态")
    private String stateName;


    @Schema(description = "不良类型")
    private String defectTypeName;


    public static DefectDefineEntity convertToEntity(DefectDefineDTO dto) {
        return DefectDefineEntity.builder()
                .defectId(dto.getDefectId())
                .defectCode(dto.getDefectCode())
                .defectName(dto.getDefectName())
                .defectType(dto.getDefectType())
                .state(dto.getState())
                .description(dto.getDescription())
                .remark(dto.getRemark())
                .createBy(dto.getCreateBy())
                .updateBy(dto.getUpdateBy())
                .createTime(dto.getCreateTime())
                .updateTime(dto.getUpdateTime())
                .stateName(dto.getStateName())
                .defectTypeName(dto.getDefectTypeName())
                .build();
    }

    public static DefectDefineDTO convertToDto(DefectDefineEntity entity) {
        return DefectDefineDTO.builder()
                .defectId(entity.getDefectId())
                .defectCode(entity.getDefectCode())
                .defectName(entity.getDefectName())
                .defectType(entity.getDefectType())
                .state(entity.getState())
                .description(entity.getDescription())
                .remark(entity.getRemark())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .stateName(entity.getStateName())
                .defectTypeName(entity.getDefectTypeName())
                .build();
    }


}

