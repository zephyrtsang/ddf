package com.yelink.dfscommon.dto.dfs.push;

import lombok.Data;
import lombok.ToString;

/**
 * 按工艺路线下推工单的工艺对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class CraftVO {

    /**
     * 工艺名称
     */
    private String name;

    /**
     * 工艺编号
     */
    private String craftCode;

}
