package com.yelink.dfs.open.v1.craft.dto;

import com.yelink.dfs.entity.product.CraftProcedureEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
public class CraftProcedureDTO extends CraftProcedureEntity {

    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    private String procedureCode;
}
