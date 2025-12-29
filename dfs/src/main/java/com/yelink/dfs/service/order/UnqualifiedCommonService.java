package com.yelink.dfs.service.order;

import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
public interface UnqualifiedCommonService {
    /**
     * 流水码获取质检信息
     *
     * @param productFlowCode
     * @return
     */
     List<RecordWorkOrderUnqualifiedEntity> getListByBarCode(String productFlowCode);


    
}
