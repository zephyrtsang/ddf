package com.yelink.dfscommon.vo.pushdown;

import com.yelink.dfscommon.dto.pushdown.item.PushDownVerifyItemInnerDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * @author idea
 */
@Data
@ToString
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderPushDownVerifyItemVO extends AbstractOrderPushDownItemVO{


    private PushDownVerifyItemInnerDTO verify;
}
