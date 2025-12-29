package com.yelink.dfscommon.dto.pushdown.item;

import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class PushDownRuleItemEditDTO extends AbstractPushDownItemEditDTO {

    /**
     * 下推业务配置值列表
     */
    private List<OrderPushDownConfigValueEntity> valueList;


}
