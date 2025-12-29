package com.yelink.dfs.open.v2.material.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MaterialTypeQuerySqlDTO {

    /**
     * 主表sql
     */
    private String materialTypeSql;

    /**
     * 字段排序sql
     */
    private String orderBySql;
}
