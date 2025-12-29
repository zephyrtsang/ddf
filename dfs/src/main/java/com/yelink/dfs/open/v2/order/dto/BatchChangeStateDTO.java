package com.yelink.dfs.open.v2.order.dto;

import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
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
 * @author xuxinyu
 * @date 2025/11/6 10:15
 */

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BatchChangeStateDTO {

    /**
     * 状态变更状态
     */
    @Schema(description = "单据状态:1-创建，2-生效，3- 完成 4-关闭 5-取消", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据状态不能为空")
    private Integer state;

    /**
     * 单据id
     */
    @Schema(description = "单据id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据id不能为空")
    @Size(min = 1)
    private List<Integer> ids;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String username;
}
