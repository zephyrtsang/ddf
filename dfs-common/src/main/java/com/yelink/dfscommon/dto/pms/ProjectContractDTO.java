package com.yelink.dfscommon.dto.pms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/12/12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProjectContractDTO {

    /**
     * id
     */
    @Schema(description = "projectDefineId")
    private Integer projectDefineId;

    /**
     * id
     */
    @Schema(description = "relationId")
    private Integer relationId;

    /**
     * id
     */
    @Schema(description = "contractId")
    private Integer contractId;

    /**
     * 用户名
     */
    @Schema(description = "type")
    private String type;

}
