package com.yelink.dfs.entity.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkCountPerDayVO {

    /**
     * 车间
     */
    private List<Integer> gidList;
    /**
     * 物料类型（产品类型）
     */
    private List<Integer> materialTypeList;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 分页参数
     */
    private Integer current;
    /**
     * 分页参数
     */
    private Integer size;

    @JsonIgnore
    private LocalDate startQuery;

    @JsonIgnore
    private LocalDate endQuery;
}
