package com.yelink.dfs.open.v1.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shiqidi
 *
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintainFaultTypeDefineSelectDTO {

    @Schema(description = "故障类型名称, 模糊搜索")
    private String name;

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "分页大小")
    private Integer size;

}
