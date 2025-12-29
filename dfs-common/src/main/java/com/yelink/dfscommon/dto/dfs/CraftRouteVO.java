package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description 工艺路线对象
 * @Date 2021/5/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftRouteVO {
    private Integer procedureId;
    private String procedureName;
    private List<Integer> target;
    /**
     * state 颜色状态 0白色 1黄色 2绿色
     */
    private Integer state;
}
