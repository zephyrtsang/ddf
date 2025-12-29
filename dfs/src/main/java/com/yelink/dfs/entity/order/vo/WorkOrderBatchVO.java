package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 【中山泛华】
 * @author liangyurong
 * @date 2022-9-28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBatchVO {

    /**
     * 单据模板地址
     */
    private String fileAddress;

    /**
     * 单据名称
     */
    private String fileName;

    private  List<String> workOrderNumberList;

}
