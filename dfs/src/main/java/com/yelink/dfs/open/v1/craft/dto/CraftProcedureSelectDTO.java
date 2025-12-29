package com.yelink.dfs.open.v1.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureSelectDTO {
    /**
     * 是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空")
    private Boolean isShowSimpleInfo;

    /**
     * Id
     */
    @Schema(description = "工艺工序id")
    private List<Integer> craftProcedureIds;

    /**
     * 工序ID
     */
    @Schema(description = "工艺id")
    private List<Integer> craftIds;

}
