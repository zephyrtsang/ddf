package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author xiong
 * 产品&批次
 * @Date 2021/6/17 15:39
 */
@Data
@Builder
@AllArgsConstructor
public class MaterialAndBatchDTO {
    /**
     * 产品编号
     */
    private String materialCode;
    /**
     * 产品名称
     */
    private String materialName;
    /**
     * 批次信息
     */
    private List<WorkOrderEntity> batchList;

}
