package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfs.entity.order.BomTileEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.ReplaceBomMaterialEntity;
import com.yelink.dfs.open.v1.production.dto.BomMaterialSelectDTO;
import com.yelink.dfs.service.order.BomTileService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ReplaceBomMaterialService;
import com.yelink.dfscommon.api.dfs.BomInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.dto.dfs.BomRawMaterialsQuantityDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @description smt
 * @Date 2021/07/28
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerBomController extends BaseController implements BomInterface {

    private MaterialService materialService;
    private BomService bomService;
    private BomRawMaterialService bomRawMaterialService;
    private BomTileService bomTileService;
    private ReplaceBomMaterialService replaceBomMaterialService;


    @Override
    public ResponseData getLatestBomMaterialByCodeInCache(Map<String, com.yelink.dfscommon.entity.dfs.BomEntity> bomMap, String materialCode) {
        // 转成dfs的实体类
        List<BomEntity> bomEntities = JSONArray.parseArray(JSON.toJSONString(bomMap.values()), BomEntity.class);
        Map<String, BomEntity> map = bomEntities.stream().collect(Collectors.toMap(BomEntity::getCode, o -> o));
        List<BomRawMaterialEntity> bomRawMaterialList = new ArrayList<>();
        // 获取物料关联的最新的bom
        BomEntity bom = map.get(materialCode);
        if (bom == null) {
            bom = JacksonUtil.getResponseObject(getLatestBom(materialCode, null), BomEntity.class);
            // 此空判断用于获取最新的BOM可能为空的清空
            if (bom != null) {
                // 转common实体类
                com.yelink.dfscommon.entity.dfs.BomEntity bomEntity = JSON.parseObject(JSON.toJSONString(bom), com.yelink.dfscommon.entity.dfs.BomEntity.class);
                bomMap.put(materialCode, bomEntity);
                // 获取订单关联物料的bom下详细物料信息（可能是原料、半成品）
                return bom.getBomRawMaterialEntities() == null ? success(new ArrayList<>()) : success(bom.getBomRawMaterialEntities());
            }
        } else {
            return bom.getBomRawMaterialEntities() == null ? success(new ArrayList<>()) : success(bom.getBomRawMaterialEntities());
        }
        return success(bomRawMaterialList);
    }

    @Override
    public ResponseData getLatestBom(String code, Integer skuId) {
        return success(this.getEntity(code, skuId));
    }

    private BomEntity getEntity(String code, Integer skuId) {
        BomEntity bomEntity = bomService.lambdaQuery()
                .eq(BomEntity::getCode, code)
                .eq(BomEntity::getIsTemplate, Constants.FALSE)
                .eq(BomEntity::getState, BomStateEnum.RELEASED.getCode())
                .eq(skuId != null, BomEntity::getSkuId, skuId)
                .orderByDesc(BomEntity::getCreateTime)
                .orderByDesc(BomEntity::getId)
                .last("limit 1").one();

        if (bomEntity == null) {
            return null;
        }
        bomEntity.setStateName(BomStateEnum.getNameByCode(bomEntity.getState()));
        bomEntity.setMaterialFields(materialService.getEntityByCodeAndSkuId(code, bomEntity.getSkuId()));
        // 获取bom关联的物料
        List<BomRawMaterialEntity> bomRawMaterialEntities = bomRawMaterialService.lambdaQuery()
                .eq(BomRawMaterialEntity::getBomId, bomEntity.getId())
                .list();
        for (BomRawMaterialEntity entity : bomRawMaterialEntities) {
            // 设置物料相关信息
            entity.setMaterialFields(materialService.getEntityByCodeAndSkuId(entity.getCode(), entity.getSkuId()));
            // 展示子项类型名称
            entity.setBomTypeName(entity.getBomType() != null ? BomItemTypeEnum.getNameByCode(Integer.valueOf(entity.getBomType())) : null);
            List<ReplaceBomMaterialEntity> replaceBomMaterialEntities = replaceBomMaterialService.listByBomMaterialId(entity.getId());
            if (!CollectionUtils.isEmpty(replaceBomMaterialEntities)) {
                // 查询物料替代方案列表
                String collect = replaceBomMaterialEntities.stream().map(o -> String.valueOf(o.getReplaceMaterialId())).collect(Collectors.joining(Constant.SEP));
                entity.setReplaceMaterialId(collect);
            }
        }
        // 根据bomId排序，目的是获取标准BOM
        if (!CollectionUtils.isEmpty(bomRawMaterialEntities)) {
            bomEntity.setBomRawMaterialEntities(bomRawMaterialEntities.stream()
                    .sorted(Comparator.comparing(BomRawMaterialEntity::getBomId)).collect(Collectors.toList()));
        }

        return bomEntity;
    }

    @Override
    public ResponseData getBomTile(List<String> rawMaterialCodes) {
        return success(bomTileService.lambdaQuery().in(BomTileEntity::getMaterialCode, rawMaterialCodes).list());
    }

    @Override
    public ResponseData getListByCodeAndSkuId(String materialCode, Integer skuId) {
        return success(bomService.getListByCodeAndSkuId(materialCode, skuId, ProductionStateEnum.MASS_PRODUCTION.getCode()));
    }

    @Override
    public ResponseData getNextBomByCode(String materialCode, Integer skuId, String bomCode) {
        return success(bomService.getNextBomByCode(BomMaterialSelectDTO.builder()
                .materialCode(materialCode)
                .skuId(skuId)
                .bomCode(bomCode)
                .build()));
    }

    @Override
    public ResponseData getMultiLevelBom(String materialCode, Integer skuId, String bomCode) {
        List<BomRawMaterialEntity> list = bomService.getMultiLevelBom(materialCode, skuId, bomCode, null);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getBomRawMaterialsQuantity(String workOrderNumber, List<BomRawMaterialsQuantityDTO> bomRawMaterials) {
        List<BomRawMaterialsQuantityDTO> list = bomRawMaterialService.getBomRawMaterialsQuantity(workOrderNumber, bomRawMaterials);
        return ResponseData.success(list);
    }

}
