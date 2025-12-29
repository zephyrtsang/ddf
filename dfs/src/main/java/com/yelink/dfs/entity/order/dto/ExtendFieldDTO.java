package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端传(辅助计划 、 工单排程) 实体拓展字段的对象
 * @author: zhuangwq
 * @create: 2021-12-10 10:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExtendFieldDTO {

    /**
     * 拓展字段名
     */
    private String fieldName;
    /**
     * 拓展字段中文名
     */
    private String fieldCName;
    /**
     * 拓展字段的值
     */
    private String value;

}
