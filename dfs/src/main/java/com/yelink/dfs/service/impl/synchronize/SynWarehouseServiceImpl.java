package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfscommon.api.wms.StockWarehouseInterface;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.entity.wms.WarehouseEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 库位信息同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.STOCK_WAREHOUSE)
public class SynWarehouseServiceImpl implements TableSynService {

    private StockWarehouseInterface warehouseInterface;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<WarehouseEntity> list = jsonArray.toJavaList(WarehouseEntity.class);
        warehouseInterface.saveOrUpdateBatch(list);
    }
}
