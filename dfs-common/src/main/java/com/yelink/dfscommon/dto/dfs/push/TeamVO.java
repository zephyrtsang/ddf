package com.yelink.dfscommon.dto.dfs.push;

import lombok.Data;
import lombok.ToString;

/**
 * 按工艺路线下推工单的班组对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class TeamVO {
    /**
     * 班组ID
     */
    private Integer id;
    /**
     * 班组名称
     */
    private String teamName;

}
