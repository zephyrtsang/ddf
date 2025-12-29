package com.yelink.dfs.open.v2.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShiftBatchDeleteDTO {

    /**
     * 班次类型列表
     */
    @Schema(description = "班次类型列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "班次类型列表不能为空")
    private List<String> shiftTypes;

}
