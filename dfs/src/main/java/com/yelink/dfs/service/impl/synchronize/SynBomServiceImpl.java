package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.SynTableConstant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * @author Huangxiaochneg
 * @description: bom同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.BOM)
public class SynBomServiceImpl implements TableSynService {

    private BomService bomService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<BomEntity> list = jsonArray.toJavaList(BomEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        list.forEach(o -> o.setIsTemplate(Constants.FALSE));
        //排序
        list.sort(Comparator.comparing(BomEntity::getCreateTime));
        //去重，取最后一个版本
        list = list.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
                new TreeSet<>(Comparator.comparing(BomEntity::getBomNum))), ArrayList::new));
        bomService.saveOrUpdateBatch(list, 10);
        // 平铺bom（用于倒排场景）
        bomService.tileBom(list);
    }
}
