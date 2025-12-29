package com.yelink.dfs.entity.sys.vo;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 表的列属性
 * @author idea
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TableColumnVO {

    /**
     * 表名
     */
    private String tableSchema;

    /**
     * 列名
     */
    private String columnName;

    /**
     * 字段类型
     */
    private String dataType;

    /**
     * 字符最大长度
     */
    private Integer characterMaximumLength;

    /**
     * 数字精度
     */
    private Integer numericPrecision;

    /**
     * 数字标度
     */
    private Integer numericScale;

    /**
     * 注释
     */
    private String columnComment;

    /**
     * 默认值
     */
    private String columnDefault;


    /**
     * 列得分
     */
    public double getColumnScore() {
        // 注释权重高一点.
        double d1 = StrUtil.isNotBlank(columnComment)? 10d : 0d;
        // dfs的库 多得一分
        double d2 = StrUtil.isNotBlank(tableSchema) && "dfs".contains(tableSchema)? 1d : 0d;
        return d1 + d2;
    }

}
