package com.yelink.dfs.entity.order.dto;

import lombok.Data;

/**
 * @author shiqidi
 */
@Data
public class WorkCountPerDayQueryDTO {

    private String date;
    /**
     * 产品名称
     */
    private String name;

    private Long count;


}
