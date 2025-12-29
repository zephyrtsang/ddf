package com.yelink.dfscommon.dto.pushdown.writeback;

import com.yelink.dfscommon.constant.dfs.pushdown.PushDownOrderStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StateChangeDTO {

    private PushDownOrderStateEnum changeState;

    private String sourceNumber;
}
