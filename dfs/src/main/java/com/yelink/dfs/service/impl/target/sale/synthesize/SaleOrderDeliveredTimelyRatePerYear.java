package com.yelink.dfs.service.impl.target.sale.synthesize;

import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.impl.target.sale.AbstractCollectPerYear;
import com.yelink.dfs.service.impl.target.sale.order.SaleOrderDeliveredTimelyCountPerYearImpl;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.function.Function;

/**
 * @author idea
 */
@Service("systemCollectSaleOrderDeliveredTimelyRatePerYear")
public class SaleOrderDeliveredTimelyRatePerYear extends AbstractCollectPerYear {
    @Resource
    private DataxSaleOrderMaterialService saleOrderMaterialService;

    @Resource
    private SaleOrderDeliveredTimelyCountPerYearImpl saleOrderDeliveredTimelyCountPerYear;
    @Override
    public Function<SaleOrderQueryDTO, Double> getTargetClassMethod() {
        // 及时交付订单数 / 应交付订单数(没有指标记录，直接算)
        return (dto) -> getRate(
                saleOrderDeliveredTimelyCountPerYear.getTargetValueByRecordIfExit(dto.getOriginDate()),
                saleOrderMaterialService.saleOrderShouldDeliveredCount(dto)
        );
    }
}
