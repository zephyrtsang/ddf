package com.yelink.dfs.entity.sys.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 表结构查询对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class TableSelectDTO extends BasePageDTO {

    /**
     * 数据库
     */
    private String tableSchema;

    /**
     * 表名
     */
    private String tableName;

    /**
     * 字段编码
     */
    private String fieldCode;

    /**
     * 字段中文名
     */
    private String fieldName;

}
