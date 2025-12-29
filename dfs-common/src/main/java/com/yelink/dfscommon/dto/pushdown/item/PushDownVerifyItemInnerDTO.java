package com.yelink.dfscommon.dto.pushdown.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.ToString;

import java.util.Optional;

/**
 * @author idea
 */
@Data
@ToString
public class PushDownVerifyItemInnerDTO {

    /**
     * 自定义反写：调用接口
     */
    @Schema(description = "调用接口")
    @NotEmpty
    private String url;

    /**
     * 是否放行
     */
    @Schema(description = "是否放行")
    private Boolean isAccess;

    /**
     * 是否放行
     */
    @Schema(description = "调用接口")
    private String tips;

    public Boolean getIsAccess() {
        return Optional.ofNullable(isAccess).orElse(false);
    }
}
