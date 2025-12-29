package com.yelink.dfs.service.impl.feed;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.MaterialMatchingEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.BarCodeScanDTO;
import com.yelink.dfs.entity.code.dto.FeedRecordImportDTO;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.feed.dto.FeedRecordDto;
import com.yelink.dfs.entity.feed.dto.FeedSubmitDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderMaterialCheckMaterialEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.code.ProductFlowCodeRecordMapper;
import com.yelink.dfs.mapper.feed.FeedRecordMapper;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderMaterialListInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseReceiptInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.open.v1.feed.dto.FeedRecordSelectDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDetailDTO;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.api.wms.StockInAndOutInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
import com.yelink.dfscommon.constant.dfs.MaterialListRelateOrderEnum;
import com.yelink.dfscommon.constant.dfs.code.FeedOperationTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.FeedStateEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.constant.wms.StockInputOrOutputTypeEnum;
import com.yelink.dfscommon.constant.wms.StockOrderStateEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListSelectOpenDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptDetailDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialListEntity;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.dto.PurchaseDetailDTO;
import com.yelink.dfscommon.entity.wms.StockInAndOutEntity;
import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author yangyang
 * @Date 2022/3/29 18:03
 */
@Slf4j
@Service
public class FeedRecordServiceImpl extends ServiceImpl<FeedRecordMapper, FeedRecordEntity> implements FeedRecordService {
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private BarCodeService barCodeService;
    @Resource
    private StockInAndOutInterface stockInAndOutInterface;
    @Resource
    private MaterialService materialService;
    @Resource
    private CodeFactory codeFactory;
    @Resource
    private WorkPropertise workPropertise;
    @Resource
    @Lazy
    private CommonService commonService;
    @Resource
    private ProductFlowCodeRecordMapper productFlowCodeRecordMapper;
    @Resource
    private CraftProcedureMapper craftProcedureMapper;
    @Resource
    private ExtPurchaseReceiptInterface extPurchaseReceiptInterface;

    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private OrderWorkOrderService orderWorkOrderRelationService;
    @Resource
    private ExtSaleOrderInterface extSaleOrderInterface;
    @Resource
    private ExtProductOrderMaterialListInterface extProductOrderMaterialListInterface;
    @Resource
    private ProcedureMaterialUsedService procedureMaterialUsedService;
    @Resource
    private ExtPurchaseInterface extPurchaseInterface;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private SupplierService supplierService;
    @Resource
    private ProductFlowCodeService productFlowCodeService;

    /**
     * 上料记录列表
     *
     * @param feedRecordSelectDTO
     * @return
     */
    @Override
    public Page<FeedRecordEntity> listRecord(FeedRecordSelectDTO feedRecordSelectDTO) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        Page<FeedRecordEntity> page = feedRecordSelectDTO.limitPage(FeedRecordEntity.class);
        LambdaQueryWrapper<FeedRecordEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(lambdaQueryWrapper, FeedRecordEntity::getFacId, feedRecordSelectDTO.getFacId());
        WrapperUtil.between(lambdaQueryWrapper, FeedRecordEntity::getFeedTime, feedRecordSelectDTO.getFeedStartTime(), feedRecordSelectDTO.getFeedEndTime());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getMaterialCode, feedRecordSelectDTO.getMaterialCode());
        WrapperUtil.eq(lambdaQueryWrapper, FeedRecordEntity::getMaterialCode, feedRecordSelectDTO.getFullMaterialCode());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getMaterialName, feedRecordSelectDTO.getMaterialName());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getRelevanceMaterialCode, feedRecordSelectDTO.getRelevanceMaterialCode());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getSupplierCode, feedRecordSelectDTO.getSupplierCode());
        WrapperUtil.eq(lambdaQueryWrapper, FeedRecordEntity::getFacId, feedRecordSelectDTO.getFacId());
        WrapperUtil.eq(lambdaQueryWrapper, FeedRecordEntity::getLineId, feedRecordSelectDTO.getLineId());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getWorkOrderNum, feedRecordSelectDTO.getWorkOrderNum());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getBatchNumber, feedRecordSelectDTO.getBatchNumber());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getMaterialNum, feedRecordSelectDTO.getMaterialNum());
        WrapperUtil.like(lambdaQueryWrapper, FeedRecordEntity::getSource, feedRecordSelectDTO.getSource());
        lambdaQueryWrapper
                .in(!CollectionUtils.isEmpty(feedRecordSelectDTO.getIds()), FeedRecordEntity::getFeedRecordId, feedRecordSelectDTO.getIds())
                .orderByDesc(FeedRecordEntity::getFeedTime).orderByDesc(FeedRecordEntity::getFeedRecordId);
        // 操作类型
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getOperationTypes())) {
            List<String> operationTypes = Arrays.asList(feedRecordSelectDTO.getOperationTypes().split(Constants.SEP));
            lambdaQueryWrapper.in(FeedRecordEntity::getOperationType, operationTypes);
        }
        // 状态
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getStates())) {
            List<String> states = Arrays.asList(feedRecordSelectDTO.getStates().split(Constants.SEP));
            lambdaQueryWrapper.in(FeedRecordEntity::getState, states);
        }
        //扫码信息查询
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> recordQueryWrapper = new LambdaQueryWrapper<>();
        boolean isRecordSelect = false;
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getProductFlowCode())) {
            isRecordSelect = true;
            recordQueryWrapper.eq(ProductFlowCodeRecordEntity::getProductFlowCode, feedRecordSelectDTO.getProductFlowCode());
        }
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getFullProductFlowCode())) {
            isRecordSelect = true;
            recordQueryWrapper.eq(ProductFlowCodeRecordEntity::getProductFlowCode, feedRecordSelectDTO.getFullProductFlowCode());
        }
        if (feedRecordSelectDTO.getType() != null) {
            isRecordSelect = true;
            recordQueryWrapper.eq(ProductFlowCodeRecordEntity::getType, feedRecordSelectDTO.getType());
        }
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getProdureName())) {
            isRecordSelect = true;
            LambdaQueryWrapper<CraftProcedureEntity> procedureQueryWrapper = new LambdaQueryWrapper<>();
            procedureQueryWrapper.like(CraftProcedureEntity::getProcedureName, feedRecordSelectDTO.getProdureName());
            List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureMapper.selectList(procedureQueryWrapper);
            if (!CollectionUtils.isEmpty(craftProcedureEntityList)) {
                recordQueryWrapper.in(ProductFlowCodeRecordEntity::getProdureId, craftProcedureEntityList.stream().map(CraftProcedureEntity::getId).collect(Collectors.toList()));
            }
        }
        if (isRecordSelect) {
            List<ProductFlowCodeRecordEntity> recordEntityList = productFlowCodeRecordMapper.selectList(recordQueryWrapper);
            if (!CollectionUtils.isEmpty(recordEntityList)) {
                lambdaQueryWrapper.in(FeedRecordEntity::getCodeRecordId, recordEntityList.stream().map(ProductFlowCodeRecordEntity::getId).collect(Collectors.toList()));
            } else {
                return page;
            }
        }

        // 产品名称/产品编码/生产订单号  在工单中查
        LambdaQueryWrapper<WorkOrderEntity> workOrderQueryWrapper = new LambdaQueryWrapper<>();
        boolean isWorkOrderSelect = false;
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getProductCode())) {
            isWorkOrderSelect = true;
            workOrderQueryWrapper.like(WorkOrderEntity::getMaterialCode, feedRecordSelectDTO.getProductCode());
        }
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getProductOrderNumber())) {
            isWorkOrderSelect = true;
            workOrderQueryWrapper.like(WorkOrderEntity::getProductOrderNumber, feedRecordSelectDTO.getProductOrderNumber());
        }
        if (StringUtils.isNotBlank(feedRecordSelectDTO.getSaleOrderNumber())) {
            isWorkOrderSelect = true;
            workOrderQueryWrapper.like(WorkOrderEntity::getSaleOrderNumber, feedRecordSelectDTO.getSaleOrderNumber());
        }

        if (StringUtils.isNotBlank(feedRecordSelectDTO.getProductName())) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery()
                    .like(MaterialEntity::getName, feedRecordSelectDTO.getProductName())
                    .list();
            if (!CollectionUtils.isEmpty(materialEntities)) {
                isWorkOrderSelect = true;
                workOrderQueryWrapper.in(WorkOrderEntity::getMaterialCode, materialEntities.stream().map(MaterialEntity::getCode).collect(Collectors.toList()));
            } else {
                return page;
            }
        }
        if (isWorkOrderSelect) {
            List<WorkOrderEntity> workOrderEntities = workOrderService.list(workOrderQueryWrapper);
            if (!CollectionUtils.isEmpty(workOrderEntities)) {
                lambdaQueryWrapper.in(FeedRecordEntity::getWorkOrderNum, workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList()));
            } else {
                return page;
            }
        }


        // 分页查
        if (feedRecordSelectDTO.getCurrent() == null || feedRecordSelectDTO.getSize() == null) {
            List<FeedRecordEntity> list = this.list(lambdaQueryWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            this.page(page, lambdaQueryWrapper);
        }

        if (CollectionUtils.isEmpty(page.getRecords())) {
            return page;
        }
        showStateAndNameBatch(page.getRecords());
        return page;
    }


    /**
     * 导出上料记录
     *
     * @param feedRecordSelectDTO
     * @param response
     * @throws IOException
     */
    @Override
    public void exportExcel(FeedRecordSelectDTO feedRecordSelectDTO, HttpServletResponse response) throws IOException {
        List<FeedRecordEntity> list = this.listRecord(feedRecordSelectDTO).getRecords();
        if (list.size() > 100000) {
            throw new ResponseException("数据过大，请增加筛选条件");
        }
        if (!CollectionUtils.isEmpty(list)) {
            List<FeedRecordImportDTO> importDTOList = this.convertToExportDTO(list);
            EasyExcelUtil.export(response, null, null, importDTOList, FeedRecordImportDTO.class);
        }
    }

    @Override
    public List<FeedRecordImportDTO> convertToExportDTO(List<FeedRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<FeedRecordImportDTO> result = list.stream().map((FeedRecordEntity entity) -> {
            FeedRecordImportDTO importDTO = FeedRecordImportDTO.builder().build();
            BeanUtils.copyProperties(entity, importDTO);
            if (entity.getProductFlowCodeRecordEntity() != null) {
                importDTO.setProductFlowCode(entity.getProductFlowCodeRecordEntity().getProductFlowCode());
                importDTO.setProductOrderNumber(entity.getProductFlowCodeRecordEntity().getProductOrderNumber());
                importDTO.setTypeName(entity.getProductFlowCodeRecordEntity().getTypeName());
            }
            return importDTO;
        }).collect(Collectors.toList());
        return result;
    }

    @Override
    public void saveFeedRecord(List<FeedRecordDto> feedRecordDtoList, Integer workOrderId, Integer facId, String username) {
        if (CollectionUtils.isEmpty(feedRecordDtoList)) {
            return;
        }
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrderEntity = workOrderService.getById(workOrderId);
        if (Objects.isNull(workOrderEntity)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(workOrderId));
        }
        List<FeedRecordEntity> list = new ArrayList<>(feedRecordDtoList.size());
        for (FeedRecordDto feedRecordDto : feedRecordDtoList) {
            FeedRecordEntity feedRecordEntity = this.getById(feedRecordDto.getFeedRecordId());
            if (feedRecordEntity == null) {
                list.add(FeedRecordEntity.builder().lineId(feedRecordDto.getLineId())
                        .facId(feedRecordDto.getFacId())
                        .workOrderNum(workOrderEntity.getWorkOrderNumber())
                        .materialName(feedRecordDto.getMaterialName())
                        .materialCode(feedRecordDto.getMaterialCode())
                        .batchNumber(feedRecordDto.getBatchNumber())
//                        .supplierName(feedRecordDto.getSupplierName())
                        .feedTime(new Date())
                        .feedBy(username)
                        .materialNum(feedRecordDto.getMaterialNum())
                        .relevanceMaterialCode(feedRecordDto.getMaterialCode()).build());
            } else {
                //上料时间和上料人不变
                list.add(FeedRecordEntity.builder().lineId(feedRecordDto.getLineId())
                        .facId(feedRecordDto.getFacId())
                        .workOrderNum(workOrderEntity.getWorkOrderNumber())
                        .materialName(feedRecordDto.getMaterialName())
                        .materialCode(feedRecordDto.getMaterialCode())
                        .batchNumber(feedRecordDto.getBatchNumber())
//                        .supplierName(feedRecordDto.getSupplierName())
                        .feedTime(feedRecordEntity.getFeedTime())
                        .feedBy(feedRecordEntity.getFeedBy())
                        .materialNum(feedRecordDto.getMaterialNum())
                        .relevanceMaterialCode(feedRecordDto.getMaterialCode()).build());
            }
        }
        List<FeedRecordEntity> feedRecordEntityList = this.getFeedRecordInfoTrace(workOrderId, facId, null, null);
        if (!CollectionUtils.isEmpty(feedRecordEntityList)) {
            List<Integer> ids = feedRecordEntityList.stream().map(FeedRecordEntity::getFeedRecordId).collect(Collectors.toList());
            this.removeByIds(ids);
        }
        this.saveBatch(list);
    }


    @Override
    public List<FeedRecordEntity> getFeedRecordInfoTrace(Integer workOrderId, Integer facId, Long startDate, Long endDate) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrderEntity = workOrderService.getById(workOrderId);
        if (Objects.isNull(workOrderEntity)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(workOrderId));
        }
        String workOrderNumber = workOrderEntity.getWorkOrderNumber();
        //根据工单号查询对应的上料记录信息
        LambdaQueryWrapper<FeedRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(queryWrapper, FeedRecordEntity::getWorkOrderNum, workOrderNumber);
        WrapperUtil.eq(queryWrapper, FeedRecordEntity::getFacId, facId);
        if (startDate != null && endDate != null) {
            Date start = new Date(startDate);
            Date end = new Date(endDate);
            queryWrapper.between(FeedRecordEntity::getFeedTime, start, end);
        }
        List<FeedRecordEntity> feedRecordEntityList = this.list(queryWrapper);
        setMaterialFields(feedRecordEntityList);
        showStateAndNameBatch(feedRecordEntityList);
        return feedRecordEntityList;
    }

    @Override
    public BarCodeScanDTO getBarCodeByCode(String barCode) {
        //根据批次业务时间匹配近1个月的批次数据
        LambdaQueryWrapper<BarCodeEntity> queryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(queryWrapper, BarCodeEntity::getBarCode, barCode);
        //若根据批次业务时间匹配近1个月的批次数据为空，再匹配其他时间
        BarCodeEntity barCodeEntity = barCodeService.getOne(queryWrapper);
        if (barCodeEntity == null) {
            //若两种情况都查询不出来，提示异常
            throw new ResponseException(RespCodeEnum.SYSTEM_NOT_BAR_CODE);
        }
        PurchaseReceiptEntity purchaseReceiptEntity = extPurchaseReceiptInterface.getDetailByCode(PurchaseReceiptDetailDTO.builder().receiptCode(barCodeEntity.getRelateNumber()).build());

        return BarCodeScanDTO.builder()
                .materialFields(materialService.lambdaQuery().eq(MaterialEntity::getCode, barCodeEntity.getMaterialCode()).one())
                .materialCode(barCodeEntity.getMaterialCode())
                .batchNumber(barCodeEntity.getBarCode())
                .supplierName(purchaseReceiptEntity == null ? null : purchaseReceiptEntity.getSupplierName())
                .materialNum(barCodeEntity.getCount()).build();
    }

    @Override
    public void showStateAndName(FeedRecordEntity feedRecordEntity) {
        if (Objects.isNull(feedRecordEntity)) {
            return;
        }
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
        feedRecordEntity.setOperation(FeedOperationTypeEnum.getNameByCode(feedRecordEntity.getOperationType()));
        feedRecordEntity.setStateName(FeedStateEnum.getNameByCode(feedRecordEntity.getState()));
        ProductionLineEntity productionLineEntity = productionLineService.getById(feedRecordEntity.getLineId());
        if (productionLineEntity != null) {
            feedRecordEntity.setLineName(productionLineEntity.getName());
        }
        FacilitiesEntity facilitiesEntity = facilitiesService.getById(feedRecordEntity.getFacId());
        if (facilitiesEntity != null) {
            feedRecordEntity.setFacName(facilitiesEntity.getFname());
        }
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        //上料人
        feedRecordEntity.setFeedByName(nickNames.getOrDefault(feedRecordEntity.getFeedBy(), feedRecordEntity.getFeedBy()));
        //工艺工序名称
        if (feedRecordEntity.getCodeRecordId() != null) {
            ProductFlowCodeRecordEntity productFlowCodeRecordEntity = productFlowCodeRecordMapper.selectById(feedRecordEntity.getCodeRecordId());
            if (productFlowCodeRecordEntity != null) {
                CraftProcedureEntity craftProcedureEntity = craftProcedureMapper.selectById(productFlowCodeRecordEntity.getProdureId());
                if (craftProcedureEntity != null) {
                    feedRecordEntity.setCraftProcedureName(craftProcedureEntity.getProcedureName());
                }
            }
        }
        // 展示供应商名称
        SupplierEntity supplierEntity = feedRecordEntity.getSupplierCode() == null ? null : supplierService.lambdaQuery().eq(SupplierEntity::getCode, feedRecordEntity.getSupplierCode()).one();
        feedRecordEntity.setSupplierName(Objects.nonNull(supplierEntity) ? supplierEntity.getName() : null);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(feedRecordEntity.getWorkOrderNum());
        if (workOrderEntity != null) {
            //销售订单信息
            List<OrderWorkOrderEntity> orderWorkOrderRelations = orderWorkOrderRelationService.lambdaQuery()
                    .in(OrderWorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId())
                    .list();
            List<OrderWorkOrderEntity> relateSaleOrders = orderWorkOrderRelations.stream().filter(res -> OrderNumTypeEnum.SALE_ORDER.getTypeCode().equals(res.getOrderType())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(relateSaleOrders)) {
                // 关联销售订单
                Integer saleOrderId = relateSaleOrders.get(0).getOrderId();
                SaleOrderEntity saleOrder = extSaleOrderInterface.selectSaleOrderById(saleOrderId);
                if (saleOrder != null) {
                    feedRecordEntity.setSaleOrderNumber(saleOrder.getSaleOrderNumber());
                    feedRecordEntity.setCustomerName(saleOrder.getCustomerName());
                }
            }
        }
    }

    /**
     * 批量补全上料相关信息
     *
     * @param feedRecordEntityList
     */
    public void showStateAndNameBatch(List<FeedRecordEntity> feedRecordEntityList) {
        if (CollectionUtils.isEmpty(feedRecordEntityList)) {
            return;
        }
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        Set<Integer> lineIds = new HashSet<>();
        Set<Integer> facIds = new HashSet<>();
        Set<String> names = new HashSet<>();
        Set<Integer> codeRecordIds = new HashSet<>();
        Set<String> supplierCodes = new HashSet<>();
        Set<String> workOrderNumbers = new HashSet<>();

        for (FeedRecordEntity feedRecordEntity : feedRecordEntityList) {
            lineIds.add(feedRecordEntity.getLineId());
            facIds.add(feedRecordEntity.getFacId());
            names.add(feedRecordEntity.getFeedBy());
            codeRecordIds.add(feedRecordEntity.getCodeRecordId());
            supplierCodes.add(feedRecordEntity.getSupplierCode());
            workOrderNumbers.add(feedRecordEntity.getWorkOrderNum());

        }
        ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
        //制造单元
        Map<Integer, ProductionLineEntity> productionLineEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(lineIds)) {
            List<ProductionLineEntity> productionLineEntityList = productionLineService.lambdaQuery().in(ProductionLineEntity::getProductionLineId, lineIds).list();
            productionLineEntityMap = productionLineEntityList.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, Function.identity()));
        }
        //工位
        Map<Integer, FacilitiesEntity> facilitiesEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(facIds)) {
            List<FacilitiesEntity> facilitiesEntityList = facilitiesService.lambdaQuery().in(FacilitiesEntity::getFid, facIds).list();
            facilitiesEntityMap = facilitiesEntityList.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, Function.identity()));
        }
        //用户名
        Map<String, SysUserEntity> userEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(names)) {
            List<SysUserEntity> userEntityList = sysUserService.getListByUserNames(names);
            userEntityMap = userEntityList.stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        }
        //过站记录和工艺工序
        Map<Integer, ProductFlowCodeRecordEntity> productFlowCodeRecordEntityMap = new HashMap<>();
        Map<Integer, CraftProcedureEntity> craftProcedureEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(codeRecordIds)) {
            LambdaQueryWrapper<ProductFlowCodeRecordEntity> codeRecordWrapper = new LambdaQueryWrapper<>();
            codeRecordWrapper.in(ProductFlowCodeRecordEntity::getId, codeRecordIds);
            List<ProductFlowCodeRecordEntity> productFlowCodeRecordEntityList = productFlowCodeRecordMapper.selectList(codeRecordWrapper);
            productFlowCodeRecordEntityMap = productFlowCodeRecordEntityList.stream().collect(Collectors.toMap(ProductFlowCodeRecordEntity::getId, Function.identity()));
            //工艺工序
            Set<Integer> craftProcedureIds = productFlowCodeRecordEntityList.stream().map(ProductFlowCodeRecordEntity::getProdureId).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(craftProcedureIds)) {
                List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getId, craftProcedureIds).list();
                Map<Integer, CraftProcedureEntity> craftProcedureEntityMapTemp = craftProcedureEntityList.stream().collect(Collectors.toMap(CraftProcedureEntity::getId, Function.identity()));
                for (Integer codeRecordId : productFlowCodeRecordEntityMap.keySet()) {
                    CraftProcedureEntity craftProcedureEntity = craftProcedureEntityMapTemp.get(productFlowCodeRecordEntityMap.get(codeRecordId).getProdureId());
                    if (craftProcedureEntity != null) {
                        productFlowCodeRecordEntityMap.get(codeRecordId).setProcedureName(craftProcedureEntity.getProcedureName());
                        craftProcedureEntityMap.put(codeRecordId, craftProcedureEntity);
                    }
                }
            }

        }
        //供应商
        Map<String, SupplierEntity> supplierEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(supplierCodes)) {
            List<SupplierEntity> supplierEntityList = supplierService.lambdaQuery().in(SupplierEntity::getCode, supplierCodes).list();
            supplierEntityMap = supplierEntityList.stream().collect(Collectors.toMap(SupplierEntity::getCode, Function.identity()));
        }
        //工单和销售订单
        Map<String, WorkOrderEntity> workOrderEntityMap = new HashMap<>();
        Map<String, SaleOrderEntity> saleOrderEntityMap = new HashMap<>();
        Map<String, MaterialEntity> materialEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(workOrderNumbers)) {
            List<WorkOrderEntity> workOrderEntityList = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
            workOrderEntityMap = workOrderEntityList.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
            if (!CollectionUtils.isEmpty(workOrderEntityList)) {
                for (String workOrderNumber : workOrderEntityMap.keySet()) {
                    WorkOrderEntity workOrderEntity = workOrderEntityMap.get(workOrderNumber);
                    //销售订单信息
                    List<OrderWorkOrderEntity> orderWorkOrderRelations = orderWorkOrderRelationService.lambdaQuery()
                            .in(OrderWorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId())
                            .list();
                    List<OrderWorkOrderEntity> relateSaleOrders = orderWorkOrderRelations.stream().filter(res -> OrderNumTypeEnum.SALE_ORDER.getTypeCode().equals(res.getOrderType())).collect(Collectors.toList());
                    if (!CollectionUtils.isEmpty(relateSaleOrders)) {
                        // 关联销售订单
                        Integer saleOrderId = relateSaleOrders.get(0).getOrderId();
                        SaleOrderEntity saleOrder = extSaleOrderInterface.selectSaleOrderById(saleOrderId);
                        saleOrderEntityMap.put(workOrderNumber, saleOrder);
                    }
                    //产品信息
                    materialEntityMap.put(workOrderNumber, materialService.getSimpleMaterialByCode(workOrderEntity.getMaterialCode()));
                }
            }
        }
        Map<String, String> craftProcedureNameMap = new HashMap<>();
        for (FeedRecordEntity feedRecordEntity : feedRecordEntityList) {

            //操作
            feedRecordEntity.setOperation(FeedOperationTypeEnum.getNameByCode(feedRecordEntity.getOperationType()));
            //状态名称
            feedRecordEntity.setStateName(FeedStateEnum.getNameByCode(feedRecordEntity.getState()));
            //产线名称
            if (productionLineEntityMap.get(feedRecordEntity.getLineId()) != null) {
                feedRecordEntity.setLineName(productionLineEntityMap.get(feedRecordEntity.getLineId()).getName());
            }
            //工位名称
            if (facilitiesEntityMap.get(feedRecordEntity.getFacId()) != null) {
                feedRecordEntity.setFacName(facilitiesEntityMap.get(feedRecordEntity.getFacId()).getFname());
            }
            //上料人
            if (userEntityMap.get(feedRecordEntity.getFeedBy()) != null) {
                feedRecordEntity.setFeedByName(userEntityMap.get(feedRecordEntity.getFeedBy()).getNickname());
            }
            //过站记录
            ProductFlowCodeRecordEntity productFlowCodeRecordEntity = productFlowCodeRecordEntityMap.get(feedRecordEntity.getCodeRecordId());
            if (productFlowCodeRecordEntity != null) {
                productFlowCodeRecordEntity.setTypeName(ProductFlowCodeTypeEnum.getNameByCode(productFlowCodeRecordEntity.getType()));
                feedRecordEntity.setProductFlowCodeRecordEntity(productFlowCodeRecordEntity);
            }
            //工艺工序
            if (craftProcedureEntityMap.get(feedRecordEntity.getCodeRecordId()) != null) {
                feedRecordEntity.setCraftProcedureName(craftProcedureEntityMap.get(feedRecordEntity.getCodeRecordId()).getProcedureName());
            }
            //供应商
            if (supplierEntityMap.get(feedRecordEntity.getSupplierCode()) != null) {
                feedRecordEntity.setSupplierName(supplierEntityMap.get(feedRecordEntity.getSupplierCode()).getName());
            }
            //工单信息
            if (workOrderEntityMap.get(feedRecordEntity.getWorkOrderNum()) != null) {
                feedRecordEntity.setProductOrderNumber(workOrderEntityMap.get(feedRecordEntity.getWorkOrderNum()).getProductOrderNumber());
            }
            //客户
            if (saleOrderEntityMap.get(feedRecordEntity.getWorkOrderNum()) != null) {
                feedRecordEntity.setSaleOrderNumber(saleOrderEntityMap.get(feedRecordEntity.getWorkOrderNum()).getSaleOrderNumber());
                feedRecordEntity.setCustomerName(saleOrderEntityMap.get(feedRecordEntity.getWorkOrderNum()).getCustomerName());
            }
            //产品信息
            if (materialEntityMap.get(feedRecordEntity.getWorkOrderNum()) != null) {
                feedRecordEntity.setProductCode(materialEntityMap.get(feedRecordEntity.getWorkOrderNum()).getCode());
                feedRecordEntity.setProductName(materialEntityMap.get(feedRecordEntity.getWorkOrderNum()).getName());
            }
            if (feedRecordEntity.getProductFlowCodeRecordEntity() == null) {
                // 没有流水码时，即上料小程序，查工位下的工单的工序名称（可能多个）
                try {
                    String key = feedRecordEntity.getFacId() + feedRecordEntity.getWorkOrderNum();
                    if (craftProcedureNameMap.get(key) != null) {
                        feedRecordEntity.setCraftProcedureName(craftProcedureNameMap.get(key));
                    } else {
                        List<CraftProcedureEntity> craftProcedureListByFidAndWorkOrder = craftProcedureService.getCraftProcedureEntitiesByMaterialFid(feedRecordEntity.getFacId(), feedRecordEntity.getWorkOrderNum());
                        feedRecordEntity.setCraftProcedureName(craftProcedureListByFidAndWorkOrder.stream().map(CraftProcedureEntity::getProcedureName).collect(Collectors.joining(",")));
                        craftProcedureNameMap.put(key, feedRecordEntity.getCraftProcedureName());
                    }
                } catch (Exception e) {
                    log.debug(e.getMessage());
                }
            }
        }


    }

    /**
     * 添加上料记录并增加出库记录
     *
     * @param feedRecordEntity
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addFeedRecordAndOutDelivery(FeedRecordEntity feedRecordEntity) {
        //添加上料记录
        this.save(feedRecordEntity);
        StockMaterialDetailEntity stockMaterialDetailEntity = StockMaterialDetailEntity.builder()
                .productCode(feedRecordEntity.getMaterialCode())
                .build();
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(feedRecordEntity.getMaterialCode());
        if (materialEntity != null) {
            stockMaterialDetailEntity.setMaterialRemark(materialEntity.getRemark());
            stockMaterialDetailEntity.setPlanAmount(feedRecordEntity.getMaterialNum());
            stockMaterialDetailEntity.setActualAmount(feedRecordEntity.getMaterialNum());
        }

        List<StockMaterialDetailEntity> stockMaterialDetailEntities = new ArrayList<>();
        stockMaterialDetailEntities.add(stockMaterialDetailEntity);

        Date date = new Date();
        //添加出库记录
        StockInAndOutEntity stockInAndOutEntity = StockInAndOutEntity.builder()
                .warehouseId(feedRecordEntity.getWarehouseId())
                .warehouseCode(feedRecordEntity.getWarehouseCode())
                .inOrOutType(StockInputOrOutputTypeEnum.OUTPUT_WORK_ORDER_TAKE_OUT.getTypeCode())
                .applyPerson(feedRecordEntity.getFeedBy())
                .remark("上料自动出库")
                .materialDetails(stockMaterialDetailEntities)
                .planAmount(feedRecordEntity.getMaterialNum())
                .actualAmount(feedRecordEntity.getMaterialNum())
                .relateOrders(feedRecordEntity.getWorkOrderNum())
                .planTime(date)
                .actualTime(date)
                .warehouseManager(feedRecordEntity.getFeedBy())
                .createBy(feedRecordEntity.getFeedBy())
                .createTime(date)
                .build();
        //拿到用户信息
        SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, feedRecordEntity.getFeedBy()).one();
        if (sysUserEntity != null) {
            stockInAndOutEntity.setPersonPhone(sysUserEntity.getMobile());
            stockInAndOutEntity.setManagerPhone(sysUserEntity.getMobile());
        }
        //生成入库单号
        String orderNumber = codeFactory.getOrderNumber(workPropertise.getStockInputHeader());
        StockInAndOutEntity one = JacksonUtil.getResponseObject(stockInAndOutInterface.getSimpleDetailByOrderNumber(orderNumber), StockInAndOutEntity.class);
        if (one != null) {
            throw new ResponseException(RespCodeEnum.STOCK_ORDER_NUMBER_EXIST);
        }
        stockInAndOutEntity.setOrderNumber(orderNumber);
        //生成出库单
        stockInAndOutInterface.createReleasedInputOrOutputOrder(stockInAndOutEntity);
        //修改状态为完成
        stockInAndOutEntity.setState(StockOrderStateEnum.FINISHED.getCode());
        stockInAndOutInterface.checkStateBeforeUpdate(stockInAndOutEntity);

        //刷新投入数
        commonService.dealInput(null, null, feedRecordEntity.getMaterialNum(), feedRecordEntity.getWorkOrderNum(), null);
    }

    /**
     * 添加上料记录并增加出库记录
     *
     * @param feedRecordEntity
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FeedRecordEntity addFeedRecord(FeedRecordEntity feedRecordEntity) {
        //添加上料记录
        this.save(feedRecordEntity);
        //刷新投入数
        commonService.dealInput(null, null, feedRecordEntity.getMaterialNum(), feedRecordEntity.getWorkOrderNum(), null);
        return feedRecordEntity;
    }

    /**
     * 批量添加上料记录
     *
     * @param feedRecordList
     */
    @Override
    public void addFeedRecordList(List<FeedRecordEntity> feedRecordList) {
        //添加上料记录
        this.saveBatch(feedRecordList);
    }


    /**
     * 删除上料记录
     *
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FeedRecordEntity deleteFeedRecord(Integer id, String userName) {
        //删除上料记录
        FeedRecordEntity feedRecordEntity = this.getById(id);
        if (feedRecordEntity == null) {
            return null;
        }
        // 逻辑删除，更改状态
        feedRecordEntity.setState(FeedStateEnum.DISABLE.getCode());
        this.updateById(feedRecordEntity);
        //刷新投入数
        commonService.dealInput(null, null, feedRecordEntity.getMaterialNum() == null ? 0 : (-feedRecordEntity.getMaterialNum()), feedRecordEntity.getWorkOrderNum(), null);
        return feedRecordEntity;
    }

    /**
     * 解绑
     *
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FeedRecordEntity unbind(Integer id, Integer newCodeRecordId, String userName) {
        // 失效旧上料记录
        FeedRecordEntity feedRecordEntity = deleteFeedRecord(id, userName);
        if (feedRecordEntity == null) {
            return null;
        }
        // 添加解绑记录
        feedRecordEntity.setRelateFeedRecordId(feedRecordEntity.getFeedRecordId());
        feedRecordEntity.setState(FeedStateEnum.DISABLE.getCode());
        feedRecordEntity.setOperationType(FeedOperationTypeEnum.UNBIND.getCode());
        feedRecordEntity.setCodeRecordId(newCodeRecordId);
        feedRecordEntity.setFeedTime(new Date());
        feedRecordEntity.setFeedBy(userName);
        feedRecordEntity.setFeedRecordId(null);
        this.save(feedRecordEntity);
        return feedRecordEntity;
    }


    /**
     * 维修记录选择材料时拿到上料列表
     *
     * @param productFlowCode
     * @return
     */
    @Override
    public List<FeedRecordEntity> getFeedRecordByCode(String productFlowCode) {
        //拿到所有扫码记录
        List<Integer> recordIds = getRecordIds(productFlowCode);
        if (CollectionUtils.isEmpty(recordIds)) {
            return null;
        }
        //拿到对应记录所有物料信息
        LambdaQueryWrapper<FeedRecordEntity> feedRecordQueryWrapper = new LambdaQueryWrapper<>();
        feedRecordQueryWrapper.in(FeedRecordEntity::getState, FeedStateEnum.RELEASED.getCode());
        feedRecordQueryWrapper.in(FeedRecordEntity::getCodeRecordId, recordIds.toArray()).orderByDesc(FeedRecordEntity::getFeedTime);
        return this.list(feedRecordQueryWrapper);
    }

    private void setMaterialFields(List<FeedRecordEntity> feedRecordEntityList) {
        if (CollectionUtils.isEmpty(feedRecordEntityList)) {
            return;
        }
        // 设置物料名称
        Set<String> codes = feedRecordEntityList.stream().map(FeedRecordEntity::getMaterialCode).collect(Collectors.toSet());
        List<MaterialEntity> list = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, codes)
                .list();
        Map<String, MaterialEntity> codeMaterialMap = list.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));

        for (FeedRecordEntity feedRecordEntity : feedRecordEntityList) {
            MaterialEntity materialEntity = codeMaterialMap.get(feedRecordEntity.getMaterialCode());
            feedRecordEntity.setMaterialName(materialEntity == null ? null : materialEntity.getName());
            feedRecordEntity.setMaterialFields(materialEntity);
        }
    }

    /**
     * 查询上料列表
     *
     * @param dto
     * @return
     */
    @Override
    public Page<FeedRecordEntity> getFeedRecords(FeedRecordSelectDTO dto) {
        //拿到对应记录所有物料信息
        LambdaQueryWrapper<FeedRecordEntity> feedRecordQueryWrapper = new LambdaQueryWrapper<>();
        if (dto.getFeedStartTime() != null && dto.getFeedEndTime() != null) {
            feedRecordQueryWrapper
                    .between(FeedRecordEntity::getFeedTime, dto.getFeedStartTime(), dto.getFeedEndTime())
                    .orderByDesc(FeedRecordEntity::getFeedTime)
                    .orderByDesc(FeedRecordEntity::getFeedRecordId);
        }

        return this.page(new Page<>(dto.getCurrent(), dto.getSize()), feedRecordQueryWrapper);
    }


    /**
     * 拿到条码对应扫码记录
     *
     * @param productFlowCode
     * @return
     */
    @Override
    public List<Integer> getRecordIds(String productFlowCode) {
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> recordLambdaQueryWrapper = new LambdaQueryWrapper<>();
        recordLambdaQueryWrapper.eq(ProductFlowCodeRecordEntity::getProductFlowCode, productFlowCode);
        List<Integer> recordIds = productFlowCodeRecordMapper.selectList(recordLambdaQueryWrapper).stream().map(ProductFlowCodeRecordEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(recordIds)) {
            return null;
        }
        return recordIds;
    }


    @Override
    public void recordSubmit(FeedSubmitDTO dto) {
        String materialCodes = dto.getRecords().stream().map(FeedSubmitDTO.Record::getMaterialCode).collect(Collectors.joining(Constant.CN_DUN_HAO));
        // 防错校验
        this.scannerCheckMaterial(true, dto.getMaterialMatching(), materialCodes, dto.getWorkOrderNumber(), dto.getCraftProcedureId());
        Date now = new Date();
        FacilitiesEntity facilities = facilitiesService.getById(dto.getFid());
        if (facilities == null) {
            throw new ResponseException("未找到工位, id = " + dto.getFid());
        }
        String username = userAuthenService.getUsername();
        List<FeedRecordEntity> records = dto.getRecords().stream().map(e -> {
            FeedRecordEntity recordEntity = FeedRecordEntity.builder()
                    .lineId(facilities.getProductionLineId())
                    .facId(dto.getFid())
                    .workOrderNum(dto.getWorkOrderNumber())
                    .feedTime(now)
                    .feedBy(username)
                    .materialNum(e.getNum())
                    .build();
            this.buildFeedRecordMaterialProp(recordEntity, e.getMaterialCode());
            return recordEntity;
        }).collect(Collectors.toList());
        saveBatch(records);
    }


    @Override
    public void scannerCheckMaterial(Boolean materialCheck, String checkType, String materialCodes, String workOrderNumber, Integer craftProcedureId) {
        if (!materialCheck || StringUtils.isBlank(materialCodes)) {
            return;
        }
        List<ProcedureMaterialUsedEntity> procedureMaterials = null;
        String[] splits = materialCodes.split(Constant.CN_DUN_HAO);
        for (String materialCode : splits) {
            if (MaterialMatchingEnum.MATERIAL.getType().equals(checkType)) {
                // 物料匹配
                this.materialMatching(materialCode);
            } else if (MaterialMatchingEnum.BOM_MATERIAL.getType().equals(checkType)) {
                // bom物料匹配
                this.bomMaterialMatching(workOrderNumber, materialCode);
            } else if (MaterialMatchingEnum.MATERIAL_LIST.getType().equals(checkType)) {
                // 用料清单匹配
                this.materialListMatching(workOrderNumber, materialCode);
            } else if (MaterialMatchingEnum.PROCEDURE_MATERIAL.getType().equals(checkType)) {
                // 工序物料匹配
                if (CollectionUtils.isEmpty(procedureMaterials)) {
                    // 查询工序对应的工序物料
                    procedureMaterials = procedureMaterialUsedService.lambdaQuery()
                            .eq(ProcedureMaterialUsedEntity::getProcedureId, craftProcedureId)
                            .list();
                }
                this.procedureMaterialMatching(procedureMaterials, materialCode);
            }
        }
    }

    /**
     * 一般工位机,上料防错-物料检查
     * 物料匹配
     */
    private void materialMatching(String materialCode) {
        MaterialEntity material = materialService.lambdaQuery()
                .eq(MaterialEntity::getCode, materialCode)
                .one();
        if (Objects.isNull(material)) {
            log.error("物料匹配, 无{}物料信息", materialCode);
            throw new ResponseException("无" + materialCode + "物料信息");
        }
    }

    /**
     * bom物料匹配：扫描到的物料与工单物料的bom子物料进行匹配
     */
    private void bomMaterialMatching(String workOrderNumber, String materialCode) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        BomService bomService = SpringUtil.getBean(BomService.class);
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        BomEntity latestBom = bomService.getLatestBomByCode(workOrder.getMaterialCode(), workOrder.getSkuId());
        if (Objects.isNull(latestBom)) {
            log.error("bom物料匹配, 物料对应bom不存在, {}", workOrder.getMaterialCode());
            throw new ResponseException("物料对应bom不存在");
        }
        boolean flag = true;
        for (BomRawMaterialEntity bomRawMaterial : latestBom.getBomRawMaterialEntities()) {
            if (bomRawMaterial.getCode().equals(materialCode)) {
                flag = false;
                break;
            }
        }
        if (flag) {
            log.error("bom物料匹配, 物料({})与工单物料的bom子物料不匹配", materialCode);
            throw new ResponseException("物料(" + materialCode + ")与工单物料的bom子物料不匹配");
        }
    }

    /**
     * 用料清单匹配：物料与工单物料中的用料清单进行匹配
     */
    private void materialListMatching(String workOrderNumber, String materialCode) {
        // TODO 产品说现在没有生产工单用料清单, 使用该生产工单关联生产订单的用料清单(V2.10)
        // 查询工单关联的生产订单
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        String productOrderNumber = workOrder.getProductOrderNumber();
        if (StringUtils.isEmpty(productOrderNumber)) {
            log.error("用料清单匹配, 该工单未关联生产订单, workOrderNumber:{}", workOrderNumber);
            throw new ResponseException("该工单未关联生产订单");
        }

        ProductOrderMaterialListSelectOpenDTO build = ProductOrderMaterialListSelectOpenDTO.builder().relateType(MaterialListRelateOrderEnum.WORK_ORDER.getCode()).relateNumber(productOrderNumber).build();
        PageResult<ProductOrderMaterialListEntity> page = extProductOrderMaterialListInterface.getProductOrderMaterialListList(build);


        if (CollectionUtils.isEmpty(page.getRecords())) {
            log.error("用料清单匹配, 未找到关联的用料清单, workOrderNumber:{}, productOrderNumber:{}", workOrderNumber, productOrderNumber);
            throw new ResponseException("未找到关联的用料清单");
        }
        // 生效状态
        List<ProductOrderMaterialListEntity> materialLists = page.getRecords().stream().filter(res -> MaterialListStateEnum.RELEASED.getCode() == res.getState()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(materialLists)) {
            log.error("用料清单匹配, 未找到关联的用料清单, workOrderNumber:{}, productOrderNumber:{}", workOrderNumber, productOrderNumber);
            throw new ResponseException("未找到关联的用料清单");
        }
        // materialLists 应该只有一个
        ProductOrderMaterialListEntity materialListEntity = materialLists.get(0);

        boolean flag = true;
        for (ProductOrderMaterialListMaterialEntity material : materialListEntity.getRelatedMaterialList()) {
            if (material.getMaterialCode().equals(materialCode)) {
                flag = false;
                break;
            }
        }
        if (flag) {
            log.error("用料清单匹配, 物料({})与工单物料中的用料清单不匹配", materialCode);
            throw new ResponseException("物料(" + materialCode + ")与工单物料中的用料清单不匹配");
        }
    }

    /**
     * 工序物料匹配：物料与工单物料对应此工位上工序的工序物料进行匹配
     */
    private void procedureMaterialMatching(List<ProcedureMaterialUsedEntity> procedureMaterials, String materialCode) {
        if (CollectionUtils.isEmpty(procedureMaterials)) {
            log.error("工序物料匹配, 工单物料对应此工位上工序的工序物料为空");
            throw new ResponseException("工序的工序物料为空");
        }
        boolean flag = true;
        for (ProcedureMaterialUsedEntity procedureMaterial : procedureMaterials) {
            if (procedureMaterial.getMaterialCode().equals(materialCode)) {
                flag = false;
                break;
            }
        }
        if (flag) {
            log.error("工序物料匹配, 物料({})与工单物料对应此工位上工序的工序物料不匹配", materialCode);
            throw new ResponseException("物料(" + materialCode + ")与工单物料对应此工位上工序的工序物料不匹配");
        }
    }


    @Override
    public void buildFeedRecordMaterialProp(FeedRecordEntity feedRecordEntity, String materialCode) {
        feedRecordEntity.setMaterialCode(materialCode);
        //先找单品码
        ProductFlowCodeService productFlowCodeService = SpringUtil.getBean(ProductFlowCodeService.class);
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(materialCode);
        if (productFlowCodeEntity != null) {
            if (productFlowCodeEntity.getType().equals(ProductFlowCodeTypeEnum.PURCHASE_PRODUCT_CODE.getCode())) {
                PurchaseEntity purchaseEntity = extPurchaseInterface.getPurchaseByCode(PurchaseDetailDTO.builder().purchaseCode(productFlowCodeEntity.getRelationNumber()).build());
                if (purchaseEntity != null) {
                    // 查询供应商相关信息
                    SupplierEntity supplierEntity = supplierService.getEntityByCode(SupplierDetailDTO.builder().code(purchaseEntity.getSupplierCode()).build());
                    feedRecordEntity.setSupplierCode(purchaseEntity.getSupplierCode());
                    feedRecordEntity.setSupplierName(Objects.nonNull(supplierEntity) ? supplierEntity.getName() : null);
                }
            }
            feedRecordEntity.setRelevanceMaterialCode(productFlowCodeEntity.getMaterialCode());
            feedRecordEntity.setMaterialName(productFlowCodeEntity.getMaterialName());
        } else {
            //再找批次码
            BarCodeEntity barCodeEntity = barCodeService.getBarCodeByCode(materialCode);
            if (barCodeEntity != null) {
                feedRecordEntity.setSupplierName(barCodeEntity.getSupplier());
                feedRecordEntity.setRelevanceMaterialCode(barCodeEntity.getMaterialCode());
                MaterialEntity material = materialService.lambdaQuery().eq(MaterialEntity::getCode, barCodeEntity.getMaterialCode()).one();
                feedRecordEntity.setMaterialName(material == null ? null : material.getName());
                feedRecordEntity.setBatchNumber(barCodeEntity.getBarCode());
            } else {
                //再找物料码
                MaterialEntity material = materialService.lambdaQuery().eq(MaterialEntity::getCode, materialCode).one();
                feedRecordEntity.setMaterialCode(materialCode);
                feedRecordEntity.setRelevanceMaterialCode(material == null ? null : material.getCode());
                feedRecordEntity.setMaterialName(material == null ? null : material.getName());
            }
        }
        feedRecordEntity.setFeedRecordId(null);
    }

    @Override
    public MaterialEntity feedScannerCheckMaterial(String checkType, String materialCode, String workOrderNumber, Integer craftProcedureId) {
        if (MaterialMatchingEnum.NO.getType().equals(checkType)) {
            // 无匹配
            return this.noMatching(materialCode, workOrderNumber);
        } else if (MaterialMatchingEnum.MATERIAL.getType().equals(checkType)) {
            // 物料匹配
            return this.materialAndBarCodeMatching(materialCode, workOrderNumber);
        } else if (MaterialMatchingEnum.BOM_MATERIAL.getType().equals(checkType)) {
            // bom物料匹配
            return this.bomMaterialAndBarCodeMatching(workOrderNumber, materialCode);
        } else if (MaterialMatchingEnum.PROCEDURE_MATERIAL.getType().equals(checkType)) {
            // 工序物料匹配
            return this.procedureMaterialAndBarCodeMatching(craftProcedureId, materialCode);
        }
        return null;
    }

    /**
     * 无匹配
     */
    private MaterialEntity noMatching(String materialCode, String workOrderNumber) {
        // 物料批次码匹配
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        MaterialEntity materialEntity = this.codeMatching(materialCode, Stream.of(workOrder.getMaterialCode()).collect(Collectors.toList()));
        if (materialEntity != null) {
            return materialEntity;
        }
        // 物料码匹配
        materialEntity = materialService.getSimpleMaterialByCode(materialCode);
        if (Objects.nonNull(materialEntity)) {
            materialEntity.setIsBarCode(false);
        }
        return materialEntity;
    }

    /**
     * 物料匹配
     */
    private MaterialEntity materialAndBarCodeMatching(String materialCode, String workOrderNumber) {
        // 物料批次码匹配
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        MaterialEntity materialEntity = this.codeMatching(materialCode, Stream.of(workOrder.getMaterialCode()).collect(Collectors.toList()));
        if (materialEntity != null) {
            return materialEntity;
        }
        // 物料码匹配
        materialEntity = materialService.getSimpleMaterialByCode(materialCode);
        if (Objects.isNull(materialEntity)) {
            log.error("物料匹配, 无{}物料信息", materialCode);
            throw new ResponseException("未识别到对应物料信息，请检查物料原始编码是否正确");
        }
        materialEntity.setIsBarCode(false);
        return materialEntity;
    }

    /**
     * 物料条码匹配
     *
     * @param materialCode 物料原始码
     * @param materialList
     * @return
     */
    private MaterialEntity codeMatching(String materialCode, List<String> materialList) {
        ProductFlowCodeEntity codeEntity = productFlowCodeService.lambdaQuery().eq(ProductFlowCodeEntity::getProductFlowCode, materialCode)
                .in(ProductFlowCodeEntity::getMaterialCode, materialList)
                .one();
        if (codeEntity != null) {
            MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(codeEntity.getMaterialCode());
            materialEntity.setIsBarCode(true);
            return materialEntity;
        }
        return null;
    }

    /**
     * bom物料匹配：扫描到的物料与工单物料的bom子物料进行匹配
     */
    private MaterialEntity bomMaterialAndBarCodeMatching(String workOrderNumber, String materialCode) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        WorkOrderEntity workOrderEntity = workOrderService.selectMaterialCheck(workOrder.getWorkOrderId());
        List<WorkOrderMaterialCheckMaterialEntity> checkMaterialList = workOrderEntity.getCheckMaterialList();
        if (CollectionUtils.isEmpty(checkMaterialList)) {
            log.error("bom物料匹配, 物料对应bom不存在, {}", materialCode);
            throw new ResponseException("物料对应bom不存在");
        }
        List<String> materialCodeList = checkMaterialList.stream().map(WorkOrderMaterialCheckMaterialEntity::getMaterialCode).collect(Collectors.toList());
        MaterialEntity materialEntity = this.codeMatching(materialCode, materialCodeList);
        if (materialEntity != null) {
            return materialEntity;
        }
        for (WorkOrderMaterialCheckMaterialEntity checkMaterialEntity : checkMaterialList) {
            if (checkMaterialEntity.getMaterialCode().equals(materialCode)) {
                materialEntity = materialService.getSimpleMaterialByCode(materialCode);
                materialEntity.setIsBarCode(false);
                return materialEntity;
            }
        }
        log.error("bom物料匹配, 物料({})与工单物料的bom子物料不匹配", materialCode);
        throw new ResponseException("未识别到对应物料信息，请检查物料原始编码是否正确");
    }

    /**
     * 工序物料匹配：物料与工单物料对应此工位上工序的工序物料进行匹配
     */
    private MaterialEntity procedureMaterialAndBarCodeMatching(Integer craftProcedureId, String materialCode) {
        // 查询工序对应的工序物料
        List<ProcedureMaterialUsedEntity> procedureMaterials = procedureMaterialUsedService.lambdaQuery()
                .eq(ProcedureMaterialUsedEntity::getProcedureId, craftProcedureId)
                .list();
        if (CollectionUtils.isEmpty(procedureMaterials)) {
            log.error("工序物料匹配, 工单物料对应此工位上工序的工序物料为空");
            throw new ResponseException("工序的工序物料为空");
        }
        List<String> materialCodeList = procedureMaterials.stream().map(ProcedureMaterialUsedEntity::getMaterialCode).collect(Collectors.toList());
        MaterialEntity materialEntity = this.codeMatching(materialCode, materialCodeList);
        if (materialEntity != null) {
            return materialEntity;
        }
        for (ProcedureMaterialUsedEntity procedureMaterial : procedureMaterials) {
            if (procedureMaterial.getMaterialCode().equals(materialCode)) {
                materialEntity = materialService.getSimpleMaterialByCode(materialCode);
                materialEntity.setIsBarCode(false);
                return materialEntity;
            }
        }
        log.error("工序物料匹配, 物料({})与工单物料对应此工位上工序的工序物料不匹配", materialCode);
        throw new ResponseException("未识别到对应物料信息，请检查物料原始编码是否正确");
    }
}
