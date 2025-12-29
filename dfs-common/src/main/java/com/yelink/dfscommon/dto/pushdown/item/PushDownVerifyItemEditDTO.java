package com.yelink.dfscommon.dto.pushdown.item;

import jakarta.validation.Valid;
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
public class PushDownVerifyItemEditDTO extends AbstractPushDownItemEditDTO{

    @Valid
    @NotNull
    private PushDownVerifyItemInnerDTO verify;
}
