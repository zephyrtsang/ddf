package com.yelink.dfs.service.order;

import com.yelink.dfs.entity.product.dto.CraftFileNewDTO;

import java.util.List;

/**
 * esop 小程序服务
 * @author idea
 */
public interface EsopService {

    /**
     * 工单状态改变
     * @param lineId 产线id
     * @param fid 工位id
     * @param targetWorkOrderNumber 工单号
     * @return  附加
     */
    List<CraftFileNewDTO> getNewestEsop(Integer lineId, Integer fid, String targetWorkOrderNumber);
}
