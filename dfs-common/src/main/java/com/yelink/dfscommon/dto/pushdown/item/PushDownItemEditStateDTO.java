package com.yelink.dfscommon.dto.pushdown.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class PushDownItemEditStateDTO {

    @NotNull
    private Integer id;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    @NotNull
    private Boolean enable;

}
