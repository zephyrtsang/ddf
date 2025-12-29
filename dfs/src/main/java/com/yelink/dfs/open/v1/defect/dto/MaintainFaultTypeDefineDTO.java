package com.yelink.dfs.open.v1.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 *
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainFaultTypeDefineDTO {


    @Schema(description = "id")
    private Integer id;


    @Schema(description = "故障类型定义code")
    private String maintainFaultCode;


    @Schema(description = "故障类型定义名称")
    private String maintainFaultName;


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


    @Schema(description = "创建人nickname")
    private String createUserName;


    @Schema(description = "修改人nickname")
    private String updateUserName;

    public static MaintainFaultTypeDefineDTO convertToDto(MaintainFaultTypeDefineEntity entity) {
        return MaintainFaultTypeDefineDTO.builder()
                .id(entity.getId())
                .maintainFaultCode(entity.getMaintainFaultCode())
                .maintainFaultName(entity.getMaintainFaultName())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .createUserName(entity.getCreateUserName())
                .updateUserName(entity.getUpdateUserName())
                .build();
    }
}
