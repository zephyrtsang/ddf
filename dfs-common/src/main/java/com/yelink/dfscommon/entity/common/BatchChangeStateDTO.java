package com.yelink.dfscommon.entity.common;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zm
 * @Description 状态变更公开类
 * @Date 2023-2-15 16:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BatchChangeStateDTO extends CommSelectPageDTO {

    /**
     *   状态变更状态
     *   2是同意 =
     *   3是废弃
     */
    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审批状态不能为空")
    private Integer state;


    /**
     * 模块的id
     */
    @Schema(description = "模块的id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "模块的id不能为空")
    @Size(min = 1)
    private List<Integer> ids;

}
