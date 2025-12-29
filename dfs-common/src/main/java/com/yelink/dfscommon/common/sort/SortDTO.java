package com.yelink.dfscommon.common.sort;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiqidi
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortDTO {

    @Schema(description = "需要排序的字段")
    private String column;

    @Schema(description = "是否降序,默认: true")
    private Boolean desc = true;
}
