package com.yelink.dfs.entity.sys.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 表结构创建对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class TableFieldSelectDTO {
    /**
     * 数据库字段
     */
    private String fieldCode;
    /**
     * 模糊查询
     */
    private String fieldLikeValue;
    /**
     * 精确查询
     */
    private String fieldEqualValue;

    /**
     * 时间查询
     * yyyy-MM-dd HH:mm:ss
     */
    private String fieldStartTime;
    private String fieldEndTime;
}
