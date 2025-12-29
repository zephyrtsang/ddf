package com.yelink.dfs.entity.stock.dto;

import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockMaterialDTO extends StockMaterialDetailEntity {

    private String productName;
}
