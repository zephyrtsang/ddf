package com.yelink.dfscommon.api.ams;

import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptDetailDTO;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @description: 采购收货
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "ams", path = "/ams")
public interface PurchaseReceiptInterface {



    /**
     * 新增收货单
     *
     * @param entity
     * @return
     */
    @RequestMapping("/v1/open/receipt/add")
    ResponseData addReceipt(@RequestBody PurchaseReceiptEntity entity);

    /**
     * 更新收货单
     *
     * @param entity
     * @return
     */
    @RequestMapping("/v1/open/receipt/update")
    ResponseData updateReceipt(@RequestBody PurchaseReceiptEntity entity);

    /**
     * 根据采购收货单号查询详情
     *
     * @param dto
     * @return
     */
    @RequestMapping("/v1/open/receipt/detail/code")
    ResponseData getDetailByCode(@RequestBody PurchaseReceiptDetailDTO dto);



}
