package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @author xiong
 * 车间调用接口
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface StockDeliveryInterface {

    /**
     * 根据ids查询发货单列表
     *
     * @param deliveryIds 发货单id
     * @return
     */
    @RequestMapping("/inner/list/ids")
    ResponseData getMaterialByIds(@RequestBody List<Integer> deliveryIds);

    /**
     * 根据出库单查询对应发货单
     *
     * @param inventoryOrderNumbers 出货单号
     * @return
     */
    @RequestMapping("/inner/list/out_put_order")
    ResponseData getListByInventoryOrderNumbers(@RequestBody List<String> inventoryOrderNumbers);

}
