package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.order.TakeOutApplicationEntity;
import com.yelink.dfscommon.entity.wms.StockInAndOutEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 前端传仓储信息实体类
 * @author: zhuangwq
 * @create: 2021-07-21 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StorageInfoDTO {

    private List<TakeOutApplicationEntity> takeOutApplicationList;
    private List<StockInAndOutEntity> inAndOutList;

}
