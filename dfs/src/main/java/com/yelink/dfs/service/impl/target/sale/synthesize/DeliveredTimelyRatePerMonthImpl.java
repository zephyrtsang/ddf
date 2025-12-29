package com.yelink.dfs.service.impl.target.sale.synthesize;

import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.service.impl.target.sale.AbstractCollectPerMonth;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.function.Function;

/**
 * @author idea
 */
@Service("systemCollectDeliveredTimelyRatePerMonth")
public class DeliveredTimelyRatePerMonthImpl extends AbstractCollectPerMonth {

    @Resource
    private SaleOrderDeliveredTimelyRatePerMonth saleOrderDeliveredTimelyRatePerMonth;

    @Resource
    private SaleMaterialDeliveredTimelyRatePerMonthImpl saleMaterialDeliveredTimelyRatePerMonth;


    @Override
    public Function<SaleOrderQueryDTO, Double> getTargetClassMethod() {
        // [(及时交货的销售订单个数／总的销售订单个数) × 销售订单个数权数 + (及时交付产品总数/销售产品总数) × 订单量权数] × 100％。
        // 订单个数权数+订单量权数=1，往往取订单个数权数=0.4；订单量权数=0.6
        return (dto) -> {
            Date now = dto.getOriginDate();
            double v1 = saleOrderDeliveredTimelyRatePerMonth.getTargetValueByRecordIfExit(now) * 0.4;
            double v2 = saleMaterialDeliveredTimelyRatePerMonth.getTargetValueByRecordIfExit(now) * 0.6;
            return (v1 * 0.4) + (v2 * 0.6);
        };
    }
}
