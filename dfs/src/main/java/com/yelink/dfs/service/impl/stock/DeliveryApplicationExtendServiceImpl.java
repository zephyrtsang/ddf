package com.yelink.dfs.service.impl.stock;

import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfs.entity.stock.dto.DeliveryApplicationMaterialPageDTO;
import com.yelink.dfs.mapper.stock.DeliveryApplicationMapper;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.statement.impl.DeliveryApplicationListExportHandler;
import com.yelink.dfs.service.stock.DeliveryApplicationExtendService;
import com.yelink.dfs.service.stock.DeliveryApplicationMaterialService;
import com.yelink.dfs.service.stock.DeliveryApplicationService;
import com.yelink.dfscommon.api.wms.StockInventoryDetailInterface;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OrderShowTypeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Service
@AllArgsConstructor
public class DeliveryApplicationExtendServiceImpl extends ServiceImpl<DeliveryApplicationMapper, DeliveryApplicationEntity> implements DeliveryApplicationExtendService {

    private DeliveryApplicationService deliveryApplicationService;
    private DeliveryApplicationMaterialService applicationMaterialService;
    private MaterialService materialService;
    private StockInventoryDetailInterface stockInventoryDetailInterface;
    private ModelUploadFileService modelUploadFileService;
    @Resource
    private ExcelService excelService;

    /**
     * 查询所有发货申请记录
     */
    @Override
    public Page<DeliveryApplicationEntity> getList(DeliveryApplicationSelectDTO dto) {
        int current = dto.getCurrent() == null ? 1 : dto.getCurrent();
        int size = dto.getSize() == null ? Integer.MAX_VALUE : dto.getSize();
        QueryWrapper<DeliveryApplicationEntity> inventoryDetailWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<DeliveryApplicationEntity> lambda = inventoryDetailWrapper.lambda();
        lambda
                .like(StringUtils.isNotBlank(dto.getApplicationNum()), DeliveryApplicationEntity::getApplicationNum, dto.getApplicationNum())
                .like(StringUtils.isNotBlank(dto.getSaleOrderNumber()), DeliveryApplicationEntity::getSaleOrderNumber, dto.getSaleOrderNumber())
                .like(StringUtils.isNotBlank(dto.getCustomerCode()), DeliveryApplicationEntity::getCustomerCode, dto.getCustomerCode())
                .like(StringUtils.isNotBlank(dto.getCustomerName()), DeliveryApplicationEntity::getCustomerName, dto.getCustomerName())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldOne()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldOne, dto.getDeliveryApplicationExtendFieldOne())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldTwo()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldTwo, dto.getDeliveryApplicationExtendFieldTwo())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldThree()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldThree, dto.getDeliveryApplicationExtendFieldThree())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldFour()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldFour, dto.getDeliveryApplicationExtendFieldFour())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldFive()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldFive, dto.getDeliveryApplicationExtendFieldFive())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldSix()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldSix, dto.getDeliveryApplicationExtendFieldSix())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldSeven()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldSeven, dto.getDeliveryApplicationExtendFieldSeven())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldEight()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldEight, dto.getDeliveryApplicationExtendFieldEight())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldNine()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldNine, dto.getDeliveryApplicationExtendFieldNine())
                .like(StringUtils.isNotBlank(dto.getDeliveryApplicationExtendFieldTen()), DeliveryApplicationEntity::getDeliveryApplicationExtendFieldTen, dto.getDeliveryApplicationExtendFieldTen())
                .eq(!ObjectUtils.isEmpty(dto.getState()), DeliveryApplicationEntity::getState, dto.getState())
                .eq(!ObjectUtils.isEmpty(dto.getApprovalStatus()), DeliveryApplicationEntity::getApprovalStatus, dto.getApprovalStatus())
                .eq(StringUtils.isNotBlank(dto.getApprover()), DeliveryApplicationEntity::getApprover, dto.getApprover())
                .in(!CollectionUtils.isEmpty(dto.getSaleOrderNumbers()), DeliveryApplicationEntity::getSaleOrderNumber, dto.getSaleOrderNumbers())
                .between(StringUtils.isNoneBlank(dto.getStartTime(), dto.getEndTime()), DeliveryApplicationEntity::getPlanDeliveryTime, dto.getStartTime(), dto.getEndTime());
        if (StringUtils.isNotBlank(dto.getStates())) {
            lambda.in(DeliveryApplicationEntity::getState, Arrays.stream(dto.getStates().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        //单据类型、业务类型
        if (StringUtils.isNotBlank(dto.getOrderType())) {
            List<String> collect = Arrays.stream(dto.getOrderType().split(Constant.SEP)).collect(Collectors.toList());
            lambda.in(!CollectionUtils.isEmpty(collect), DeliveryApplicationEntity::getOrderType, collect);
        }
        if (StringUtils.isNotBlank(dto.getBusinessType())) {
            List<String> collect = Arrays.stream(dto.getBusinessType().split(Constant.SEP)).collect(Collectors.toList());
            lambda.in(!CollectionUtils.isEmpty(collect), DeliveryApplicationEntity::getBusinessType, collect);
        }
        // 物料行相关的条件查询
        LambdaQueryWrapper<DeliveryApplicationMaterialEntity> materialFilterWrapper = new LambdaQueryWrapper<>();
        materialFilterWrapper
                .eq(StringUtils.isNotBlank(dto.getBusinessUnitCode()), DeliveryApplicationMaterialEntity::getBusinessUnitCode, dto.getBusinessUnitCode());
        if (dto.getEnableSaleOut() != null && dto.getEnableSaleOut()) {
            // 单据内出货数量大于(已出库数-已退货数)
            materialFilterWrapper.apply("amount > (out_stock_quantity - return_in_quantity)");
        }
        if (!materialFilterWrapper.isEmptyOfWhere()) {
            materialFilterWrapper.select(DeliveryApplicationMaterialEntity::getDeliveryApplicationId);
            List<Integer> filterApplicationIds = applicationMaterialService.list(materialFilterWrapper).stream().map(DeliveryApplicationMaterialEntity::getDeliveryApplicationId).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(filterApplicationIds)) {
                return new Page<>();
            }
            lambda.in(DeliveryApplicationEntity::getId, filterApplicationIds);
        }
        lambda.orderByDesc(DeliveryApplicationEntity::getId);
        Page<DeliveryApplicationEntity> page;
        if (StringUtils.isNotBlank(dto.getShowType()) && dto.getShowType().equals(OrderShowTypeEnum.ORDER.getType())) {
            page = deliveryApplicationService.page(new Page<>(current, size), lambda);
            // 设置数量（单据下物料数量之和）
            setDeliveryExtendQuantity(page.getRecords());
            deliveryApplicationService.setNameForList(page.getRecords());
            return page;
        } else {
            //通过物料查询出货申请（模糊查询）
            page = getDeliveryApplicationByMaterial(lambda, dto, current, size);
        }
        deliveryApplicationService.setNameForList(page.getRecords());
        page.getRecords().forEach(o -> {
            //查询物料对应的仓库信息用户下推调拨单校验
            ResponseData stockInventoryByCode = stockInventoryDetailInterface.getWarehouseCodesByCode(o.getMaterialFields().getCode());
            List<StockInventoryDetailEntity> warehouseCodes = JacksonUtil.getResponseArray(stockInventoryByCode, StockInventoryDetailEntity.class);
            o.setStockInventoryDetailEntities(warehouseCodes);
        });
        return page;
    }

    private void setDeliveryExtendQuantity(List<DeliveryApplicationEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        List<String> applicationNums = records.stream().map(DeliveryApplicationEntity::getApplicationNum).collect(Collectors.toList());

        List<DeliveryApplicationMaterialEntity> relateMaterials = applicationMaterialService.lambdaQuery()
                .in(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum, applicationNums)
                .list();
        Map<String, List<DeliveryApplicationMaterialEntity>> applicationNumMaterialsMap = relateMaterials.stream().collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum));

        for (DeliveryApplicationEntity deliveryApplication : records) {
            List<DeliveryApplicationMaterialEntity> materials = applicationNumMaterialsMap.getOrDefault(deliveryApplication.getApplicationNum(), new ArrayList<>());
            double sumSalesQuantity = 0, sumAmount = 0;
            for (DeliveryApplicationMaterialEntity material : materials) {
                sumSalesQuantity = MathUtil.add(sumSalesQuantity, material.getSalesQuantity() != null ? material.getSalesQuantity() : 0);
                sumAmount = MathUtil.add(sumAmount, material.getAmount() != null ? material.getAmount() : 0);
            }
            deliveryApplication.setSumSalesQuantity(sumSalesQuantity);
            deliveryApplication.setSumAmount(sumAmount);
            List<Date> requireGoodsDates = materials.stream().map(DeliveryApplicationMaterialEntity::getRequireGoodsDate).filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(requireGoodsDates)) {
                // 最早的要货日期
                deliveryApplication.setEarliestRequireGoodsDate(Collections.min(requireGoodsDates));
            }
        }
    }

    @Override
    public Page<DeliveryApplicationEntity> getSimpleList(DeliveryApplicationSelectDTO dto) {
        QueryWrapper<DeliveryApplicationEntity> inventoryDetailWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<DeliveryApplicationEntity> lambda = inventoryDetailWrapper.lambda();
        lambda
                .like(StringUtils.isNotBlank(dto.getApplicationNum()), DeliveryApplicationEntity::getApplicationNum, dto.getApplicationNum())
                .like(StringUtils.isNotBlank(dto.getSaleOrderNumber()), DeliveryApplicationEntity::getSaleOrderNumber, dto.getSaleOrderNumber())
                .eq(!ObjectUtils.isEmpty(dto.getState()), DeliveryApplicationEntity::getState, dto.getState())
                .eq(!ObjectUtils.isEmpty(dto.getApprovalStatus()), DeliveryApplicationEntity::getApprovalStatus, dto.getApprovalStatus())
                .in(!CollectionUtils.isEmpty(dto.getSaleOrderNumbers()), DeliveryApplicationEntity::getSaleOrderNumber, dto.getSaleOrderNumbers())
                .between(StringUtils.isNoneBlank(dto.getStartTime(), dto.getEndTime()), DeliveryApplicationEntity::getPlanDeliveryTime, dto.getStartTime(), dto.getEndTime());
        if (StringUtils.isNotBlank(dto.getStates())) {
            lambda.in(DeliveryApplicationEntity::getState, Arrays.stream(dto.getStates().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        }
        Page<DeliveryApplicationEntity> page = this.page(dto.sortPage(), lambda);
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            // 查询关联的物料
            List<Integer> deliveryApplicationIds = page.getRecords().stream().map(DeliveryApplicationEntity::getId).collect(Collectors.toList());
            Map<Integer, List<DeliveryApplicationMaterialEntity>> idMaterialsMap = applicationMaterialService.lambdaQuery()
                    .in(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, deliveryApplicationIds)
                    .list()
                    .stream()
                    .collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationId));
            for (DeliveryApplicationEntity entity : page.getRecords()) {
                entity.setMaterialEntities(idMaterialsMap.getOrDefault(entity.getId(), new ArrayList<>()));
            }
        }
        return page;
    }

    @Override
    public void uploadListExportTemplate(MultipartFile file, String username) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.DELIVERY_APPLICATION_ORDER_EXPORT.getCode(), username);
    }

    @Override
    public Long exportTask(DeliveryApplicationSelectDTO orderSelectDTO, String username) {
        DataExportParam<DeliveryApplicationSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.DELIVERY_APPLICATION_REPORT.getCodeName());
        dataExportParam.setLimit(1000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.DELIVERY_APPLICATION_REPORT.name());
        dataExportParam.setCreateUserCode(username);
        orderSelectDTO.setTemplateSheetName("数据源");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(DeliveryApplicationSelectDTO.class.getName(), orderSelectDTO);
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        return excelService.doExport(dataExportParam, DeliveryApplicationListExportHandler.class);
    }

    @Override
    public ExcelTask taskById(Long taskId) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        excelTask.setBusinessCode(BusinessCodeEnum.DELIVERY_APPLICATION_REPORT.name());
        IPage<ExcelTask> excelTaskIPage = excelService.listPage(excelTask, 1, 1);
        List<ExcelTask> records = excelTaskIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            throw new ResponseException("没有查询到对应的导出任务详情");
        }
        return records.get(0);
    }

    @Override
    public IPage<ExcelTask> taskPage(Integer current, Integer size) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.DELIVERY_APPLICATION_REPORT.name());
        return excelService.listPage(excelTask, current, size);
    }


    /**
     * 通过物料查询出货申请（模糊查询）
     */
    private Page<DeliveryApplicationEntity> getDeliveryApplicationByMaterial(LambdaQueryWrapper<DeliveryApplicationEntity> lambda, DeliveryApplicationSelectDTO selectDTO, Integer current, Integer size) {
        lambda.select(DeliveryApplicationEntity::getId);
        List<DeliveryApplicationEntity> entities = this.list(lambda);
        //申请单为空
        if (CollectionUtils.isEmpty(entities)) {
            return current == null || size == null ? new Page<>() : new Page<>(current, size);
        }
        List<Integer> deliveryApplicationIds = entities.stream().map(DeliveryApplicationEntity::getId).collect(Collectors.toList());
        QueryWrapper<DeliveryApplicationMaterialEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<DeliveryApplicationMaterialEntity> wrapper = queryWrapper.lambda();
        wrapper.in(DeliveryApplicationMaterialEntity::getDeliveryApplicationId, deliveryApplicationIds)
                .eq(StringUtils.isNotBlank(selectDTO.getBusinessUnitCode()), DeliveryApplicationMaterialEntity::getBusinessUnitCode, selectDTO.getBusinessUnitCode())
                .in(!CollectionUtils.isEmpty(selectDTO.getBusinessUnitCodeList()), DeliveryApplicationMaterialEntity::getBusinessUnitCode, selectDTO.getBusinessUnitCodeList())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialCode()), DeliveryApplicationMaterialEntity::getCustomerMaterialCode, selectDTO.getCustomerMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialName()), DeliveryApplicationMaterialEntity::getCustomerMaterialName, selectDTO.getCustomerMaterialName())
                .like(StringUtils.isNotBlank(selectDTO.getBusinessUnitName()), DeliveryApplicationMaterialEntity::getBusinessUnitName, selectDTO.getBusinessUnitName())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldOne()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldOne, selectDTO.getDeliveryApplicationMaterialExtendFieldOne())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldTwo()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldTwo, selectDTO.getDeliveryApplicationMaterialExtendFieldTwo())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldThree()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldThree, selectDTO.getDeliveryApplicationMaterialExtendFieldThree())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldFour()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldFour, selectDTO.getDeliveryApplicationMaterialExtendFieldFour())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldFive()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldFive, selectDTO.getDeliveryApplicationMaterialExtendFieldFive())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldSix()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldSix, selectDTO.getDeliveryApplicationMaterialExtendFieldSix())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldSeven()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldSeven, selectDTO.getDeliveryApplicationMaterialExtendFieldSeven())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldEight()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldEight, selectDTO.getDeliveryApplicationMaterialExtendFieldEight())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldNine()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldNine, selectDTO.getDeliveryApplicationMaterialExtendFieldNine())
                .like(StringUtils.isNotBlank(selectDTO.getDeliveryApplicationMaterialExtendFieldTen()), DeliveryApplicationMaterialEntity::getDeliveryApplicationMaterialExtendFieldTen, selectDTO.getDeliveryApplicationMaterialExtendFieldTen())
                .between(StringUtils.isNoneBlank(selectDTO.getRequireGoodsStartDate(), selectDTO.getRequireGoodsStartEndDate()), DeliveryApplicationMaterialEntity::getRequireGoodsDate, selectDTO.getRequireGoodsStartDate(), selectDTO.getRequireGoodsStartEndDate())
                .in(!CollectionUtils.isEmpty(selectDTO.getRelatedMaterialIds()), DeliveryApplicationMaterialEntity::getId, selectDTO.getRelatedMaterialIds());
        if (selectDTO.getEnableSaleOut() != null && selectDTO.getEnableSaleOut()) {
            // 单据内出货数量大于(已出库数-已退货数)
            wrapper.apply("amount > (out_stock_quantity - return_in_quantity)");
        }
        //查询物料条件
        if (!StringUtils.isAllBlank(selectDTO.getMaterialCode(), selectDTO.getMaterialName(), selectDTO.getMaterialStandard())) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery()
                    .select(MaterialEntity::getCode)
                    .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MaterialEntity::getCode, selectDTO.getMaterialCode())
                    .like(StringUtils.isNotBlank(selectDTO.getMaterialName()), MaterialEntity::getName, selectDTO.getMaterialName())
                    .like(StringUtils.isNotBlank(selectDTO.getMaterialStandard()), MaterialEntity::getStandard, selectDTO.getMaterialStandard())
                    .list();
            List<String> materialCodes = materialEntities.stream().map(MaterialEntity::getCode).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(materialCodes)) {
                return new Page<>(current, size);
            }
            wrapper.in(DeliveryApplicationMaterialEntity::getMaterialCode, materialCodes);
        }
        //使用物料条件查询
        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder()
                .materialFields(JacksonUtil.convertObject(selectDTO.getMaterialFields(), MaterialEntitySelectDTO.class))
                .materialSkus(selectDTO.getMaterialSkus()).build();
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        if (skuDTO.getUseConditions()) {
            List<String> materialCodes = skuDTO.getMaterialCodes();
            List<Integer> skuIds = skuDTO.getSkuIds();
            if (CollectionUtils.isEmpty(materialCodes) && CollectionUtils.isEmpty(skuIds)) {
                return new Page<>(current, size);
            } else {
                wrapper.in(!CollectionUtils.isEmpty(materialCodes), DeliveryApplicationMaterialEntity::getMaterialCode, materialCodes);
                wrapper.in(!CollectionUtils.isEmpty(skuIds), DeliveryApplicationMaterialEntity::getSkuId, skuIds);
            }
        }
        //创建时间排倒序
        wrapper.orderByDesc(DeliveryApplicationMaterialEntity::getId);
        Page<DeliveryApplicationMaterialEntity> page = applicationMaterialService.page(new Page<>(current, size), wrapper);
        List<DeliveryApplicationMaterialEntity> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>(current, size);
        }
        List<Integer> ids = records.stream().map(DeliveryApplicationMaterialEntity::getDeliveryApplicationId).collect(Collectors.toList());
        List<DeliveryApplicationEntity> applicationEntities = this.listByIds(ids);
        Map<Integer, DeliveryApplicationEntity> applicationEntityMap = applicationEntities.stream().collect(Collectors.toMap(DeliveryApplicationEntity::getId, o -> o));
        List<DeliveryApplicationEntity> list = new ArrayList<>();
        for (DeliveryApplicationMaterialEntity deliveryApplicationMaterialEntity : records) {
            DeliveryApplicationEntity applicationEntity = applicationEntityMap.getOrDefault(deliveryApplicationMaterialEntity.getDeliveryApplicationId(), new DeliveryApplicationEntity());
            DeliveryApplicationEntity deliveryApplicationEntity1 = JSONObject.parseObject(JSONObject.toJSONString(applicationEntity), DeliveryApplicationEntity.class);
            deliveryApplicationEntity1.setMaterialFields(materialService.getEntityByCodeAndSkuId(deliveryApplicationMaterialEntity.getMaterialCode(), deliveryApplicationMaterialEntity.getSkuId()));
            deliveryApplicationEntity1.setDeliveryApplicationMaterialEntity(deliveryApplicationMaterialEntity);
            deliveryApplicationEntity1.setMaterialNum(deliveryApplicationMaterialEntity.getAmount());
            list.add(deliveryApplicationEntity1);
        }
        MyPage<DeliveryApplicationEntity> page1 = new MyPage<>(current, size);
        page1.setRecords(list).setCurrent(current).setSize(size).setTotal(page.getTotal());
        DeliveryApplicationMaterialPageDTO dto = getSumForMaterials(queryWrapper);
        page1.setDto(dto);
        return page1;
    }

    /**
     * 统计汇总
     *
     * @param queryWrapper
     * @return
     */
    private DeliveryApplicationMaterialPageDTO getSumForMaterials(QueryWrapper<DeliveryApplicationMaterialEntity> queryWrapper) {
        queryWrapper.select("IFNULL(sum(amount),0) AS amount");
        DeliveryApplicationMaterialEntity entity = applicationMaterialService.getOne(queryWrapper);
        DeliveryApplicationMaterialPageDTO build = DeliveryApplicationMaterialPageDTO.builder().build();
        if (entity == null) {
            return build;
        }
        //物料数量
        build.setAmount(entity.getAmount());
        return build;
    }


}
