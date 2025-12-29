package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/7/6 12:06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DataSourceTypeConfigDTO {

    private String dataSourceType;
    private String dataSourceTypeName;

    private List<ManageReportDataSourceConfigDTO> dataSources;

}
