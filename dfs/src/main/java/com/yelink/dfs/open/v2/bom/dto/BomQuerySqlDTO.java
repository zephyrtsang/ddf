package com.yelink.dfs.open.v2.bom.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomQuerySqlDTO {

    private String bomSql;

    private String bomMaterialSql;

    private String orderBySql;
}

























