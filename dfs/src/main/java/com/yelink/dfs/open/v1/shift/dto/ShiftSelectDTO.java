package com.yelink.dfs.open.v1.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShiftSelectDTO {

    @Schema(description = "班次类型")
    private String shiftType;

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "分页大小")
    private Integer size;


}
