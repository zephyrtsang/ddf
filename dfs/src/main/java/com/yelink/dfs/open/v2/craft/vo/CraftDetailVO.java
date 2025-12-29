package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 用于新版搜索框
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftDetailVO extends CraftVO{

    @Schema(description = "工序物料名称")
    private String procedureMaterialNames;

    @Schema(description = "有无工艺参数")
    private Boolean haveProcessParameter;

}
