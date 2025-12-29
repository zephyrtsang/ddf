package com.yelink.dfs.open.v1.procedure.dto;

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
public class ProcedureDetailDTO {

    /**
     * 工序定义编号
     */
    @Schema(description = "工序定义编号")
    private String procedureCode;

}
