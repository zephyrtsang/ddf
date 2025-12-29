package com.yelink.dfs.open.v1.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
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
public class MaintainDefineDTO {

    @Schema(description = "主键")
    private Integer maintainId;


    @Schema(description = "维修编号")
    private String maintainCode;


    @Schema(description = "维修名称")
    private String maintainName;


    @Schema(description = "维修类型")
    private String maintainType;


    @Schema(description = "状态")
    private Integer state;


    @Schema(description = "维修描述")
    private String description;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "修改人")
    private String updateBy;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "修改时间")
    private Date updateTime;


    @Schema(description = "状态")
    private String stateName;


    @Schema(description = "维修类型名称")
    private String maintainTypeName;


    public static MaintainDefineEntity convertToEntity(MaintainDefineDTO dto) {
        return MaintainDefineEntity.builder()
                .maintainId(dto.getMaintainId())
                .maintainCode(dto.getMaintainCode())
                .maintainName(dto.getMaintainName())
                .maintainType(dto.getMaintainType())
                .state(dto.getState())
                .description(dto.getDescription())
                .remark(dto.getRemark())
                .createBy(dto.getCreateBy())
                .updateBy(dto.getUpdateBy())
                .createTime(dto.getCreateTime())
                .updateTime(dto.getUpdateTime())
                .stateName(dto.getStateName())
                .maintainTypeName(dto.getMaintainTypeName())
                .build();
    }

    public static MaintainDefineDTO convertToDto(MaintainDefineEntity entity) {
        return MaintainDefineDTO.builder()
                .maintainId(entity.getMaintainId())
                .maintainCode(entity.getMaintainCode())
                .maintainName(entity.getMaintainName())
                .maintainType(entity.getMaintainType())
                .state(entity.getState())
                .description(entity.getDescription())
                .remark(entity.getRemark())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .stateName(entity.getStateName())
                .maintainTypeName(entity.getMaintainTypeName())
                .build();
    }


}

