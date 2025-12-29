package com.yelink.dfs.inner;

import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfscommon.api.dfs.ProductionLineInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * @author zm
 * @date 2023-02-16
 */
@AllArgsConstructor
@RestController
@Slf4j
public class InnerProductionLineController implements ProductionLineInterface {


    private ProductionLineService productionLineService;
    private GridService gridService;


    @Override
    public ResponseData getProductLine() {
       return ResponseData.success(productionLineService.list()) ;
    }

    @Override
    public ResponseData getProductLineByNames(Set<String> collect) {
        List<ProductionLineEntity> list = productionLineService.lambdaQuery().in(ProductionLineEntity::getName, collect).list();
        list.forEach(productionLineEntity -> {
            if (productionLineEntity.getGid() != null) {
                GridEntity gridEntity = gridService.getById(productionLineEntity.getGid());
                productionLineEntity.setGname(gridEntity.getGname());
            }
        });
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getProductLineByName(String lineName) {
        ProductionLineEntity lineEntity = productionLineService.lambdaQuery().eq(ProductionLineEntity::getName, lineName).one();
        return ResponseData.success(lineEntity);
    }


}
