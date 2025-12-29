package com.yelink.dfscommon.dto.ams.order;


import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description 生产订单用料清单dto
 * @Date 2021/6/8
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderMaterialListDTO {
    /**
     * 出入库单关联物料
     */
    private List<StockMaterialDetailEntity> materialDetailEntities;
    /**
     * 生产订单用料清单编号
     */
    private String productOrderMaterialListCode;
}
