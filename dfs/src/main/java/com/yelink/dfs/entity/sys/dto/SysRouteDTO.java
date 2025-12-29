package com.yelink.dfs.entity.sys.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端路由表
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysRouteDTO {

    private static final long serialVersionUID = 1L;

    private Integer id;


    /**
     * 路由Json信息
     */
    private String routeInfo;

}
