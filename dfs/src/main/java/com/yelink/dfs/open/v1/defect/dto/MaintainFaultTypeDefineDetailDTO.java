package com.yelink.dfs.open.v1.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class MaintainFaultTypeDefineDetailDTO {


    /**
     * 故障类型定义编码
     */
    @Schema(description = "故障类型定义编码")
    private String maintainFaultCode;


}

