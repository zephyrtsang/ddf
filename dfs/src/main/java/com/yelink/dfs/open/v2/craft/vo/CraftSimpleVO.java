package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftSimpleVO extends CraftVO{

    @Schema(description = "工艺工序列表")
    private List<CraftProcedureSimpleVO> craftProcedures;

}
