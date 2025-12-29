package com.yelink.dfscommon.vo.pushdown;

import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderPushDownRuleItemVO extends AbstractOrderPushDownItemVO {

    /**
     * 下推业务配置值列表
     */
    private List<OrderPushDownConfigValueEntity> valueList;

}
