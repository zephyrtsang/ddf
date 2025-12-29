package com.yelink.dfs.entity.sys.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: sql返回对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ReturnSqlDTO {

    /**
     * sql是否合法
     */
    private Boolean isValid;

    private String errMsg;

    /**
     * 返回的sql
     */
    private String returnSql;

    /**
     * 通过脚本映射的字段
     */
    private List<TableFieldDTO> fields;


}
