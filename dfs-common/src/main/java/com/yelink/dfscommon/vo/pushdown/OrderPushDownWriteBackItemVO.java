package com.yelink.dfscommon.vo.pushdown;

import com.yelink.dfscommon.dto.pushdown.item.PushDownWriteBackItemInnerDTO;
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
public class OrderPushDownWriteBackItemVO extends AbstractOrderPushDownItemVO{

    private PushDownWriteBackItemInnerDTO writeBack;
}
