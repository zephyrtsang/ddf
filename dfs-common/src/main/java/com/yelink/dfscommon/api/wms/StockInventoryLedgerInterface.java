package com.yelink.dfscommon.api.wms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.wms.StockInventoryLedgerSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author sunwu
 * @Date 2022/8/31 19:18
 */
@FeignClient(value = "wms", path = "/wms")
public interface StockInventoryLedgerInterface {

    /**
     * 查询物料台账信息
     *
     * @param selectDTO 查询条件
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/list/stock/inventory/ledger")
    ResponseData listStockInventoryLedger(@RequestBody StockInventoryLedgerSelectDTO selectDTO);


}
