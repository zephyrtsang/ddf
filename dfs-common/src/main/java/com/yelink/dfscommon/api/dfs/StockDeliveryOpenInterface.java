package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.StockDeliveryDetailDTO;
import com.yelink.dfscommon.dto.dfs.StockDeliveryInsertDTO;
import com.yelink.dfscommon.dto.dfs.StockDeliveryUpdateDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author xiong
 * 车间调用接口
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface StockDeliveryOpenInterface {

    /**
     * 创建生效的发货单
     *
     * @return
     */
    @RequestMapping("/v1/open/stocks/delivery/create/released")
    ResponseData createReleasedSendOrder(@RequestBody StockDeliveryInsertDTO insertDTO);

    /**
     * 修改发货单
     *
     * @return
     */
    @PutMapping("/v1/open/stocks/delivery/update")
    ResponseData updateSendOrder(@RequestBody StockDeliveryUpdateDTO updateDTO);

    /**
     * 查询发货单
     *
     * @return
     */
    @GetMapping("/v1/open/stocks/delivery/detail/code")
    ResponseData getSendOrderDetailByCode(@RequestBody StockDeliveryDetailDTO dto);

}
