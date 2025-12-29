package com.yelink.dfs.open.v1.defect.dto;

import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shiqidi
 *
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainFaultTypeDefineInsertDTO {

    @Schema(description = "故障类型定义code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainFaultCode;


    @Schema(description = "故障类型定义名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String maintainFaultName;



    public static MaintainFaultTypeDefineEntity convertToEntity(MaintainFaultTypeDefineInsertDTO entity) {
        return MaintainFaultTypeDefineEntity.builder()
                .maintainFaultCode(entity.getMaintainFaultCode())
                .maintainFaultName(entity.getMaintainFaultName())
                .build();
    }
}
