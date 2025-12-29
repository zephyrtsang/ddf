package com.yelink.dfs.open.v2.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@ToString
public class ShiftQueryDetailDTO {

    @Schema(description = "班次类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班次类型不能为空")
    private String shiftType;
}
