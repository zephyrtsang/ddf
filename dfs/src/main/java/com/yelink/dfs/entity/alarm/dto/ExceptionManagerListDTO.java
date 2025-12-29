package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 异常管理: 处理入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExceptionManagerListDTO extends BaseSortPageDTO {

    /**
     * 异常类型id列表
     */
    private List<Integer> classifyIdList;
    /**
     * 定义id列表
     */
    private List<String> definitionCodeList;

    /**
     * 状态列表
     */
    private List<Integer> dealStateList;

    /**
     * 指派自己
     */
    private Boolean isSelf;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单列表
     */
    private List<String> workOrderNumberList;

    /**
     * 工单号
     */
    private String productOrderNumber;

}
