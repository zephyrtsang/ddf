package com.yelink.dfs.open.v1.aksk.ams;

import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptDetailDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptStackAmountDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseReceiptSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptEntity;
import com.yelink.dfscommon.pojo.PageResult;

/**
 * @author zhuangwq
 * @description: 调用ams对外 采购收货单接口
 * @time 2023/3/3 10:35
 */
public interface ExtPurchaseReceiptInterface {

    /**
     * 分页查询采购收货列表
     * @param dto
     * @return
     */
    PageResult<PurchaseReceiptEntity> getPage(PurchaseReceiptSelectDTO dto);

    /**
     * 根据采购收货单号查询详情
     *
     * @param dto
     * @return
     */
    PurchaseReceiptEntity getDetailByCode(PurchaseReceiptDetailDTO dto);

    /**
     * 获取采购收货单物料堆放数量 （状态为A（正常），时间在当月之内的数据）
     *
     * @param dto 物料编码
     * @return
     */
    Double getPurchaseReceiptMaterialStackAmount(PurchaseReceiptStackAmountDTO dto);


}
