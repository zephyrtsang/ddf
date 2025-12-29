package com.yelink.dfscommon.dto.pushdown.strategy;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class PushDownWriteBackStrategyEditDTO extends PushDownWriteBackStrategyAddDTO {

    @NotNull
    private Integer id;

}
