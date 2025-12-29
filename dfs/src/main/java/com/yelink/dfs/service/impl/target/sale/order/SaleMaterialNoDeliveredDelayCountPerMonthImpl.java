package com.yelink.dfs.service.impl.target.sale.order;

import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.impl.target.sale.AbstractCollectPerMonth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.function.Function;


/**
 * @author idea
 */
@Slf4j
@Service("systemCollectSaleMaterialNoDeliveredDelayCountPerMonth")
public class SaleMaterialNoDeliveredDelayCountPerMonthImpl extends AbstractCollectPerMonth {

    @Resource
    private DataxSaleOrderMaterialService saleOrderMaterialService;

    @Override
    public Function<SaleOrderQueryDTO, Double> getTargetClassMethod() {
        return saleOrderMaterialService::saleMaterialNoDeliveredDelayCount;
    }

}
