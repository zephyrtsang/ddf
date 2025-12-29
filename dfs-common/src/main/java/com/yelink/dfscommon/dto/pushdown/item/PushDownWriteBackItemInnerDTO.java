package com.yelink.dfscommon.dto.pushdown.item;

import com.yelink.dfscommon.constant.dfs.pushdown.PushDownOrderStateEnum;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownWriteBackTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.Optional;

/**
 * @author idea
 */
@Data
@ToString
public class PushDownWriteBackItemInnerDTO {

    /**
     * 类型：状态反写、自定义
     */
    @Schema(description = "类型：状态反写、自定义")
    @NotNull
    private PushDownWriteBackTypeEnum type;

    /**
     * 状态反写: 目标状态
     */
    @Schema(description = "状态反写: 目标状态")
    private PushDownOrderStateEnum targetState;

    /**
     * 状态反写: 源状态
     */
    @Schema(description = "状态反写: 源状态")
    private PushDownOrderStateEnum sourceState;

    /**
     * 状态反写: 策略id
     */
    @Schema(description = "状态反写: 策略id")
    private Integer strategyId;


    /**
     * 自定义反写：调用接口
     */
    @Schema(description = "调用接口")
    private String url;

    public String getTypeName() {
        return Optional.ofNullable(type).map(PushDownWriteBackTypeEnum::getName).orElse("系统内置");
    }

    public String getTargetStateName() {
        return Optional.ofNullable(targetState).map(PushDownOrderStateEnum::getName).orElse(null);
    }

    public String getSourceStateName() {
        return Optional.ofNullable(sourceState).map(PushDownOrderStateEnum::getName).orElse(null);
    }
}
