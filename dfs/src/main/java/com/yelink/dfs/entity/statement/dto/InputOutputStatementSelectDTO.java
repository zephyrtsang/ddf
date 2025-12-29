package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfscommon.common.sort.SortDTO;
import com.yelink.dfscommon.dto.FilteringCriteriaDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InputOutputStatementSelectDTO {

    private String saleOrderNumber;
    private String workOrderNumber;
    private String gridIds;
    private String lineName;
    private String materialCode;
    private String materialName;
    private String planStartTimeStart;
    private String planStartTimeEnd;
    private String actualStartTimeStart;
    private String actualStartTimeEnd;
    private String recordTimeStart;
    private String recordTimeEnd;
    private Integer current;
    private Integer size;

    private String qualifiedRate;
    /**
     * 排序
     */
    private List<SortDTO> sortList;

    /**
     * 筛选条件
     */
    List<FilteringCriteriaDto>  filterList;

}
