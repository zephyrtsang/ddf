package com.yelink.dfs.service.impl.target.sale.synthesize;

import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.impl.target.sale.AbstractCollectNoPer;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.function.Function;

/**
 * 订单交付率
 * @author idea
 */
@Service("systemCollectSaleOrderDeliveredRate")
public class SaleOrderDeliveredRateImpl extends AbstractCollectNoPer {

    @Resource
    private DataxSaleOrderMaterialService saleOrderMaterialService;

    @Override
    public Function<SaleOrderQueryDTO, Double> getTargetClassMethod() {
        return (dto) -> {
            Double v1 = saleOrderMaterialService.saleOrderDeliveredCount(dto);
            Double v2 = saleOrderMaterialService.saleOrderCount(dto);
            return getRate(v1, v2);
        };
    }
}
