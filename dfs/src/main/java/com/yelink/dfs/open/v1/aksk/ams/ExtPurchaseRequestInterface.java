package com.yelink.dfs.open.v1.aksk.ams;

import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseRequestDetailDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.SaleOrderListByRequestDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseRequestOpenSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseRequestEntity;
import com.yelink.dfscommon.pojo.PageResult;

import java.util.List;

/**
 * @author zhuangwq
 * @description: 调用ams对外 采购需求单接口
 * @time 2023/3/3 10:35
 */
public interface ExtPurchaseRequestInterface {

    /**
     * 查询采购需求单列表
     *
     * @param selectDTO
     * @return
     */
    PageResult<PurchaseRequestEntity> getPage(PurchaseRequestOpenSelectDTO selectDTO);

    /**
     * 通过id查询采购需求详细信息
     *
     * @param id 采购需求ID
     * @return
     */
    PurchaseRequestEntity detailById(Integer id);

    /**
     * 通过采购需求单号查询采购需求详细信息
     *
     * @param dto 采购需求单号
     * @return
     */
    PurchaseRequestEntity detailByCode(PurchaseRequestDetailDTO dto);

    /**
     * 通过采购需求单查询关联的订单列表
     * (关联单据类型可以为销售订单-- saleOrder  生产订单-- productOrder，不加类型则查询所有)
     *
     * @param dto
     * @return
     */
    List<String> getOrderListByPurchaseRequest(SaleOrderListByRequestDTO dto);

}
