package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.entity.order.TakeOutApplicationMaterialEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.mapper.product.BomRawMaterialMapper;
import com.yelink.dfs.service.order.TakeOutApplicationService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfscommon.api.wms.StockInAndOutInterface;
import com.yelink.dfscommon.constant.wms.InputOrOutputRelateTypeEnum;
import com.yelink.dfscommon.dto.dfs.BomRawMaterialsQuantityDTO;
import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-10 13:16
 */
@Service
public class BomRawMaterialServiceImpl extends ServiceImpl<BomRawMaterialMapper, BomRawMaterialEntity> implements BomRawMaterialService {
    @Lazy
    @Resource
    private TakeOutApplicationService takeOutApplicationService;
    @Resource
    protected StockInAndOutInterface stockInAndOutInterface;

    @Override
    public List<BomRawMaterialEntity> getListByBomId(Integer bomId) {
        return this.lambdaQuery()
                .eq(BomRawMaterialEntity::getBomId, bomId)
                .orderByAsc(BomRawMaterialEntity::getId)
                .list();
    }

    @Override
    public List<BomRawMaterialEntity> getListByBomIdFilterOutputProduct(Integer bomId) {
        return this.lambdaQuery()
                .eq(BomRawMaterialEntity::getBomId, bomId)
                .notIn(BomRawMaterialEntity::getBomType, BomItemTypeEnum.JOINT_PRODUCT.getCode(), BomItemTypeEnum.BY_PRODUCT.getCode())
                .orderByAsc(BomRawMaterialEntity::getId)
                .list();
    }

    @Override
    public void removeByBomId(Integer bomId) {
        QueryWrapper<BomRawMaterialEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(BomRawMaterialEntity::getBomId, bomId);
        this.remove(wrapper);
    }

    /**
     * 设置BOM清单中物料的领料申请数量、领料数量、退料数量、当前领用数量。
     */
    @Override
    public List<BomRawMaterialsQuantityDTO> getBomRawMaterialsQuantity(String workOrderNumber, List<BomRawMaterialsQuantityDTO> bomRawMaterials) {
        if (CollectionUtils.isEmpty(bomRawMaterials)) {
            return new ArrayList<>();
        }
        // 领料申请数量：生成工单 关联的生产领料单（除创建和取消状态）
        List<TakeOutApplicationMaterialEntity> takeOutApplicationMaterials = takeOutApplicationService.listTakeOutApplicationMaterials(workOrderNumber);
        Map<String, Double> applyMaterialCodeQuantityMap = new HashMap<>(8);
        takeOutApplicationMaterials.stream().filter(record -> !Objects.isNull(record.getPlanNum()))
                .forEach(record -> applyMaterialCodeQuantityMap.merge(ColumnUtil.getMaterialSku(record.getCode(), record.getSkuId()), record.getPlanNum(), Double::sum));

        // 领料数量：生产工单关联的 关联的出库单(类型为工单领取物料)
        List<StockMaterialDetailEntity> takeOutStockMaterialDetails = JacksonUtil.getResponseArray(stockInAndOutInterface.listStockMaterialDetailsByType(workOrderNumber, InputOrOutputRelateTypeEnum.WORK_ORDER_TAKE_OUT_WORK_ORDER), StockMaterialDetailEntity.class);
        Map<String, Double> takeOutMaterialCodeQuantityMap = new HashMap<>(8);
        takeOutStockMaterialDetails.stream().filter(record -> !Objects.isNull(record.getActualAmount()))
                .forEach(record -> takeOutMaterialCodeQuantityMap.merge(ColumnUtil.getMaterialSku(record.getProductCode(), record.getSkuId()), record.getActualAmount(), Double::sum));

        // 退料数量：生产工单关联的 关联的入库单(类型为工单退物料)
        List<StockMaterialDetailEntity> applicationReturnStockMaterialDetails = JacksonUtil.getResponseArray(stockInAndOutInterface.listStockMaterialDetailsByType(workOrderNumber, InputOrOutputRelateTypeEnum.APPLICATION_RETURN_WORK_ORDER), StockMaterialDetailEntity.class);
        Map<String, Double> returnMaterialCodeQuantityMap = new HashMap<>(8);
        applicationReturnStockMaterialDetails.stream().filter(record -> !Objects.isNull(record.getActualAmount()))
                .forEach(record -> returnMaterialCodeQuantityMap.merge(ColumnUtil.getMaterialSku(record.getProductCode(), record.getSkuId()), record.getActualAmount(), Double::sum));

        for (BomRawMaterialsQuantityDTO bomRawMaterial : bomRawMaterials) {
            String materialSku = ColumnUtil.getMaterialSku(bomRawMaterial.getBomRawMaterialCode(), bomRawMaterial.getSkuId());
            // 领料申请数量
            bomRawMaterial.setApplyQuantity(applyMaterialCodeQuantityMap.getOrDefault(materialSku, 0.0));
            // 领料数量
            bomRawMaterial.setTakeOutQuantity(takeOutMaterialCodeQuantityMap.getOrDefault(materialSku, 0.0));
            // 退料数量
            bomRawMaterial.setReturnQuantity(returnMaterialCodeQuantityMap.getOrDefault(materialSku, 0.0));
            // 当前领用数量
            bomRawMaterial.setCurUseQuantity(bomRawMaterial.getTakeOutQuantity() - bomRawMaterial.getReturnQuantity());
        }
        return bomRawMaterials;
    }

}
