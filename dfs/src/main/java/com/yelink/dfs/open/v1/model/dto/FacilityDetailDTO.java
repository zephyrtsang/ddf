package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FacilityDetailDTO {

    /**
     * 工位编号
     */
    @Schema(description = "工位编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

}
