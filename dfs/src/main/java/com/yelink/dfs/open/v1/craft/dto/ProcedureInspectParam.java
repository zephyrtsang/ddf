package com.yelink.dfs.open.v1.craft.dto;

import com.yelink.dfs.entity.product.CraftProcedureEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
public class ProcedureInspectParam extends CraftProcedureEntity {

    /**
     * 检验代号
     */
    @Schema(description = "检验代号")
    private String inspectionCode;
}
