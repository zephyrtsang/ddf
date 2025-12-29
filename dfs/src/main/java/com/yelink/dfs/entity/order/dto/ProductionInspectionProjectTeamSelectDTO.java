package com.yelink.dfs.entity.order.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 17:49
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProductionInspectionProjectTeamSelectDTO extends CommSelectPageDTO {
    /**
     * 检查项目组名称
     */
    @Schema(description = "检查项目组名称")
    private String teamName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByName;
    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateByName;

}
