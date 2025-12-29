package com.yelink.dfs.entity.node.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FieldValueDTO {

    /**
     * 字段名
     */
    private String name;
    
    /**
     * 数据源
     */
    private String dataSource;
    
    /**
     * 值
     */
    private String value;
    
    /**
     * 输入框类型
     */
    private String type;
}
