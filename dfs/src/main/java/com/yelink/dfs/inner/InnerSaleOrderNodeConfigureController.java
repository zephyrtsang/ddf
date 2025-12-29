package com.yelink.dfs.inner;

import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.service.node.SaleOrderNodeConfigureService;
import com.yelink.dfscommon.api.dfs.SaleOrderNodeConfigureInterface;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/31 17:17
 */
@Slf4j
@RestController
@AllArgsConstructor
public class InnerSaleOrderNodeConfigureController implements SaleOrderNodeConfigureInterface {
    private SaleOrderNodeConfigureService saleOrderNodeConfigureService;

    @Override
    public ResponseData updateSate(SaleOrderEntity entity) {
        saleOrderNodeConfigureService.updateState(entity);
        return ResponseData.success();
    }

    @Override
    public ResponseData getByMaterial(String saleOrderNumber, String materialCode) {
        List<NodeSequenceEntity> byMaterial = saleOrderNodeConfigureService.getByMaterial(saleOrderNumber, materialCode);
        return ResponseData.success(byMaterial);
    }

    @Override
    public ResponseData getBindNodeOrderList() {
        List<String> nodeOrderNumberList = saleOrderNodeConfigureService.getBingdingNodeOrderList();
        return ResponseData.success(nodeOrderNumberList);
    }
}
