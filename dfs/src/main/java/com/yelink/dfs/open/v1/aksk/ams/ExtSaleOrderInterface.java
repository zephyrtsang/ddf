package com.yelink.dfs.open.v1.aksk.ams;

import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.pojo.PageResult;


/**
 * @author zhuangwq
 * @description: 调用ams对外 销售订单 接口
 * @time 2023/3/3 10:35
 */
public interface ExtSaleOrderInterface {

    /**
     * 查询销售订单列表
     */
    PageResult<SaleOrderVO> getPage(SaleOrderSelectOpenDTO saleOrderSelectDTO);

    /**
     * 通过Id查询销售订单信息
     */
    SaleOrderEntity selectSaleOrderById(Integer orderId);

    /**
     * 通过单号查询销售订单信息
     */
    SaleOrderEntity selectSaleOrderByNumber(SaleOrderDetailDTO dto);

}
