package com.yelink.dfs.service.impl.target.sale.synthesize;

import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.impl.target.sale.AbstractCollectPerYear;
import com.yelink.dfs.service.impl.target.sale.order.SaleMaterialDeliveredTimelyCountPerYearImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.function.Function;


/**
 * @author idea
 */
@Slf4j
@Service("systemCollectSaleMaterialDeliveredTimelyRatePerYear")
public class SaleMaterialDeliveredTimelyRatePerYearImpl extends AbstractCollectPerYear {

    @Resource
    private DataxSaleOrderMaterialService saleOrderMaterialService;

    @Resource
    private SaleMaterialDeliveredTimelyCountPerYearImpl saleMaterialDeliveredTimelyCountPerYear;

    @Override
    public Function<SaleOrderQueryDTO, Double> getTargetClassMethod() {
        // 及时交付产品总数 / 应交付产品总数(没有指标记录，直接算)
        return (dto) -> getRate(
                saleMaterialDeliveredTimelyCountPerYear.getTargetValueByRecordIfExit(dto.getOriginDate()),
                saleOrderMaterialService.saleMaterialShouldDeliveredCount(dto)
        );
    }

}
