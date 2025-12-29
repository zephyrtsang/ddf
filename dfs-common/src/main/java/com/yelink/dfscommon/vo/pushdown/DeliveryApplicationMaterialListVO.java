package com.yelink.dfscommon.vo.pushdown;

import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 单据物料行列表回显VO,
 *
 * @author zwq
 * @Date 2024/7/8 11:32
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationMaterialListVO extends OrderMaterialListVO {

    /**
     * 物料关联仓库
     */
    @UnitFormatContainer
    private List<StockInventoryDetailEntity> stockInventoryDetailEntities;


}
