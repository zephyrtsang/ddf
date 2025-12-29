package com.yelink.dfs.entity.target.vo;

import lombok.*;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TableColumnDefineVO {

    private String columnName;

    private String dataType;

    private String columnKey;
}
