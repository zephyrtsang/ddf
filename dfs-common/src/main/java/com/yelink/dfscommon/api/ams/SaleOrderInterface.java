package com.yelink.dfscommon.api.ams;

import com.yelink.dfscommon.dto.ReportCountDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderParamDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @description: 销售订单
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "ams", path = "/ams")
public interface SaleOrderInterface {

    /**
     * 通过单号查询销售订单信息
     *
     * @param dto
     * @return
     */
    @RequestMapping("/v1/open/sale_orders/select/number")
    ResponseData selectSaleOrderByNumber(@RequestBody SaleOrderParamDTO dto);

    /**
     * 新增生效销售订单
     *
     * @param dto 入参
     * @return
     */
    @RequestMapping("/v1/open/sale_orders/insert/released2")
    ResponseData addReleasedSaleOrder(@RequestBody SaleOrderEntity dto);


    @RequestMapping("/v1/open/report/count")
    ResponseData countOutput(@RequestBody ReportCountDTO entity);
}
