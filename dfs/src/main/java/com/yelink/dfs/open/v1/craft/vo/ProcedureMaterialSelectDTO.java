package com.yelink.dfs.open.v1.craft.vo;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 工序物料查询dto
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureMaterialSelectDTO extends BaseSortPageDTO {

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer craftProcedureId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;


}
