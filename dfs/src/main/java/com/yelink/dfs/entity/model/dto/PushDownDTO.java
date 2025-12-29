package com.yelink.dfs.entity.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 下推配置实体类
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushDownDTO {
    /**
     * 物料类型id
     */
    private List<Integer> materialTypeIds;

    /**
     * 销售订单是否自动拆分生产订单
     */
    private Boolean isAutoSplitProductOrder;

    /**
     * 生产订单是否自动拆生产工单
     */
    private Boolean isAutoSplitWorkOrder;


}
