package com.yelink.dfs.entity.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/11/17 14:58
 * 包装属性json模板
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackagingPropertiesDTO {
    private String ename;
    private String name;
    private String value;
}
