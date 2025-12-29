package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.constant.SynTableConstant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Huangxiaochneg
 * @description: bom同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.BOM_MATERIAL)
public class SynBomMaterialServiceImpl implements TableSynService {
    private BomRawMaterialService bomRawMaterialService;
    private BomService bomService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<BomRawMaterialEntity> list = jsonArray.toJavaList(BomRawMaterialEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        if (list.size() > Constant.ERP_FIRST_QUANTITY) {
            bomRawMaterialService.saveBatch(list, 10);
            // 平铺bom（用于倒排场景）
            tileBom(list);
        } else {
            list.forEach(bomRawMaterialEntity -> {
                LambdaQueryWrapper<BomRawMaterialEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(BomRawMaterialEntity::getBomId, bomRawMaterialEntity.getBomId());
                lambdaQueryWrapper.eq(BomRawMaterialEntity::getCode, bomRawMaterialEntity.getCode());
                BomRawMaterialEntity bomRawMaterialEntityTemp = bomRawMaterialService.getOne(lambdaQueryWrapper);
                if (bomRawMaterialEntityTemp == null) {
                    bomRawMaterialService.save(bomRawMaterialEntity);
                } else {
                    bomRawMaterialEntity.setId(bomRawMaterialEntityTemp.getId());
                    bomRawMaterialService.updateById(bomRawMaterialEntity);
                }
            });
            // 平铺bom（用于倒排场景）
            tileBom(list);
        }
    }

    /**
     * 平铺bom（用于倒排场景）
     */
    private void tileBom(List<BomRawMaterialEntity> list) {
        List<Integer> bomIds = list.stream().map(BomRawMaterialEntity::getBomId).distinct().collect(Collectors.toList());
        LambdaQueryWrapper<BomEntity> bomWrapper = new LambdaQueryWrapper<>();
        bomWrapper.in(BomEntity::getId, bomIds);
        List<BomEntity> bomEntities = bomService.list(bomWrapper);
        if (!CollectionUtils.isEmpty(bomEntities)) {
            bomService.tileBom(bomEntities);
        }
    }
}
