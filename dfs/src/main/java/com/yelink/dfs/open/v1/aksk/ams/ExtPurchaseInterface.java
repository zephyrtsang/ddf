package com.yelink.dfs.open.v1.aksk.ams;

import com.yelink.dfscommon.dto.ams.purchase.PurchaseOpenSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.ams.dto.PurchaseDetailDTO;
import com.yelink.dfscommon.pojo.PageResult;

/**
 * @author zhuangwq
 * @description: 调用ams对外 采购订单接口
 * @time 2023/3/3 10:35
 */
public interface ExtPurchaseInterface {

    /**
     * 根据采购单号查询详细信息
     *
     * @param dto
     * @return
     */
    PurchaseEntity getPurchaseByCode(PurchaseDetailDTO dto);

    /**
     * 查询采购订单列表（采购订单物料维度）
     *
     * @param purchaseOpenSelectDTO 查询条件
     * @return
     */
    PageResult<PurchaseEntity> getPage(PurchaseOpenSelectDTO purchaseOpenSelectDTO);



}
