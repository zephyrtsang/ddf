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
public class TableFieldTypeDTO {

    /**
     * 字段类型
     */
    private String type;
    /**
     * 默认长度
     */
    private Integer defaultLength;
    /**
     * 默认小数点
     */
    private Integer defaultPoint;

}
