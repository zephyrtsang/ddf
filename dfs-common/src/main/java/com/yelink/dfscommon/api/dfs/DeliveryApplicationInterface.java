package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author xiong
 * @description: 调用dfs对内dict接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface DeliveryApplicationInterface {

    @RequestMapping("/inner/delivery_application/list")
    ResponseData getPage(@RequestBody DeliveryApplicationSelectDTO dto);

    @RequestMapping("/inner/delivery_application/detail")
    ResponseData detail(@RequestParam String orderNumber);

    /**
     * 查询该销售订单关联的所有销售出货单
     *
     * @param saleOrderNumber
     * @return
     */
    @RequestMapping("/inner/delivery_application/list/by/number")
    ResponseData listDeliveryApplicationBySaleOrderNumber(@RequestParam String saleOrderNumber);
}
