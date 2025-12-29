package com.yelink.dfs.open.v2.model.dto;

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
public class FacilitiesQuerySqlDTO {


    private String facilitiesSql;

    private String facUserSql;

    private String modelSql;

    private String orderBySql;
}

























