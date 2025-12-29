package com.yelink.dfs.open.v2.shift.dto;

import com.yelink.dfs.open.v1.shift.dto.ShiftUpdateDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 班次批量更新包装类
 * @Date 2025-08-27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "班次批量更新请求")
public class ShiftUpdateListDTO {

    /**
     * 班次列表
     */
    @Schema(description = "班次列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = "班次列表不能为空")
    private List<ShiftUpdateDTO> shifts;
}
