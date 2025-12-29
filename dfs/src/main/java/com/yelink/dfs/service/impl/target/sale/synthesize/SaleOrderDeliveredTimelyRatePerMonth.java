package com.yelink.dfs.service.impl.target.sale.synthesize;

import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.impl.target.sale.AbstractCollectPerMonth;
import com.yelink.dfs.service.impl.target.sale.order.SaleOrderDeliveredTimelyCountPerMonthImpl;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.function.Function;

/**
 * @author idea
 */
@Service("systemCollectSaleOrderDeliveredTimelyRatePerMonth")
public class SaleOrderDeliveredTimelyRatePerMonth extends AbstractCollectPerMonth {
    @Resource
    private DataxSaleOrderMaterialService saleOrderMaterialService;

    @Resource
    private SaleOrderDeliveredTimelyCountPerMonthImpl saleOrderDeliveredTimelyCountPerMonth;

    @Override
    public Function<SaleOrderQueryDTO, Double> getTargetClassMethod() {
        // 及时交付订单数 / 应交付订单数(没有指标记录，直接算)
        return (dto) -> getRate(
                saleOrderDeliveredTimelyCountPerMonth.getTargetValueByRecordIfExit(dto.getOriginDate()),
                saleOrderMaterialService.saleOrderShouldDeliveredCount(dto)
        );
    }
}
