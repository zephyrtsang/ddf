package com.yelink.dfs.service.impl.order;

import com.alibaba.fastjson.JSONArray;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.model.BusinessUnitStateEnum;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.constant.order.MaterialListTakeOutStateEnum;
import com.yelink.dfs.constant.order.OrderStateEnum;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.constant.task.TaskStateEnum;
import com.yelink.dfs.controller.order.WorkOrderMaterialListExportV2Handler;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.VersionChangeRecordSelectDTO;
import com.yelink.dfs.entity.common.config.dto.MaterialLossRateConfDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitSelectDTO;
import com.yelink.dfs.entity.model.vo.BusinessUnitVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderMaterialListImportDTO;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.entity.product.dto.AuxiliaryAttrValueSelectDTO;
import com.yelink.dfs.entity.product.dto.BomSelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.task.dto.TaskDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertRowDTO;
import com.yelink.dfs.entity.task.vo.TaskUserVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.WorkOrderMaterialListMapper;
import com.yelink.dfs.open.v1.material.dto.SkuDetailDTO;
import com.yelink.dfs.open.v1.production.dto.BomMaterialSelectDTO;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;
import com.yelink.dfs.open.v2.order.dto.BatchChangeStateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialExportReq;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListDetailQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListUpdateInsertDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchDeleteResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchInsertResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchUpdateResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListSyncResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.pushdown.writeback.WriteBackWorkOrder2WorkMaterialList;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.common.config.FieldMappingService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.common.config.OrderTypeItemService;
import com.yelink.dfs.service.model.BusinessUnitService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.AuxiliaryAttrValueService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialAuxiliaryAttrService;
import com.yelink.dfs.service.product.MaterialAuxiliaryAttrSkuService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfscommon.api.wms.StockInAndOutInterface;
import com.yelink.dfscommon.api.wms.StockInventoryDetailInterface;
import com.yelink.dfscommon.api.wms.StockInventoryLedgerInterface;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.constant.BusinessTypeEnum;
import com.yelink.dfscommon.constant.CategoryTypeEnum;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.MaterialStateEnum;
import com.yelink.dfscommon.constant.OperationType;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.constant.ams.WorkOrderMaterialListMaterialChooseEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.MaterialListRelateOrderEnum;
import com.yelink.dfscommon.constant.dfs.MaterialLossRateEnum;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import com.yelink.dfscommon.constant.dfs.config.BomSplitTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.wms.StockInputOrOutputTypeEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ExcelTemplateSetDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.MaterialCodeAndSkuIdSelectDTO;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.dto.ams.open.order.MaterialListQuantityParam;
import com.yelink.dfscommon.dto.ams.order.CraftProcedureMaterialListDTO;
import com.yelink.dfscommon.dto.ams.order.MaterialListDTO;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.FieldMappingSelectDTO;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.dto.dfs.BomVO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuInsertResDTO;
import com.yelink.dfscommon.dto.dfs.OrderMaterialListDTO;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierInfoDTO;
import com.yelink.dfscommon.dto.dfs.RuleDetailDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.dto.dfs.push.AbstractPushDTO;
import com.yelink.dfscommon.dto.dfs.push.BomPushWorkOrderMaterialListVO;
import com.yelink.dfscommon.dto.dfs.push.SourceOrderPushDownMaterialListVO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownRecordDeleteDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownRecordSelectDTO;
import com.yelink.dfscommon.dto.query.PushDownQueryDTO;
import com.yelink.dfscommon.dto.wms.StockInventoryLedgerSelectDTO;
import com.yelink.dfscommon.entity.ams.dto.MaterialListSelectDTO;
import com.yelink.dfscommon.entity.dfs.ActualPushDownConfigDTO;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;
import com.yelink.dfscommon.entity.dfs.FieldMappingEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrSkuEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownIdentifierEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.OrderTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderTypeItemEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.entity.dfs.dto.WorkOrderExtendDTO;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.entity.wms.StockInventoryLedgerEntity;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.dfscommon.utils.Rational;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.dfscommon.vo.pushdown.OrderMaterialListVO;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.inner.service.impl.kafka.task.TaskRegisterServiceImpl;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import com.yelink.sdk.task.constant.OrderCategoryEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author sunwu
 * @Date 2022/9/1 14:52
 */
@Slf4j
@Service
public class WorkOrderMaterialListImpl extends ServiceImpl<WorkOrderMaterialListMapper, WorkOrderMaterialListEntity> implements WorkOrderMaterialListService {

    @Autowired
    private WorkOrderMaterialListMaterialService materialListMaterialService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private ApproveConfigService approveConfigService;
    @Autowired
    private StockInventoryDetailInterface stockInventoryDetailInterface;
    @Resource
    private OrderTypeConfigService orderTypeConfigService;
    @Resource
    private OrderTypeItemService orderTypeItemService;
    @Resource
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @Autowired
    private SysUserService userService;
    @Autowired
    protected StockInAndOutInterface stockInAndOutInterface;
    @Autowired
    private MaterialService materialService;
    @Resource
    @Lazy
    private VersionChangeRecordService versionChangeRecordService;
    @Resource
    private OrderPushDownRecordService pushDownRecordService;
    @Resource
    private OrderPushDownConfigService pushDownConfigService;
    @Autowired
    private SkuService skuService;
    @Resource
    private BusinessConfigService businessConfigService;
    @Resource
    private FieldMappingService fieldMappingService;
    @Resource
    @Lazy
    private BomService bomService;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;
    @Resource
    @Lazy
    private MaterialAuxiliaryAttrService materialAuxiliaryAttrService;
    @Resource
    @Lazy
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Autowired
    private StockInventoryLedgerInterface stockInventoryLedgerInterface;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private BomRawMaterialService bomRawMaterialService;
    @Resource
    private WriteBackWorkOrder2WorkMaterialList writeBackWorkOrder2WorkMaterialList;
    @Resource
    @Lazy
    private ProcedureMaterialUsedService procedureMaterialUsedService;
    @Resource
    @Lazy
    private CommonService commonService;
    @Resource
    @Lazy
    private OrderPushDownConfigService orderPushDownConfigService;
    @Resource
    private UploadService uploadService;
    @Resource
    private OpLogManualRecorder opLogManualRecorder;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    private AuxiliaryAttrValueService auxiliaryAttrValueService;
    @Resource
    private MaterialAuxiliaryAttrSkuService materialSkuService;
    @Resource
    private BusinessUnitService businessUnitService;
    @Resource
    private OrderPushDownRecordService orderPushDownRecordService;
    @Resource
    private OrderPushDownIdentifierService orderPushDownIdentifierService;
    @Autowired
    private TaskRegisterServiceImpl taskRegister;
    @Resource
    private ExcelService excelService;

    @Override
    public Page<WorkOrderMaterialListEntity> getList(MaterialListSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();
        String showType = StringUtils.isBlank(selectDTO.getShowType()) ? ShowTypeEnum.ORDER.getType() : selectDTO.getShowType();
        // 条件查询
        LambdaQueryWrapper<WorkOrderMaterialListEntity> wrapper = mainConditionQuery(selectDTO);

        Page<WorkOrderMaterialListEntity> page = new Page<>();
        if (ShowTypeEnum.ORDER.getType().equals(showType)) {
            if (StringUtils.isNotBlank(selectDTO.getBusinessUnitCode())) {
                List<WorkOrderMaterialListMaterialEntity> list = materialListMaterialService.lambdaQuery().eq(WorkOrderMaterialListMaterialEntity::getBusinessUnitCode, selectDTO.getBusinessUnitCode())
                        .list();
                List<Integer> collect = list.stream().map(WorkOrderMaterialListMaterialEntity::getMaterialListId).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(collect)) {
                    return page;
                }
                wrapper.in(WorkOrderMaterialListEntity::getMaterialListId, collect);
            }
            // 只展示订单信息
            // 更新时间倒序
            wrapper.orderByDesc(WorkOrderMaterialListEntity::getCreateTime);
            wrapper.orderByDesc(WorkOrderMaterialListEntity::getMaterialListId);
            page = this.page(new Page<>(current, size), wrapper);
            //下推需要物料数据
            setMaterialForList(page.getRecords());
        } else if (ShowTypeEnum.MATERIAL.getType().equals(showType)) {
            // 使用订单条件,查询全部符合条件的用料清单列表
            List<WorkOrderMaterialListEntity> allOrders = this.list(wrapper);
            Map<Integer, WorkOrderMaterialListEntity> saleOrderIdEntityMap = allOrders.stream().collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListId, o -> o));
            Set<Integer> materialListId = saleOrderIdEntityMap.keySet();
            if (CollectionUtils.isEmpty(materialListId)) {
                return new Page<>();
            }
            // 获取主物料物料列表
            List<MaterialCodeAndSkuIdSelectDTO> mainCodes = allOrders.stream()
                    .map(entity -> MaterialCodeAndSkuIdSelectDTO.builder()
                            .materialCode(entity.getRelateMaterialCode())
                            .skuId(entity.getRelateSkuId()).build())
                    .collect(Collectors.toList());
            Map<String, com.yelink.dfs.entity.product.MaterialEntity> mainMaterialMap = materialService.getMaterialEntity(mainCodes);
            // 子物料条件查询
            LambdaQueryWrapper<WorkOrderMaterialListMaterialEntity> materialWrapper = materialConditionQuery(selectDTO, materialListId);
            // 使用物料条件查询
            if (selectDTO.getMaterialFields() != null || !CollectionUtils.isEmpty(selectDTO.getMaterialSkus())) {
                MaterialEntitySelectDTO materialEntitySelectDTO = new MaterialEntitySelectDTO();
                BeanUtils.copyProperties(selectDTO.getMaterialFields(), materialEntitySelectDTO);
                //使用物料条件查询
                MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(materialEntitySelectDTO)
                        .materialSkus(selectDTO.getMaterialSkus()).build();
                MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
                if (skuDTO != null && skuDTO.getUseConditions()) {
                    List<String> materialCodes = skuDTO.getMaterialCodes();
                    List<Integer> skuIds = skuDTO.getSkuIds();
                    if (CollectionUtils.isEmpty(materialCodes) && CollectionUtils.isEmpty(skuIds)) {
                        return new Page<>();
                    } else {
                        materialWrapper.in(!CollectionUtils.isEmpty(materialCodes), WorkOrderMaterialListMaterialEntity::getMaterialCode, materialCodes);
                        materialWrapper.in(!CollectionUtils.isEmpty(skuIds), WorkOrderMaterialListMaterialEntity::getSkuId, skuIds);
                    }
                }
            }


            Page<WorkOrderMaterialListMaterialEntity> materialPage = materialListMaterialService.page(new Page<>(current, size), materialWrapper);
            List<WorkOrderMaterialListMaterialEntity> materialRecords = materialPage.getRecords();
            List<String> codes = materialRecords.stream().map(WorkOrderMaterialListMaterialEntity::getMaterialCode).distinct().collect(Collectors.toList());
            List<MaterialEntity> materialEntities = materialService.getMaterialsByCodes(codes);
            Map<String, MaterialEntity> codeMaterialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
            // 查询sku信息
            Set<Integer> skuIds = materialRecords.stream().map(WorkOrderMaterialListMaterialEntity::getSkuId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Integer, SkuEntity> skuMap = new HashMap<>();
            if (!CollectionUtils.isEmpty(skuIds)) {
                skuIds.add(Constants.SKU_ID_DEFAULT_VAL);
                List<SkuEntity> skuEntities = skuService.getSkuList(SkuDetailDTO.builder().skuIds(skuIds).build());
                skuMap = skuEntities.stream().collect(Collectors.toMap(SkuEntity::getSkuId, v -> v));
            }
            // 查找用料清单关联的bom
            List<Integer> bomRawMaterialIds = materialRecords.stream().map(WorkOrderMaterialListMaterialEntity::getBomRawMaterialId).filter(Objects::nonNull).collect(Collectors.toList());
            BomSelectDTO bomSelectDTO = BomSelectDTO.builder().state(String.valueOf(BomStateEnum.RELEASED.getCode())).isTemplate(false).bomRawMaterialIds(bomRawMaterialIds).build();
            Page<BomEntity> bomPage = bomService.list(bomSelectDTO);
            List<BomRawMaterialEntity> bomRawMaterialEntities = bomPage.getRecords().stream().flatMap(bomEntity -> bomEntity.getBomRawMaterialEntities().stream()).collect(Collectors.toList());
            Map<Integer, Double> lossrateMap = bomRawMaterialEntities.stream().filter(o -> Objects.nonNull(o.getLossRate()))
                    .collect(Collectors.toMap(BomRawMaterialEntity::getId, BomRawMaterialEntity::getLossRate));

            // 填充返回订单信息
            Map<Integer, SkuEntity> finalSkuMap = skuMap;
            List<WorkOrderMaterialListMaterialEntity> sortMaterialEntities = materialListMaterialService.sortMaterialEntities(materialRecords);

            // 查询台账
            List<String> materialCodes = sortMaterialEntities.stream().map(WorkOrderMaterialListMaterialEntity::getMaterialCode).collect(Collectors.toList());
            StockInventoryLedgerSelectDTO selectBuild = StockInventoryLedgerSelectDTO.builder()
                    .materialCodes(materialCodes)
                    .businessUnitCode(CollectionUtils.isEmpty(sortMaterialEntities) ? null : sortMaterialEntities.get(0).getBusinessUnitCode())
                    .build();
            List<StockInventoryLedgerEntity> inventoryLedgers = JacksonUtil.getResponseArray(stockInventoryLedgerInterface.listStockInventoryLedger(selectBuild), StockInventoryLedgerEntity.class);
            Map<String, List<StockInventoryLedgerEntity>> codeSkuIdLedgersMap = inventoryLedgers.stream().collect(Collectors.groupingBy(dto -> ColumnUtil.getMaterialSku(dto.getProductCode(), dto.getSkuId())));
            // 设置表单拓展字段名称
            Map<String, String> fieldRuleConfMap = formFieldRuleConfigService.getExtendFieldNameMap("workOrderMaterialList.list.material");

            // 批量查询物料的下推标识信息
            Map<Integer, List<PushDownIdentifierInfoDTO>> materialPushDownMap = batchGetPushDownIdentifierInfos(sortMaterialEntities);

            List<WorkOrderMaterialListEntity> resultSaleOrders = sortMaterialEntities.stream().map(relatedMaterialEntity -> {
                WorkOrderMaterialListEntity entity = new WorkOrderMaterialListEntity();
                BeanUtils.copyProperties(saleOrderIdEntityMap.get(relatedMaterialEntity.getMaterialListId()), entity);
                // 子物料对象
                com.yelink.dfscommon.entity.dfs.MaterialEntity materialEntity = JacksonUtil.convertObject(codeMaterialMap.get(relatedMaterialEntity.getMaterialCode()), com.yelink.dfscommon.entity.dfs.MaterialEntity.class);
                if (materialEntity != null) {
                    materialEntity.setSkuEntity(finalSkuMap.get(relatedMaterialEntity.getSkuId()));
                }
                relatedMaterialEntity.setSubTypeName(BomItemTypeEnum.getNameByCode(relatedMaterialEntity.getSubType()));
                relatedMaterialEntity.setMaterialFields(materialEntity);
                // 查询关联的bom物料行的损耗率
                relatedMaterialEntity.setLossRate(lossrateMap.getOrDefault(relatedMaterialEntity.getBomRawMaterialId(), 0.0));
                // 计算未领数量、累计计划数量、累计领用数量
                materialListMaterialService.calQuantity(relatedMaterialEntity);
                // 获取即时库存信息
                double stockQuantity = 0;
                List<StockInventoryLedgerEntity> ledgers = codeSkuIdLedgersMap.getOrDefault(ColumnUtil.getMaterialSku(relatedMaterialEntity.getMaterialCode(), relatedMaterialEntity.getSkuId()), new ArrayList<>());
                for (StockInventoryLedgerEntity ledger : ledgers) {
                    stockQuantity = MathUtil.add(stockQuantity, ledger.getInventoryImmediately());
                }
                relatedMaterialEntity.setStockQuantity(BigDecimal.valueOf(stockQuantity));
                // 设置拓展字段中文名
                setMaterialExtendFieldName(fieldRuleConfMap, relatedMaterialEntity);
                // 设置物料的下推标识信息
                relatedMaterialEntity.setPushDownIdentifierInfos(materialPushDownMap.getOrDefault(relatedMaterialEntity.getId(), new ArrayList<>()));
                entity.setRelatedMaterial(relatedMaterialEntity);
                // 主物料字段
                MaterialEntity mainMaterialEntity = mainMaterialMap.get(ColumnUtil.getMaterialSku(entity.getRelateMaterialCode(), entity.getRelateSkuId()));
                entity.setMaterialFields(JacksonUtil.convertObject(mainMaterialEntity, com.yelink.dfscommon.entity.dfs.MaterialEntity.class));
                return entity;
            }).collect(Collectors.toList());
            // 按创建时间倒排
            List<WorkOrderMaterialListEntity> entities = resultSaleOrders.stream().sorted(Comparator.comparing(WorkOrderMaterialListEntity::getCreateTime).reversed()).collect(Collectors.toList());
            MyPage<WorkOrderMaterialListEntity> myPage = new MyPage<>(current, size, materialPage.getTotal());
            myPage.setRecords(entities);
            page = myPage;
        }
        setNameForList(page.getRecords());
        return page;
    }

    private LambdaQueryWrapper<WorkOrderMaterialListMaterialEntity> materialConditionQuery(MaterialListSelectDTO selectDTO, Set<Integer> materialListId) {
        LambdaQueryWrapper<WorkOrderMaterialListMaterialEntity> materialWrapper = new LambdaQueryWrapper<>();
        materialWrapper.in(WorkOrderMaterialListMaterialEntity::getMaterialListId, materialListId)
                .in(!CollectionUtils.isEmpty(selectDTO.getRelatedMaterialIds()), WorkOrderMaterialListMaterialEntity::getId, selectDTO.getRelatedMaterialIds())
                .eq(StringUtils.isNotBlank(selectDTO.getBusinessUnitCode()), WorkOrderMaterialListMaterialEntity::getBusinessUnitCode, selectDTO.getBusinessUnitCode())
                .in(!CollectionUtils.isEmpty(selectDTO.getBusinessUnitCodeList()), WorkOrderMaterialListMaterialEntity::getBusinessUnitCode, selectDTO.getBusinessUnitCodeList())
                .like(StringUtils.isNotBlank(selectDTO.getBusinessUnitName()), WorkOrderMaterialListMaterialEntity::getBusinessUnitName, selectDTO.getBusinessUnitName())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldOne()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldOne, selectDTO.getMaterialListMaterialExtendFieldOne())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldTwo()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldTwo, selectDTO.getMaterialListMaterialExtendFieldTwo())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldThree()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldThree, selectDTO.getMaterialListMaterialExtendFieldThree())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldFour()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldFour, selectDTO.getMaterialListMaterialExtendFieldFour())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldFive()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldFive, selectDTO.getMaterialListMaterialExtendFieldFive())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldSix()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldSix, selectDTO.getMaterialListMaterialExtendFieldSix())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldSeven()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldSeven, selectDTO.getMaterialListMaterialExtendFieldSeven())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldEight()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldEight, selectDTO.getMaterialListMaterialExtendFieldEight())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldNine()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldNine, selectDTO.getMaterialListMaterialExtendFieldNine())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListMaterialExtendFieldTen()), WorkOrderMaterialListMaterialEntity::getMaterialListMaterialExtendFieldTen, selectDTO.getMaterialListMaterialExtendFieldTen())
                .orderByDesc(WorkOrderMaterialListMaterialEntity::getCreateTime)
                .orderByDesc(WorkOrderMaterialListMaterialEntity::getId);
        // 下推状态过滤,如果某个目标单据类型包含了所有三种下推状态的查询，如果是则不需要复杂的过滤逻辑
        if (!CollectionUtils.isEmpty(selectDTO.getPushDownQuery()) && !orderPushDownIdentifierService.hasCompleteStateQueryForAnyTargetType(selectDTO.getPushDownQuery())) {
            // 收集所有符合条件的物料行ID
            Set<Integer> allMatchedMaterialIds = new HashSet<>();
            boolean hasNoPushDownQuery = false;

            for (PushDownQueryDTO pushDownQuery : selectDTO.getPushDownQuery()) {
                if (pushDownQuery != null && pushDownQuery.hasPushDownQuery()) {
                    LambdaQueryWrapper<OrderPushDownIdentifierEntity> identifierWrapper = Wrappers.lambdaQuery();
                    identifierWrapper.eq(OrderPushDownIdentifierEntity::getOrderType, OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode())
                            .eq(StringUtils.isNotBlank(pushDownQuery.getPushDownState()), OrderPushDownIdentifierEntity::getState, pushDownQuery.getPushDownState())
                            .eq(StringUtils.isNotBlank(pushDownQuery.getTargetOrderType()), OrderPushDownIdentifierEntity::getTargetOrderType, pushDownQuery.getTargetOrderType());

                    if (pushDownQuery.isNoPushDownQuery()) {
                        hasNoPushDownQuery = true;
                        // 对于未下推状态，我们需要特殊处理，稍后统一处理
                    } else {
                        // 查询部分下推或已下推的工单用料清单：在下推标识表中且状态匹配的用料清单
                        List<OrderPushDownIdentifierEntity> identifiers = orderPushDownIdentifierService.list(identifierWrapper);
                        if (!CollectionUtils.isEmpty(identifiers)) {
                            Set<Integer> materialIds = identifiers.stream()
                                    .map(identifier -> Integer.valueOf(identifier.getOrderMaterialId()))
                                    .collect(Collectors.toSet());
                            allMatchedMaterialIds.addAll(materialIds);
                        }
                    }
                }
            }

            // 处理未下推状态的特殊逻辑
            if (hasNoPushDownQuery) {
                // 获取所有已下推的物料行ID（不考虑状态和目标类型）
                LambdaQueryWrapper<OrderPushDownIdentifierEntity> allPushedWrapper = Wrappers.lambdaQuery();
                allPushedWrapper.eq(OrderPushDownIdentifierEntity::getOrderType, OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode());
                List<OrderPushDownIdentifierEntity> allPushedIdentifiers = orderPushDownIdentifierService.list(allPushedWrapper);

                if (!CollectionUtils.isEmpty(allPushedIdentifiers)) {
                    Set<Integer> allPushedMaterialIds = allPushedIdentifiers.stream()
                            .map(identifier -> Integer.valueOf(identifier.getOrderMaterialId()))
                            .collect(Collectors.toSet());

                    if (!CollectionUtils.isEmpty(allMatchedMaterialIds)) {
                        // 如果同时有其他状态查询，则合并结果：未下推的物料行 + 其他状态匹配的物料行
                        materialWrapper.and(w -> w.notIn(WorkOrderMaterialListMaterialEntity::getId, allPushedMaterialIds)
                                .or()
                                .in(WorkOrderMaterialListMaterialEntity::getId, allMatchedMaterialIds));
                    } else {
                        // 只查询未下推的物料行
                        materialWrapper.notIn(WorkOrderMaterialListMaterialEntity::getId, allPushedMaterialIds);
                    }
                } else {
                    // 如果没有任何下推记录，所有物料行都是未下推状态
                    if (!CollectionUtils.isEmpty(allMatchedMaterialIds)) {
                        // 如果同时有其他状态查询，由于没有下推记录，只返回其他状态匹配的物料行（实际上会是空结果）
                        materialWrapper.in(WorkOrderMaterialListMaterialEntity::getId, allMatchedMaterialIds);
                    }
                    // 如果只查询未下推状态且没有下推记录，不需要额外过滤
                }
            } else if (!CollectionUtils.isEmpty(allMatchedMaterialIds)) {
                // 只有非未下推状态的查询
                materialWrapper.in(WorkOrderMaterialListMaterialEntity::getId, allMatchedMaterialIds);
            } else {
                // 没有匹配的物料行，返回空结果
                materialWrapper.isNull(WorkOrderMaterialListMaterialEntity::getId);
            }
        }
        return materialWrapper;
    }

    private LambdaQueryWrapper<WorkOrderMaterialListEntity> mainConditionQuery(MaterialListSelectDTO selectDTO) {
        LambdaQueryWrapper<WorkOrderMaterialListEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper
                // 用料清单单据号
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListCode()), WorkOrderMaterialListEntity::getMaterialListCode, selectDTO.getMaterialListCode())
                // 关联单据号
                .like(StringUtils.isNotBlank(selectDTO.getRelateNumber()), WorkOrderMaterialListEntity::getRelateNumber, selectDTO.getRelateNumber())
                // 创建时间
                .between(StringUtils.isNoneBlank(selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime()),
                        WorkOrderMaterialListEntity::getCreateTime, selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldOne()), WorkOrderMaterialListEntity::getMaterialListExtendFieldOne, selectDTO.getMaterialListExtendFieldOne())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldTwo()), WorkOrderMaterialListEntity::getMaterialListExtendFieldTwo, selectDTO.getMaterialListExtendFieldTwo())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldThree()), WorkOrderMaterialListEntity::getMaterialListExtendFieldThree, selectDTO.getMaterialListExtendFieldThree())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldFour()), WorkOrderMaterialListEntity::getMaterialListExtendFieldFour, selectDTO.getMaterialListExtendFieldFour())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldFive()), WorkOrderMaterialListEntity::getMaterialListExtendFieldFive, selectDTO.getMaterialListExtendFieldFive())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldSix()), WorkOrderMaterialListEntity::getMaterialListExtendFieldSix, selectDTO.getMaterialListExtendFieldSix())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldSeven()), WorkOrderMaterialListEntity::getMaterialListExtendFieldSeven, selectDTO.getMaterialListExtendFieldSeven())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldEight()), WorkOrderMaterialListEntity::getMaterialListExtendFieldEight, selectDTO.getMaterialListExtendFieldEight())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldNine()), WorkOrderMaterialListEntity::getMaterialListExtendFieldNine, selectDTO.getMaterialListExtendFieldNine())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialListExtendFieldTen()), WorkOrderMaterialListEntity::getMaterialListExtendFieldTen, selectDTO.getMaterialListExtendFieldTen())
        ;

        if (StringUtils.isNotBlank(selectDTO.getCreateName())) {
            List<String> usernames = userService.lambdaQuery().like(SysUserEntity::getNickname, selectDTO.getCreateName())
                    .list().stream()
                    .map(SysUserEntity::getUsername).collect(Collectors.toList());
            wrapper.in(WorkOrderMaterialListEntity::getCreateBy, usernames);
        }
        // 单据类型
        if (StringUtils.isNotEmpty(selectDTO.getOrderType())) {
            List<String> types = Arrays.stream(selectDTO.getOrderType().split(Constants.SEP)).collect(Collectors.toList());
            wrapper.in(WorkOrderMaterialListEntity::getOrderType, types);
        }
        // 业务类型
        if (StringUtils.isNotEmpty(selectDTO.getBusinessType())) {
            List<String> types = Arrays.stream(selectDTO.getBusinessType().split(Constants.SEP)).collect(Collectors.toList());
            wrapper.in(WorkOrderMaterialListEntity::getBusinessType, types);
        }
        if (StringUtils.isNotBlank(selectDTO.getStates())) {
            List<String> states = Arrays.stream(selectDTO.getStates().split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(WorkOrderMaterialListEntity::getState, states);
        }
        if (StringUtils.isNotBlank(selectDTO.getApprovalStatus())) {
            List<String> approvalStates = Arrays.stream(selectDTO.getApprovalStatus().split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(WorkOrderMaterialListEntity::getApprovalStatus, approvalStates);
        }
        return wrapper;
    }

    @Override
    public void setNameForList(List<WorkOrderMaterialListEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        // 显示中文名
        Set<String> usernameSet = records.stream().map(WorkOrderMaterialListEntity::getCreateBy).filter(Objects::nonNull).collect(Collectors.toSet());
        usernameSet.addAll(records.stream().map(WorkOrderMaterialListEntity::getUpdateBy).filter(Objects::nonNull).collect(Collectors.toSet()));
        usernameSet.addAll(records.stream().map(WorkOrderMaterialListEntity::getActualApprover).filter(Objects::nonNull).collect(Collectors.toSet()));
        usernameSet.addAll(records.stream().map(WorkOrderMaterialListEntity::getApprover).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(new ArrayList<>(usernameSet));
        // 设置表单拓展字段名称
        Map<String, String> fieldRuleConfMap = formFieldRuleConfigService.getExtendFieldNameMap("workOrderMaterialList.list.material");
        // 查询单据类型和业务类型
        List<BusinessTypeListVO> vos = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(CategoryTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode()).build());
        Map<String, String> businessTypeMap = vos.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getBusinessTypeName));
        Map<String, String> ordertTypeMap = vos.stream().flatMap(v -> v.getOrderTypeListVOList().stream()).collect(Collectors.toMap(BusinessTypeListVO.OrderTypeListVO::getOrderType, BusinessTypeListVO.OrderTypeListVO::getOrderTypeName));
        // 查询关联的BOM
        List<Integer> bomIds = records.stream().map(WorkOrderMaterialListEntity::getBomId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, BomVO> bomVOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(bomIds)) {
            BomSelectDTO build = BomSelectDTO.builder()
                    .bomIds(bomIds)
                    .build();
            Page<BomEntity> bomPage = bomService.list(build);
            List<BomVO> bomVOS = CollectionUtils.isEmpty(bomPage.getRecords()) ? new ArrayList<>() : JacksonUtil.convertArray(bomPage.getRecords(), BomVO.class);
            bomVOMap = bomVOS.stream().collect(Collectors.toMap(BomVO::getId, o -> o));
        }
        // 获取物料列表
        List<MaterialCodeAndSkuIdSelectDTO> codes = records.stream()
                .map(relatedMateriel -> MaterialCodeAndSkuIdSelectDTO.builder()
                        .materialCode(relatedMateriel.getRelateMaterialCode())
                        .skuId(relatedMateriel.getRelateSkuId()).build())
                .collect(Collectors.toList());
        Map<String, com.yelink.dfs.entity.product.MaterialEntity> codeMaterialMap = materialService.getMaterialEntity(codes);

        // 获取所有订单的物料列表
        List<Integer> materialListIds = records.stream().map(WorkOrderMaterialListEntity::getMaterialListId).collect(Collectors.toList());
        List<WorkOrderMaterialListMaterialEntity> allMaterialEntities = materialListMaterialService.lambdaQuery()
                .in(WorkOrderMaterialListMaterialEntity::getMaterialListId, materialListIds)
                .list();
        Map<Integer, List<WorkOrderMaterialListMaterialEntity>> listMaterialMap = allMaterialEntities.stream().collect(Collectors.groupingBy(WorkOrderMaterialListMaterialEntity::getMaterialListId));

        for (WorkOrderMaterialListEntity o : records) {
            o.setStateName(MaterialListStateEnum.getNameByCode(o.getState()));
            o.setRelateTypeName(MaterialListRelateOrderEnum.getNameByCode(o.getRelateType()));
            o.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(o.getApprovalStatus()));
            o.setCreateName(userNameNickMap.getOrDefault(o.getCreateBy(), o.getCreateBy()));
            o.setUpdateName(userNameNickMap.getOrDefault(o.getUpdateBy(), o.getUpdateBy()));
            o.setActualApproverName(userNameNickMap.getOrDefault(o.getActualApprover(), o.getActualApprover()));
            o.setApproverName(userNameNickMap.getOrDefault(o.getApprover(), o.getApprover()));
            // 设置拓展字段中文名
            setExtendFieldName(fieldRuleConfMap, o);
            // 展示单据类型名称
            o.setBusinessTypeName(businessTypeMap.get(o.getBusinessType()));
            o.setOrderTypeName(ordertTypeMap.get(o.getOrderType()));
            o.setBomVO(bomVOMap.get(o.getBomId()));
            MaterialEntity materialEntity = codeMaterialMap.get(ColumnUtil.getMaterialSku(o.getRelateMaterialCode(), o.getRelateSkuId()));
            o.setMaterialFields(JacksonUtil.convertObject(materialEntity, com.yelink.dfscommon.entity.dfs.MaterialEntity.class));
            // 获取领料状态（已领料、部分领料、未领）
            List<WorkOrderMaterialListMaterialEntity> materialEntities = listMaterialMap.getOrDefault(o.getMaterialListId(), new ArrayList<>());
            String takeOutStateName = getTakeOutState(materialEntities);
            o.setTakeOutState(takeOutStateName);
            //按物料查询时展开物料对应的仓库编码
            //查询物料对应的仓库信息用户下推调拨单校验
            if (o.getRelatedMaterial() != null) {
                ResponseData stockInventoryByCode = stockInventoryDetailInterface.getWarehouseCodesByCode(o.getRelatedMaterial().getMaterialCode());
                List<StockInventoryDetailEntity> warehouseCodes = JacksonUtil.getResponseArray(stockInventoryByCode, StockInventoryDetailEntity.class);
                o.setStockInventoryDetailEntities(warehouseCodes);
            }
        }
    }

    private void setExtendFieldName(Map<String, String> fieldRuleConfMap, WorkOrderMaterialListEntity entity) {
        entity.setMaterialListExtendFieldOneName(fieldRuleConfMap.getOrDefault("materialListExtendFieldOneName" + entity.getMaterialListExtendFieldOne(), entity.getMaterialListExtendFieldOne()));
        entity.setMaterialListExtendFieldTwoName(fieldRuleConfMap.getOrDefault("materialListExtendFieldTwoName" + entity.getMaterialListExtendFieldTwo(), entity.getMaterialListExtendFieldTwo()));
        entity.setMaterialListExtendFieldThreeName(fieldRuleConfMap.getOrDefault("materialListExtendFieldThreeName" + entity.getMaterialListExtendFieldThree(), entity.getMaterialListExtendFieldThree()));
        entity.setMaterialListExtendFieldFourName(fieldRuleConfMap.getOrDefault("materialListExtendFieldFourName" + entity.getMaterialListExtendFieldFour(), entity.getMaterialListExtendFieldFour()));
        entity.setMaterialListExtendFieldFiveName(fieldRuleConfMap.getOrDefault("materialListExtendFieldFiveName" + entity.getMaterialListExtendFieldFive(), entity.getMaterialListExtendFieldFive()));
        entity.setMaterialListExtendFieldSixName(fieldRuleConfMap.getOrDefault("materialListExtendFieldSixName" + entity.getMaterialListExtendFieldSix(), entity.getMaterialListExtendFieldSix()));
        entity.setMaterialListExtendFieldSevenName(fieldRuleConfMap.getOrDefault("materialListExtendFieldSevenName" + entity.getMaterialListExtendFieldSeven(), entity.getMaterialListExtendFieldSeven()));
        entity.setMaterialListExtendFieldEightName(fieldRuleConfMap.getOrDefault("materialListExtendFieldEightName" + entity.getMaterialListExtendFieldEight(), entity.getMaterialListExtendFieldEight()));
        entity.setMaterialListExtendFieldNineName(fieldRuleConfMap.getOrDefault("materialListExtendFieldNineName" + entity.getMaterialListExtendFieldNine(), entity.getMaterialListExtendFieldNine()));
        entity.setMaterialListExtendFieldTenName(fieldRuleConfMap.getOrDefault("materialListExtendFieldTenName" + entity.getMaterialListExtendFieldTen(), entity.getMaterialListExtendFieldTen()));
    }

    private void setMaterialExtendFieldName(Map<String, String> fieldRuleConfMap, WorkOrderMaterialListMaterialEntity entity) {
        entity.setMaterialListMaterialExtendFieldOneName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldOneName" + entity.getMaterialListMaterialExtendFieldOne(), entity.getMaterialListMaterialExtendFieldOne()));
        entity.setMaterialListMaterialExtendFieldTwoName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldTwoName" + entity.getMaterialListMaterialExtendFieldTwo(), entity.getMaterialListMaterialExtendFieldTwo()));
        entity.setMaterialListMaterialExtendFieldThreeName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldThreeName" + entity.getMaterialListMaterialExtendFieldThree(), entity.getMaterialListMaterialExtendFieldThree()));
        entity.setMaterialListMaterialExtendFieldFourName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldFourName" + entity.getMaterialListMaterialExtendFieldFour(), entity.getMaterialListMaterialExtendFieldFour()));
        entity.setMaterialListMaterialExtendFieldFiveName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldFiveName" + entity.getMaterialListMaterialExtendFieldFive(), entity.getMaterialListMaterialExtendFieldFive()));
        entity.setMaterialListMaterialExtendFieldSixName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldSixName" + entity.getMaterialListMaterialExtendFieldSix(), entity.getMaterialListMaterialExtendFieldSix()));
        entity.setMaterialListMaterialExtendFieldSevenName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldSevenName" + entity.getMaterialListMaterialExtendFieldSeven(), entity.getMaterialListMaterialExtendFieldSeven()));
        entity.setMaterialListMaterialExtendFieldEightName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldEightName" + entity.getMaterialListMaterialExtendFieldEight(), entity.getMaterialListMaterialExtendFieldEight()));
        entity.setMaterialListMaterialExtendFieldNineName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldNineName" + entity.getMaterialListMaterialExtendFieldNine(), entity.getMaterialListMaterialExtendFieldNine()));
        entity.setMaterialListMaterialExtendFieldTenName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldTenName" + entity.getMaterialListMaterialExtendFieldTen(), entity.getMaterialListMaterialExtendFieldTen()));
    }


    private void setMaterialForList(List<WorkOrderMaterialListEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Integer> materialListIds = list.stream().map(WorkOrderMaterialListEntity::getMaterialListId).collect(Collectors.toList());
        List<WorkOrderMaterialListMaterialEntity> listMaterialEntities = materialListMaterialService.lambdaQuery()
                .in(WorkOrderMaterialListMaterialEntity::getMaterialListId, materialListIds)
                .list();
        Map<Integer, List<WorkOrderMaterialListMaterialEntity>> listMaterialMap = listMaterialEntities.stream().collect(Collectors.groupingBy(WorkOrderMaterialListMaterialEntity::getMaterialListId));
        List<String> codes = listMaterialEntities.stream().map(WorkOrderMaterialListMaterialEntity::getMaterialCode).distinct().collect(Collectors.toList());
        // 获取物料列表
        List<MaterialEntity> materialEntities = materialService.getMaterialsByCodes(codes);
        Map<String, MaterialEntity> codeMaterialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        // 查询sku信息
        Set<Integer> skuIds = listMaterialEntities.stream().map(WorkOrderMaterialListMaterialEntity::getSkuId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, SkuEntity> skuMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(skuIds)) {
            skuIds.add(Constants.SKU_ID_DEFAULT_VAL);
            List<SkuEntity> skuEntities = skuService.getSkuList(SkuDetailDTO.builder().skuIds(skuIds).build());
            skuMap = skuEntities.stream().collect(Collectors.toMap(SkuEntity::getSkuId, v -> v));
        }

        // 填充返回订单信息
        Map<Integer, SkuEntity> finalSkuMap = skuMap;
        for (WorkOrderMaterialListEntity listEntity : list) {
            Integer materialListId = listEntity.getMaterialListId();
            if (!listMaterialMap.containsKey(materialListId)) {
                continue;
            }
            List<WorkOrderMaterialListMaterialEntity> materialListMaterialEntities = listMaterialMap.get(materialListId);
            for (WorkOrderMaterialListMaterialEntity materialEntity : materialListMaterialEntities) {
                ResponseData stockInventoryByCode = stockInventoryDetailInterface.getWarehouseCodesByCode(materialEntity.getMaterialCode());
                List<StockInventoryDetailEntity> warehouseCodes = JacksonUtil.getResponseArray(stockInventoryByCode, StockInventoryDetailEntity.class);
                materialEntity.setStockInventoryDetailEntities(warehouseCodes);
                //获取物料
                com.yelink.dfscommon.entity.dfs.MaterialEntity material = JacksonUtil.convertObject(codeMaterialMap.get(materialEntity.getMaterialCode()), com.yelink.dfscommon.entity.dfs.MaterialEntity.class);
                if (material != null) {
                    material.setSkuEntity(finalSkuMap.get(materialEntity.getSkuId()));
                    materialEntity.setMaterialFields(material);
                }
            }
            listEntity.setRelatedMaterialList(materialListMaterialEntities);
            // 获取领料状态（已领料、部分领料、未领）
            String takeOutStateName = getTakeOutState(materialListMaterialEntities);
            listEntity.setTakeOutState(takeOutStateName);
        }
    }

    @Override
    public void add(WorkOrderMaterialListEntity entity) {
        // 工单用料单编码生成逻辑调整
        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(entity.getNumberRuleId());

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getMaterialListCode())) {
                Map<String, String> numberMap = new HashMap<>();
                numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getMaterialListCode());
                ruleSeqBuilder.numberMap(numberMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, WorkOrderMaterialListEntity::getMaterialListCode);
            entity.setMaterialListCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getMaterialListCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            }
            // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
            // 注意：这里没有重复检查方法，可能需要根据业务需求添加
        }
        // 如果是手动输入的编码，仍需检查重复
        if (!StringUtils.isBlank(entity.getMaterialListCode()) && Objects.isNull(entity.getNumberRuleId())) {
            Long count = this.lambdaQuery().eq(WorkOrderMaterialListEntity::getMaterialListCode, entity.getMaterialListCode()).count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_MATERIAL_LIST_CODE_REPEAT);
            }
        }
        // 保存基础表
        Date date = new Date();
        entity.setCreateTime(date);
        entity.setUpdateTime(date);
        entity.setState(MaterialListStateEnum.CREATED.getCode());
        // 如果需要审批，则缺省为待审核状态
        if (Boolean.TRUE.equals(approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER_MATERIAL_LIST.getCode()))) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        entity.setRelateType(MaterialListRelateOrderEnum.WORK_ORDER.getCode());
        // 设置单位类型。如果单据类型未赋值，则需根据单据类型配置动态获取默认值，并且自动赋值关联的业务类型
        setOrderTypeAndBusinessType(entity);
        this.save(entity);
        // 合并相同物料，设置生产工单用料清单默认初始值并保存数据
        setMaterialListInitData(entity, date, true);
        // 推送新增生产工单用料清单的消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_ADD_MESSAGE);
        pushToTask(true, entity);
    }

    private void pushToTask(boolean register, WorkOrderMaterialListEntity o) {
        MaterialListStateEnum stateEnum = MaterialListStateEnum.getByCode(o.getState());
        TaskUpsertDTO task = TaskUpsertDTO.builder()
                .orderCategory(OrderCategoryEnum.WORK_ORDER_MATERIAL_LIST.getCode())
                .orderNumber(o.getMaterialListCode())
                .orderId(String.valueOf(o.getMaterialListId()))
                .upstreamOrderCategory(o.getRelateNumber() == null ? null : OrderCategoryEnum.WORK_ORDER.getCode())
                .upstreamOrderNumber(o.getRelateNumber())
                .taskProgress(progress(o.getRelatedMaterialList()))
                .userVO(TaskUserVO.builder()
                        .players(Arrays.asList(
                                TaskUserVO.UserVO.builder().username(o.getCreateBy()).build(),
                                TaskUserVO.UserVO.builder().username(o.getUpdateBy()).build(),
                                TaskUserVO.UserVO.builder().username(o.getApprover()).build(),
                                TaskUserVO.UserVO.builder().username(o.getActualApprover()).build()
                        ))
                        .directors(Collections.singletonList(
                                TaskUserVO.UserVO.builder().username(o.getCreateBy()).build()
                        ))
                        .build()
                )
                .materialCode(o.getRelateMaterialCode())
                .operator(Optional.ofNullable(o.getUpdateBy()).orElse(o.getCreateBy()))
                .rows(Optional.ofNullable(o.getRelatedMaterialList()).orElse(Collections.emptyList()).stream()
                        .filter(e -> e.getId() != null)
                        .map(e -> TaskUpsertRowDTO.builder()
                                .materialCode(e.getMaterialCode())
                                .materialLineId(e.getId().longValue())
                                .build()
                        )
                        .collect(Collectors.toList())
                )
                .build();
        if (stateEnum != null) {
            task.setOrderState(String.valueOf(stateEnum.getCode()));
            task.setOrderStateName(stateEnum.getName());
            switch (stateEnum) {
                case CREATED:
                case RELEASED:
                    task.setTaskState(TaskStateEnum.IN_PROGRESS.getCode());
                    break;
                case FINISHED:
                case CLOSED:
                case CANCELED:
                    task.setTaskState(TaskStateEnum.COMPLETE.getCode());
                    break;
            }
        }
        if (register) {
            taskRegister.upsertTask(task);
        } else {
            taskRegister.deleteTask(JacksonUtil.convertObject(task, TaskDeleteDTO.class));
        }
    }

    private double progress(List<WorkOrderMaterialListMaterialEntity> relatedMaterialList) {
        if (CollectionUtils.isEmpty(relatedMaterialList)) {
            return 0d;
        }
        BigDecimal totalReceiveQuantity = relatedMaterialList.stream().map(WorkOrderMaterialListMaterialEntity::getTotalReceiveQuantity).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        BigDecimal totalPlanQuantity = relatedMaterialList.stream().map(WorkOrderMaterialListMaterialEntity::getTotalPlanQuantity).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        if (totalPlanQuantity.equals(BigDecimal.ZERO)) {
            return 0d;
        }
        return NullableDouble.of(totalReceiveQuantity).div(totalPlanQuantity).scale(3).upper(1).cal(0);
    }

    /**
     * 设置单位类型。如果单据类型未赋值，则需根据单据类型配置动态获取默认值，并且自动赋值关联的业务类型
     */
    private void setOrderTypeAndBusinessType(WorkOrderMaterialListEntity entity) {
        if (StringUtils.isBlank(entity.getOrderType())) {
            OrderTypeInfoVO defaultOrderTypeVO = orderTypeConfigService.getDefaultOrderTypeCodeByCategoryCode(CategoryTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode());
            entity.setOrderType(defaultOrderTypeVO.getOrderType());
            entity.setBusinessType(defaultOrderTypeVO.getBusinessTypeCode());
        } else {
            entity.setOrderType(entity.getOrderType());
            OrderTypeInfoVO orderTypeInfoVO = orderTypeConfigService.getBusinessTypeByCategoryCodeAndOrderTypeCode(CategoryTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode(), entity.getOrderType());
            entity.setBusinessType(orderTypeInfoVO.getBusinessTypeCode());
        }
    }

    /**
     * 合并相同物料，设置生产工单用料清单默认初始值并保存数据
     */
    /*private void setMaterialListInitData(WorkOrderMaterialListEntity entity, Date date) {
        // 通过特征参数和物料编码去重，相同的进行合并处理，分子分母需要通分（比如 3/5 + 2/5 = 1/1）
        Map<String, List<WorkOrderMaterialListMaterialEntity>> map = entity.getRelatedMaterialList().stream()
                .collect(Collectors.groupingBy(o -> ColumnUtil.getMaterialSku(o.getMaterialCode(), o.getSkuId())));
        List<WorkOrderMaterialListMaterialEntity> distinctMaterialList = entity.getRelatedMaterialList().stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(o -> ColumnUtil.getMaterialSku(o.getMaterialCode(), o.getSkuId())))), ArrayList::new));

        for (WorkOrderMaterialListMaterialEntity listMaterialEntity : distinctMaterialList) {
            // 重新设置分子分母
            List<WorkOrderMaterialListMaterialEntity> listMaterialEntities = map.get(ColumnUtil.getMaterialSku(listMaterialEntity.getMaterialCode(), listMaterialEntity.getSkuId()));
            Rational add = new Rational();
            for (WorkOrderMaterialListMaterialEntity materialEntity : listMaterialEntities) {
                if (!ObjectUtils.isEmpty(materialEntity.getBomNumerator()) && !ObjectUtils.isEmpty(materialEntity.getBomDenominator())) {
                    Rational rational = new Rational(Math.round(materialEntity.getBomNumerator()), Math.round(materialEntity.getBomDenominator()));
                    add = add.add(rational);
                }
            }
            listMaterialEntity.setBomNumerator((double) add.getNumerator() == 0 ? null : (double) add.getNumerator());
            listMaterialEntity.setBomDenominator((double) add.getNumerator() == 0 ? null : (double) add.getDenominator());
            listMaterialEntity.setPlanQuantity(listMaterialEntities.stream().mapToDouble(WorkOrderMaterialListMaterialEntity::getPlanQuantity).sum());
            listMaterialEntity.setReferenceQuantity(listMaterialEntities.stream().filter(o -> o.getReferenceQuantity() != null).mapToDouble(WorkOrderMaterialListMaterialEntity::getReferenceQuantity).sum());
            // 设置初始值
            listMaterialEntity.setId(null);
            listMaterialEntity.setMaterialListId(entity.getMaterialListId());
            listMaterialEntity.setMaterialListCode(entity.getMaterialListCode());
            listMaterialEntity.setCreateTime(date);
        }
        materialListMaterialService.saveBatch(distinctMaterialList);
    }*/

    /**
     * 2.17生产工单用料清单子物料不合并
     *
     * @param entity
     * @param date
     */
    private void setMaterialListInitData(WorkOrderMaterialListEntity entity, Date date, boolean add) {
        List<WorkOrderMaterialListMaterialEntity> relatedMaterialList = entity.getRelatedMaterialList();
        for (WorkOrderMaterialListMaterialEntity listMaterialEntity : relatedMaterialList) {
            // 设置初始值
            if (add) {
                listMaterialEntity.setId(null);
            }
            listMaterialEntity.setMaterialListId(entity.getMaterialListId());
            listMaterialEntity.setMaterialListCode(entity.getMaterialListCode());
            if (add) {
                listMaterialEntity.setCreateTime(date);
            } else {
                listMaterialEntity.setCreateTime(null);
            }
            listMaterialEntity.setBomDenominator(Objects.isNull(listMaterialEntity.getBomDenominator()) ? BigDecimal.ONE : listMaterialEntity.getBomDenominator());
            listMaterialEntity.setBomNumerator(Objects.isNull(listMaterialEntity.getBomNumerator()) ? BigDecimal.ONE : listMaterialEntity.getBomNumerator());
            listMaterialEntity.setSubType(Objects.isNull(listMaterialEntity.getSubType()) ? BomItemTypeEnum.ORDINARY_PARTS.getCode() : listMaterialEntity.getSubType());
        }
        materialListMaterialService.saveOrUpdateBatch(relatedMaterialList);
    }

    @Override
    public void update(WorkOrderMaterialListEntity entity) {
        WorkOrderMaterialListEntity oldEntity = getById(entity.getMaterialListId());
        Date date = new Date();
        entity.setUpdateTime(date);
        // 更新关联物料表
        if (MaterialListStateEnum.CREATED.getCode() == entity.getState()) {
            // 删除所对应的关联物料信息
            //materialListMaterialService.lambdaUpdate().in(WorkOrderMaterialListMaterialEntity::getMaterialListId, entity.getMaterialListId()).remove();
            //查询数据库找出没有传的物料行并删除
            List<Integer> oldMaterialIds = materialListMaterialService.lambdaQuery()
                    .select(WorkOrderMaterialListMaterialEntity::getId)
                    .eq(WorkOrderMaterialListMaterialEntity::getMaterialListId, entity.getMaterialListId()).list()
                    .stream().map(WorkOrderMaterialListMaterialEntity::getId).toList();
            List<Integer> paramMaterialIds = entity.getRelatedMaterialList().stream().map(WorkOrderMaterialListMaterialEntity::getId).toList();
            List<Integer> list = oldMaterialIds.stream().filter(o -> !paramMaterialIds.contains(o)).toList();
            if (!CollectionUtils.isEmpty(list)) {
                materialListMaterialService.removeBatchByIds(list);
            }

            // 合并相同物料，设置生产工单用料清单默认初始值并保存数据
            setMaterialListInitData(entity, date, false);
        } else {
            // 如果订单状态不是创建状态，不能简单粗暴的先删除后新增, 因为可能存在引用该物料id的地方
            // 非创建状态, 不能直接删除、新增物料行, 直接更新即可
            batchUpdateMaterial(entity, entity.getRelatedMaterialList());

            // 只有在状态为生效态才处理
            if ((entity.getState()) == (MaterialListStateEnum.RELEASED.getCode())) {
                boolean finish = true;
                // 当满足所有物料的 累计领用数量 >= 计划数量 时, 用量清单变更为完成状态
                for (WorkOrderMaterialListMaterialEntity materialEntity : entity.getRelatedMaterialList()) {
                    if (materialEntity.getSubType().equals(BomItemTypeEnum.REPLACE_ITEM.getCode())) {
                        continue;
                    }
                    materialListMaterialService.calQuantity(materialEntity);
                    if (materialEntity.getTotalReceiveQuantity().compareTo(materialEntity.getTotalPlanQuantity()) < 0) {
                        finish = false;
                        break;
                    }
                }
                if (finish) {
                    entity.setState(MaterialListStateEnum.FINISHED.getCode());
                }
            }
        }
        // 设置单位类型
        setOrderTypeAndBusinessType(entity);
        this.updateById(entity);
        // 推送更新生产工单用料清单的消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_UPDATE_MESSAGE);
        pushToTask(true, entity);
        // 如果状态发生变更，需要发布状态变更消息
        if (!oldEntity.getState().equals(entity.getState())) {
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_STATE_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_STATUS_CHANGE_MESSAGE);
        }
        writeBackWorkOrder2WorkMaterialList.dealWriteBack(entity);
        // 取消态需要更新下推记录
        if (MaterialListStateEnum.CANCELED.getCode() == entity.getState()) {
            OrderPushDownRecordEntity build = OrderPushDownRecordEntity.builder()
                    .targetOrderType(CategoryTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode())
                    .targetOrderNumber(entity.getMaterialListCode())
                    .abnormalRemark("取消")
                    .build();
            orderPushDownRecordService.batchUpdateAbnormalRemarkRecord(Collections.singletonList(build));
        }
    }

    /**
     * 非创建状态更新生产工单用料清单物料
     */
    private void batchUpdateMaterial(WorkOrderMaterialListEntity entity, List<WorkOrderMaterialListMaterialEntity> materialListMaterialEntities) {
        // 分离有ID的物料（更新）和无ID的物料（新增）
        List<WorkOrderMaterialListMaterialEntity> updateMaterials = new ArrayList<>();
        List<WorkOrderMaterialListMaterialEntity> insertMaterials = new ArrayList<>();

        for (WorkOrderMaterialListMaterialEntity material : materialListMaterialEntities) {
            if (material.getId() != null) {
                updateMaterials.add(material);
            } else {
                insertMaterials.add(material);
            }
        }

        // 获取现有的所有物料
        List<WorkOrderMaterialListMaterialEntity> existingMaterials = materialListMaterialService.lambdaQuery()
                .eq(WorkOrderMaterialListMaterialEntity::getMaterialListId, entity.getMaterialListId())
                .list();

        // 获取要保留的物料ID（有ID的物料）
        List<Integer> retainIds = updateMaterials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getId)
                .filter(Objects::nonNull)
                .toList();

        // 删除不在保留列表中的现有物料
        List<Integer> deleteIds = existingMaterials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getId)
                .filter(id -> !retainIds.contains(id))
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(deleteIds)) {
            materialListMaterialService.removeByIds(deleteIds);
        }

        // 处理更新的物料
        for (WorkOrderMaterialListMaterialEntity material : updateMaterials) {
            material.setMaterialListId(entity.getMaterialListId());
            material.setMaterialListCode(entity.getMaterialListCode());
        }

        // 处理新增的物料
        Date currentTime = new Date();
        for (WorkOrderMaterialListMaterialEntity material : insertMaterials) {
            material.setId(null); // 确保ID为空，作为新增处理
            material.setMaterialListId(entity.getMaterialListId());
            material.setMaterialListCode(entity.getMaterialListCode());
            material.setCreateTime(currentTime);
            material.setSubType(BomItemTypeEnum.ORDINARY_PARTS.getCode());
        }

        // 合并所有要保存的物料
        List<WorkOrderMaterialListMaterialEntity> allMaterials = new ArrayList<>();
        allMaterials.addAll(updateMaterials);
        allMaterials.addAll(insertMaterials);

        if (!CollectionUtils.isEmpty(allMaterials)) {
            materialListMaterialService.saveOrUpdateBatch(allMaterials);
        }
    }

    /**
     * 智能合并子物料列表
     * 根据ID或物料编码+SKU ID匹配现有子物料，保留现有数据中未更新的字段
     *
     * @param existingMaterials 现有的子物料列表
     * @param newMaterials      新传入的子物料列表
     * @return 合并后的子物料列表
     */
    private List<WorkOrderMaterialListMaterialEntity> mergeRelatedMaterialList(
            List<WorkOrderMaterialListMaterialEntity> existingMaterials,
            List<WorkOrderMaterialListMaterialEntity> newMaterials) {

        if (CollectionUtils.isEmpty(newMaterials)) {
            return new ArrayList<>();
        }

        if (CollectionUtils.isEmpty(existingMaterials)) {
            return newMaterials;
        }

        // 构建现有物料的映射，优先使用ID，其次使用物料编码+SKU ID
        Map<String, WorkOrderMaterialListMaterialEntity> existingMaterialMap = new HashMap<>();
        for (WorkOrderMaterialListMaterialEntity existing : existingMaterials) {
            // 优先使用ID作为键
            if (existing.getId() != null) {
                existingMaterialMap.put("id_" + existing.getId(), existing);
            }
            // 同时使用物料编码+SKU ID作为键（用于没有ID的情况）
            String codeSkuKey = "code_" + existing.getMaterialCode() + "_" +
                    (existing.getSkuId() != null ? existing.getSkuId() : 0);
            existingMaterialMap.put(codeSkuKey, existing);
        }

        // 合并新物料列表
        List<WorkOrderMaterialListMaterialEntity> mergedMaterials = new ArrayList<>();
        for (WorkOrderMaterialListMaterialEntity newMaterial : newMaterials) {
            WorkOrderMaterialListMaterialEntity existingMaterial = null;

            // 首先尝试通过ID匹配
            if (newMaterial.getId() != null) {
                existingMaterial = existingMaterialMap.get("id_" + newMaterial.getId());
            }

            // 如果通过ID没有找到，尝试通过物料编码+SKU ID匹配
            if (existingMaterial == null) {
                String codeSkuKey = "code_" + newMaterial.getMaterialCode() + "_" +
                        (newMaterial.getSkuId() != null ? newMaterial.getSkuId() : 0);
                existingMaterial = existingMaterialMap.get(codeSkuKey);
            }

            // 如果找到匹配的现有物料，合并数据
            if (existingMaterial != null) {
                // 使用FieldUtil.copyValueTo将现有数据填充到新对象中，保留未更新的字段
                FieldUtil.copyValueTo(existingMaterial, newMaterial);
            }

            mergedMaterials.add(newMaterial);
        }

        return mergedMaterials;
    }

    /**
     * 批量查询并填充用料清单的子物料数据
     *
     * @param materialLists 用料清单列表
     */
    private void populateRelatedMaterialList(List<WorkOrderMaterialListEntity> materialLists) {
        if (CollectionUtils.isEmpty(materialLists)) {
            return;
        }

        // 收集所有用料清单ID
        List<Integer> materialListIds = materialLists.stream()
                .map(WorkOrderMaterialListEntity::getMaterialListId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(materialListIds)) {
            return;
        }

        // 批量查询所有子物料
        List<WorkOrderMaterialListMaterialEntity> allMaterials = materialListMaterialService.lambdaQuery()
                .in(WorkOrderMaterialListMaterialEntity::getMaterialListId, materialListIds)
                .list();

        // 按用料清单ID分组
        Map<Integer, List<WorkOrderMaterialListMaterialEntity>> materialsByListId = allMaterials.stream()
                .collect(Collectors.groupingBy(WorkOrderMaterialListMaterialEntity::getMaterialListId));

        // 为每个用料清单设置子物料列表
        for (WorkOrderMaterialListEntity entity : materialLists) {
            List<WorkOrderMaterialListMaterialEntity> materials = materialsByListId.getOrDefault(entity.getMaterialListId(), new ArrayList<>());
            entity.setRelatedMaterialList(materials);
        }
    }


    @Override
    public WorkOrderMaterialListEntity delete(Integer materialListId) {
        WorkOrderMaterialListEntity byId = this.getById(materialListId);
        if (Objects.isNull(byId)) {
            return null;
        }
        this.removeById(materialListId);
        // 删除单据下推记录
        pushDownRecordService.deleteRecord(PushDownRecordDeleteDTO.builder()
                .targetOrderType(OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode())
                .targetOrderNumber(byId.getMaterialListCode())
                .build());
        // 删除关联表
        LambdaQueryWrapper<WorkOrderMaterialListMaterialEntity> rm = new LambdaQueryWrapper<>();
        rm.in(WorkOrderMaterialListMaterialEntity::getMaterialListId, materialListId);
        materialListMaterialService.remove(rm);
        // 推送更新生产工单用料清单的消息
        messagePushToKafkaService.pushNewMessage(byId, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_DELETE_MESSAGE);
        pushToTask(false, byId);
        return byId;
    }

    @Override
    public WorkOrderMaterialListEntity detail(Integer materialListId) {
        WorkOrderMaterialListEntity entity = this.getById(materialListId);
        entity.setStateName(MaterialListStateEnum.getNameByCode(entity.getState()));
        entity.setRelateTypeName(MaterialListRelateOrderEnum.getNameByCode(entity.getRelateType()));
        entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
        List<String> userNames = Stream.of(entity.getCreateBy(), entity.getUpdateBy()).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());

        Map<String, String> nickNameMap = userService.getUserNameNickMap(userNames);
        nickNameMap = nickNameMap == null ? new HashMap<>() : nickNameMap;
        entity.setCreateName(nickNameMap.get(entity.getCreateBy()));
        entity.setUpdateName(nickNameMap.get(entity.getUpdateBy()));
        MaterialEntity codeAndSkuId = materialService.getEntityByCodeAndSkuId(entity.getRelateMaterialCode(), entity.getRelateSkuId());
        com.yelink.dfscommon.entity.dfs.MaterialEntity materialEntity1 = new com.yelink.dfscommon.entity.dfs.MaterialEntity();
        BeanUtils.copyProperties(codeAndSkuId, materialEntity1);
        entity.setMaterialFields(materialEntity1);
        // 获取关联工单的工艺工序
        String craftProcedureId = workOrderProcedureRelationService.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, entity.getRelateNumber())
                .list().stream()
                .map(WorkOrderProcedureRelationEntity::getCraftProcedureId).map(String::valueOf).collect(Collectors.joining(Constants.SEP));
        entity.setCraftProcedureId(craftProcedureId);

        List<WorkOrderMaterialListMaterialEntity> materialEntities = materialListMaterialService.listMaterialListMaterials(materialListId);
        entity.setRelatedMaterialList(materialEntities);

        // 获取领料状态（已领料、部分领料、未领）
        String takeOutStateName = getTakeOutState(materialEntities);
        entity.setTakeOutState(takeOutStateName);
        // 展示单据类型名称
        OrderTypeConfigEntity businessTypeEntity = orderTypeConfigService.lambdaQuery().eq(OrderTypeConfigEntity::getCode, entity.getBusinessType()).one();
        entity.setBusinessTypeName(businessTypeEntity.getName());
        OrderTypeItemEntity orderTypeEntity = orderTypeItemService.lambdaQuery()
                .eq(OrderTypeItemEntity::getBusinessTypeCode, businessTypeEntity.getCode())
                .eq(OrderTypeItemEntity::getCode, entity.getOrderType())
                .one();
        entity.setOrderTypeName(orderTypeEntity.getName());
        // 查询bom版本以及对应的修订次数
        if (Objects.nonNull(entity.getBomId())) {
            BomEntity bomEntity = bomService.selectById(entity.getBomId());
            BomVO bomVO = JacksonUtil.convertObject(bomEntity, BomVO.class);
            entity.setBomVO(bomVO);
        }

        return entity;
    }

    /**
     * 获取领料清单
     */
    private String getTakeOutState(List<WorkOrderMaterialListMaterialEntity> materialEntities) {
        int size = materialEntities.size();
        int eligibleSize = 0;
        for (WorkOrderMaterialListMaterialEntity materialEntity : materialEntities) {
            if (materialEntity.getActualQuantity().compareTo(materialEntity.getPlanQuantity()) >= 0) {
                eligibleSize++;
            }
        }
        if (size == eligibleSize) {
            return MaterialListTakeOutStateEnum.PICKED_MATERIALS.getName();
        } else if (eligibleSize > 0) {
            return MaterialListTakeOutStateEnum.PARTIAL_PICKED_MATERIALS.getName();
        } else {
            return MaterialListTakeOutStateEnum.UNPICKED_MATERIALS.getName();
        }
    }

    @Override
    public Boolean examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer materialListId, String username) {
        WorkOrderMaterialListEntity materialListEntity = this.getById(materialListId);
        if (materialListEntity == null) {
            throw new ResponseException(RespCodeEnum.ORDER_NOT_EXIST);
        }

        Integer preApprovalStatus = materialListEntity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = materialListEntity.getState().equals(MaterialListStateEnum.CREATED.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        //待审批 -》生效
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        //待审批 -》驳回
        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            Date now = new Date();
            LambdaUpdateWrapper<WorkOrderMaterialListEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(WorkOrderMaterialListEntity::getMaterialListId, materialListId)
                    .set(WorkOrderMaterialListEntity::getApprovalStatus, approvalStatus)
                    .set(WorkOrderMaterialListEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(WorkOrderMaterialListEntity::getApprover, username)
                    .set(WorkOrderMaterialListEntity::getActualApprover, username)
                    .set(WorkOrderMaterialListEntity::getApprovalTime, now)
                    .set(WorkOrderMaterialListEntity::getUpdateBy, username)
                    .set(WorkOrderMaterialListEntity::getUpdateTime, now);
            if (toApproved) {
                uw.set(WorkOrderMaterialListEntity::getState, MaterialListStateEnum.RELEASED.getCode());
                this.update(uw);
            } else {
                this.update(uw);
            }
            setMaterialForList(Collections.singletonList(materialListEntity));
            messagePushToKafkaService.pushNewMessage(materialListEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_UPDATE_MESSAGE);
            pushToTask(true, materialListEntity);
        }
        return true;
    }

    @Override
    public Boolean approveBatch(ApproveBatchDTO dto) {
        List<WorkOrderMaterialListEntity> entities = this.listByIds(dto.getIds());
//        List<String> approvers = entities.stream().map(WorkOrderMaterialListEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<WorkOrderMaterialListEntity> list = entities.stream().filter(o -> MaterialListStateEnum.CREATED.getCode() == o.getState())
                .peek(o -> {
                    if (o.getApprovalStatus() == null) {
                        o.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                    }
                })
                .filter(o -> o.getApprovalStatus().equals(ApprovalStatusEnum.TO_BE_APPROVAL.getCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return true;
        }
        Date date = new Date();
        Integer approvalStatus = dto.getApprovalStatus();
        setMaterialForList(list);
        for (WorkOrderMaterialListEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setState(MaterialListStateEnum.RELEASED.getCode());
            }
        }
        this.updateBatchById(list);
        for (WorkOrderMaterialListEntity entity : list) {
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_UPDATE_MESSAGE);
            pushToTask(true, entity);
        }
        return true;
    }

    @Override
    public void addReleasedOrder(WorkOrderMaterialListEntity entity) {
        // 判断是否需要审批
        if (Boolean.TRUE.equals(approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER_MATERIAL_LIST.getCode()))) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        add(entity);
        entity.setState(MaterialListStateEnum.RELEASED.getCode());
        update(entity);
    }

    @Override
    public List<WorkOrderMaterialListEntity> listMaterialListsByOrderNumber(String workOrderNumber) {
        List<WorkOrderMaterialListEntity> list = this.lambdaQuery()
                .eq(WorkOrderMaterialListEntity::getRelateType, MaterialListRelateOrderEnum.WORK_ORDER.getCode())
                .eq(WorkOrderMaterialListEntity::getRelateNumber, workOrderNumber)
                .list();

        if (CollectionUtils.isEmpty(list)) {
            return list;
        }

        // 批量查询所有用料清单的物料行
        List<Integer> materialListIds = list.stream()
                .map(WorkOrderMaterialListEntity::getMaterialListId)
                .collect(Collectors.toList());

        List<WorkOrderMaterialListMaterialEntity> allMaterials = materialListMaterialService.lambdaQuery()
                .in(WorkOrderMaterialListMaterialEntity::getMaterialListId, materialListIds)
                .list();

        // 按materialListId分组
        Map<Integer, List<WorkOrderMaterialListMaterialEntity>> materialsByListId = allMaterials.stream()
                .collect(Collectors.groupingBy(WorkOrderMaterialListMaterialEntity::getMaterialListId));

        // 为每个用料清单设置物料行
        for (WorkOrderMaterialListEntity entity : list) {
            entity.setStateName(MaterialListStateEnum.getNameByCode(entity.getState()));
            entity.setRelateTypeName(MaterialListRelateOrderEnum.getNameByCode(entity.getRelateType()));

            List<WorkOrderMaterialListMaterialEntity> materials = materialsByListId.getOrDefault(entity.getMaterialListId(), new ArrayList<>());
            // 对物料行进行完整的处理（包括排序、BOM信息、库存信息等）
            if (!CollectionUtils.isEmpty(materials)) {
                entity.setRelatedMaterialList(materialListMaterialService.processAndSortMaterials(materials));
            } else {
                entity.setRelatedMaterialList(new ArrayList<>());
            }
        }
        return list;
    }

    @Override
    public List<MaterialListDTO> getRecommendQuantity(List<MaterialListDTO> dtos) {
        return JacksonUtil.getResponseArray(stockInventoryDetailInterface.getRecommendQuantityByMaterialList(dtos), MaterialListDTO.class);
    }

    @Override
    public BomEntity getBomWithStockByOrder(String workOrderNumber) {
        //查询物料
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrderEntity == null) {
            return null;
        }
        String craftProcedureIds = workOrderProcedureRelationService.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .list().stream()
                .map(o -> String.valueOf(o.getProcedureId())).collect(Collectors.joining(Constants.SEP));
        // 获取BOM
        BomEntity bomEntity = getMaterialListByCraftProcedure(CraftProcedureMaterialListDTO.builder()
                .materialCode(workOrderEntity.getMaterialCode())
                .skuId(workOrderEntity.getSkuId())
                .craftProcedureId(craftProcedureIds)
                .build());
        if (bomEntity == null) {
            List<BomEntity> bomEntities = getBomEntities(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId(), workOrderEntity.getBusinessType());
            return bomEntities.stream().sorted(Comparator.comparing(BomEntity::getCreateTime).reversed()).findFirst().orElse(null);
        }
        //领料
        ResponseData stockData = stockInAndOutInterface.getStockCountByRelateOrder(workOrderNumber, StockInputOrOutputTypeEnum.OUTPUT_WORK_ORDER_TAKE_OUT.getTypeCode());
        Map<String, BigDecimal> takeOutMap = JacksonUtil.getResponseObject(stockData, new TypeReference<Map<String, BigDecimal>>() {
        });
        //补料
        ResponseData supplementData = stockInAndOutInterface.getStockCountByRelateOrder(workOrderNumber, StockInputOrOutputTypeEnum.OUTPUT_WORK_ORDER_SUPPLEMENT.getTypeCode());
        Map<String, BigDecimal> supplementMap = JacksonUtil.getResponseObject(supplementData, new TypeReference<Map<String, BigDecimal>>() {
        });
        //退料
        ResponseData returnData = stockInAndOutInterface.getReturnCountByRelateOrder(workOrderNumber);
        Map<String, BigDecimal> returnMap = JacksonUtil.getResponseObject(returnData, new TypeReference<Map<String, BigDecimal>>() {
        });
        takeOutMap = takeOutMap == null ? new HashMap<>() : takeOutMap;
        supplementMap = supplementMap == null ? new HashMap<>() : supplementMap;
        returnMap = returnMap == null ? new HashMap<>() : returnMap;
        for (BomRawMaterialEntity materialEntity : bomEntity.getBomRawMaterialEntities()) {
            String code = materialEntity.getCode();
            Double takeOut = takeOutMap.containsKey(code) ? takeOutMap.get(code).doubleValue() : 0;
            Double supplement = supplementMap.containsKey(code) ? supplementMap.get(code).doubleValue() : 0;
            double returnCount = returnMap.containsKey(code) ? returnMap.get(code).doubleValue() : 0;
            materialEntity.setActualNum(takeOut + supplement - returnCount);
            materialEntity.setTakeOutQuantity(takeOut + supplement);
            materialEntity.setReturnQuantity(returnCount);
        }
        return bomEntity;
    }

    @Override
    public void updateQuantity(MaterialListQuantityParam param) {
        materialListMaterialService.lambdaUpdate().eq(WorkOrderMaterialListMaterialEntity::getId, param.getMaterialListMaterialId())
                .set(Objects.nonNull(param.getActualQuantity()), WorkOrderMaterialListMaterialEntity::getActualQuantity, param.getActualQuantity())
                .set(Objects.nonNull(param.getReturnQuantity()), WorkOrderMaterialListMaterialEntity::getReturnQuantity, param.getReturnQuantity())
//                .set(Objects.nonNull(param.getPushDownQuantity()), WorkOrderMaterialListMaterialEntity::getPushDownQuantity, param.getPushDownQuantity())
                .set(Objects.nonNull(param.getTotalMaterialIssued()), WorkOrderMaterialListMaterialEntity::getTotalMaterialIssued, param.getTotalMaterialIssued())
                .update();
        // 发送kafka
        WorkOrderMaterialListMaterialEntity material = materialListMaterialService.getById(param.getMaterialListMaterialId());
        WorkOrderMaterialListEntity detail = detail(material.getMaterialListId());
        messagePushToKafkaService.pushNewMessage(detail, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_UPDATE_MESSAGE);
        pushToTask(true, detail);
    }

    /**
     * 根据itemId和物料信息获取用料清单
     */
    @Override
    public List<BomEntity> getMaterialListByCraftProcedureWithConfig(CraftProcedureMaterialListDTO dto, Integer itemId) {
        // 如果没有传itemId，使用原有的默认逻辑：
        // 1、该工艺工序存在工序用料，如果不存在走2逻辑，存在则取工序用料
        // 2、获取工单物料的一级BOM
        if (itemId == null) {
            BomEntity bomEntity = getMaterialListByCraftProcedure(dto);
            if (Objects.isNull(bomEntity)) {
                return getBomEntities(dto.getMaterialCode(), dto.getSkuId(), dto.getBusinessType());
            }
            return Collections.singletonList(bomEntity);
        }

        // 根据itemId获取配置项
        ActualPushDownConfigDTO pushDownConfig = orderPushDownConfigService.getPushDownConfig(itemId);
        // 根据配置项中的materialChoose字段判断使用BOM物料还是工序用料
        if (WorkOrderMaterialListMaterialChooseEnum.WORK_ORDER_MATERIAL_BOM.getCode().equals(pushDownConfig.getMaterialChoose())) {
            // 使用BOM物料
            return getBomEntities(dto.getMaterialCode(), dto.getSkuId(), dto.getBusinessType());
        } else if (WorkOrderMaterialListMaterialChooseEnum.PROCEDURE_MATERIAL_USED.getCode().equals(pushDownConfig.getMaterialChoose())) {
            // 使用工序用料
            return Collections.singletonList(getMaterialListByCraftProcedure(dto));
        }
        return new ArrayList<>();
    }

    /**
     * 获取工序用料
     */
    @Override
    public BomEntity getMaterialListByCraftProcedure(CraftProcedureMaterialListDTO dto) {
        if (StringUtils.isBlank(dto.getCraftProcedureId())) {
            return null;
        }
        List<Integer> craftProcedureIds = Stream.of(dto.getCraftProcedureId().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        BomEntity bomEntity = BomEntity.builder()
                .code(dto.getMaterialCode())
                .skuId(dto.getSkuId())
                .materialFields(materialService.getMaterialEntityByCode(dto.getMaterialCode()))
                .build();
        List<BomRawMaterialEntity> procedureMaterials = new ArrayList<>();
        // 获取各个工序的物料,如果都不存在工序用料，则取其中一个BOM物料返回，不需要累加
        for (Integer craftProcedureId : craftProcedureIds) {
            // 获取工序用料
            List<ProcedureMaterialUsedEntity> procedureMaterialUsedEntities = procedureMaterialUsedService.lambdaQuery()
                    .eq(ProcedureMaterialUsedEntity::getProcedureId, craftProcedureId).list();
            if (!CollectionUtils.isEmpty(procedureMaterialUsedEntities)) {
                List<BomRawMaterialEntity> bomRawMaterialEntities = procedureMaterialUsedEntities.stream()
                        .map(o -> BomRawMaterialEntity.builder()
                                .code(o.getMaterialCode())
                                .bomType(String.valueOf(BomItemTypeEnum.ORDINARY_PARTS.getCode()))
                                .bomTypeName(BomItemTypeEnum.ORDINARY_PARTS.getName())
                                .num(BigDecimal.valueOf(o.getNumber()))
                                .number(BigDecimal.ONE)
                                .fixedDamage(0.0)
                                .lossRate(0.0)
                                .materialFields(materialService.getMaterialEntityByCode(o.getMaterialCode()))
                                .build()).collect(Collectors.toList());
                procedureMaterials.addAll(bomRawMaterialEntities);
            }
        }
        if (CollectionUtils.isEmpty(procedureMaterials)) {
            return null;
        }
        // 相同物料要合并，分子分母需要通分
        Map<String, List<BomRawMaterialEntity>> map = procedureMaterials.stream()
                .collect(Collectors.groupingBy(o -> ColumnUtil.getMaterialSku(o.getCode(), o.getSkuId())));
        ArrayList<BomRawMaterialEntity> mergedMaterials = procedureMaterials.stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(o -> ColumnUtil.getMaterialSku(o.getCode(), o.getSkuId())))), ArrayList::new));
        List<MaterialEntity> materialFields = materialService.listSimpleMaterialByCodesAndSkuIds(procedureMaterials.stream().map(e ->
                MaterialCodeAndSkuIdSelectDTO.builder()
                        .materialCode(e.getCode())
                        .skuId(e.getSkuId())
                        .build()
        ).collect(Collectors.toList()));
        Map<String, MaterialEntity> materialSkuMap = materialFields.stream()
                .collect(Collectors.toMap(e -> ColumnUtil.getMaterialSku(e.getCode(), e.getSkuEntity()), Function.identity(), (v1, v2) -> v2));
        for (BomRawMaterialEntity bomRawMaterialEntity : mergedMaterials) {
            // 重新设置分子分母
            List<BomRawMaterialEntity> bomRawMaterialEntities = map.get(ColumnUtil.getMaterialSku(bomRawMaterialEntity.getCode(), bomRawMaterialEntity.getSkuId()));
            Rational add = new Rational();
            for (BomRawMaterialEntity materialEntity : bomRawMaterialEntities) {
                if (!ObjectUtils.isEmpty(materialEntity.getNum()) && !ObjectUtils.isEmpty(materialEntity.getNumber())) {
                    Rational rational = new Rational((double) Math.round(materialEntity.getNum().doubleValue()), (double) Math.round(materialEntity.getNumber().doubleValue()));
                    add = add.add(rational);
                }
            }
            bomRawMaterialEntity.setId(null);
            bomRawMaterialEntity.setNum(BigDecimal.valueOf(add.getNumerator() == 0 ? 0 : add.getNumerator()));
            bomRawMaterialEntity.setNumber(BigDecimal.valueOf(add.getDenominator() == 0 ? 1 : add.getDenominator()));
            bomRawMaterialEntity.setMaterialFields(materialSkuMap.get(ColumnUtil.getMaterialSku(bomRawMaterialEntity.getCode(), bomRawMaterialEntity.getSkuId())));
        }
        bomEntity.setBomRawMaterialEntities(mergedMaterials);
        return bomEntity;
    }

    @Override
    public List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO> getBomPushMaterialList(AbstractPushDTO pushDown) {
        List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO> retAllList = new ArrayList<>();
        // 获取下推规则详情
        ActualPushDownConfigDTO pushDownConfig = pushDownConfigService.getPushDownConfig(pushDown.getItemId());
        // 获取物料行id
        List<SourceOrderPushDownMaterialListVO> sourcePushDownMaterialList = pushDown.getSourcePushDownMaterialList();
        // 获取生产工单对象
        List<String> workOrderNumbers = sourcePushDownMaterialList.stream().map(SourceOrderPushDownMaterialListVO::getSourceOrderNumber).collect(Collectors.toList());
        Map<String, WorkOrderEntity> workOrderEntityMap = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, v -> v));

        for (SourceOrderPushDownMaterialListVO materialListVO : sourcePushDownMaterialList) {
            BomEntity bomEntity = null;
            CraftProcedureMaterialListDTO dto = CraftProcedureMaterialListDTO.builder()
                    .materialCode(materialListVO.getMaterialCode())
                    .skuId(materialListVO.getSkuId())
                    .build();
            BomVO bomVO = materialListVO.getBomVO();
            // 根据下推配置判断获取工单物料BOM还是工序用料
            if (pushDownConfig.getMaterialChoose().equals(WorkOrderMaterialListMaterialChooseEnum.WORK_ORDER_MATERIAL_BOM.getCode())) {
                // 新版本改成由前端传入（版本3.21.3）
                if (Objects.nonNull(bomVO) && Objects.nonNull(bomVO.getId())) {
                    // 获取最大修订次数
                    Integer latestVersionRevision = versionChangeRecordService.getLatestVersionRevision(VersionChangeRecordSelectDTO
                            .builder()
                            .relateType(VersionModelIdEnum.BOM)
                            .relateId(bomVO.getId()).build());
                    bomVO.setBomVersionRevision(latestVersionRevision);
                    // 第一级BOM
                    List<BomRawMaterialEntity> bomRawMaterialEntities = bomRawMaterialService.getListByBomId(bomVO.getId());
                    // 批量查询物料信息
                    List<String> codes = bomRawMaterialEntities.stream().map(BomRawMaterialEntity::getCode).collect(Collectors.toList());
                    Map<String, MaterialEntity> materialEntityMap = materialService.lambdaQuery()
                            .in(MaterialEntity::getCode, codes).list().stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
                    // 批量查询SKU信息
                    for (BomRawMaterialEntity bomRawMaterialEntity : bomRawMaterialEntities) {
                        // 设置物料字段
                        MaterialEntity materialEntity = JacksonUtil.convertObject(materialEntityMap.get(bomRawMaterialEntity.getCode()), MaterialEntity.class);
                        bomRawMaterialEntity.setMaterialFields(materialEntity);
                    }
                    List<BomRawMaterialEntity> newList = new ArrayList<>(bomRawMaterialEntities);
                    // 如果是多级BOM，则需要继续获取BOM
                    if (pushDownConfig.getBomSplitType().equals(BomSplitTypeEnum.MULTI_LEVEL_BOM_NOT_FILTER.getTypeCode())) {
                        WorkOrderEntity workOrderEntity = workOrderEntityMap.get(materialListVO.getSourceOrderNumber());
                        // 试产工单查询子BOM时，需要是最新试产/量产的BOM,非试产工单查询最新量产的BOM
                        for (BomRawMaterialEntity bomRawMaterialEntity : bomRawMaterialEntities) {
                            getLevelBomRawMaterial(bomRawMaterialEntity, workOrderEntity, newList);
                        }
                    }
                    bomEntity = BomEntity.builder()
                            .code(dto.getMaterialCode())
                            .skuId(dto.getSkuId())
                            .bomRawMaterialEntities(newList)
                            .build();
                }
            } else {
                // 获取工序用料
                String craftProcedureIds = workOrderProcedureRelationService.lambdaQuery()
                        .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, materialListVO.getSourceOrderNumber())
                        .list().stream().map(o -> String.valueOf(o.getCraftProcedureId())).collect(Collectors.joining(Constants.SEP));
                dto.setCraftProcedureId(craftProcedureIds);
                bomEntity = getMaterialListByCraftProcedure(dto);
            }
            if (Objects.isNull(bomEntity) || CollectionUtils.isEmpty(bomEntity.getBomRawMaterialEntities())) {
                throw new ResponseException(RespCodeEnum.NOT_PUSH_DOWN_WORK_ORDER_MATERIAL_LIST_BECAUSE_HAS_NO_DATA.fmtDes(materialListVO.getSourceOrderNumber()));
            }
            // 如果存在字段映射关系，需将上游单据的值赋值到对应下游单据的值进去
            List<FieldMappingEntity> fieldMappings = fieldMappingService.getFieldMappingList(FieldMappingSelectDTO.builder()
                    .upstreamOrderType(OrderCategoryEnum.WORK_ORDER.getCode())
                    .downstreamOrderType(OrderCategoryEnum.WORK_ORDER_MATERIAL_LIST.getCode())
                    .build());
            MaterialLossRateConfDTO config = businessConfigService.getValueDto(FullPathCodeDTO.builder().fullPathCode(ConfigConstant.MATERIAL_LOSS_RATE_CONF).build(), MaterialLossRateConfDTO.class);
            List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO> retList = new ArrayList<>();
            for (BomRawMaterialEntity bomRawMaterialEntity : bomEntity.getBomRawMaterialEntities()) {
                MaterialEntity materialEntity = bomRawMaterialEntity.getMaterialFields();
                // 过滤物料分类
                if (pushDownConfigService.isNeedFilter(pushDownConfig, materialEntity)) {
                    continue;
                }
                // 获取物料的特征参数
                materialEntity.setAuxiliaryAttrEntities(materialAuxiliaryAttrService.lambdaQuery().eq(MaterialAuxiliaryAttrEntity::getMaterialCode, materialEntity.getCode()).list());
                materialEntity.setSkuEntity(skuService.getById(bomRawMaterialEntity.getSkuId()));
                BigDecimal workOrderPlanQuantity = BigDecimal.valueOf(materialListVO.getThisPushDownQuantity());
                Double divided = MathUtil.divideDouble(bomRawMaterialEntity.getNum().doubleValue(), bomRawMaterialEntity.getNumber().doubleValue(), 4);
                BigDecimal planQuantity = workOrderPlanQuantity.multiply(BigDecimal.valueOf(divided));
                // 计划生产数量*(1+损耗率%)+固定损耗
                if (config.getLossRateDealMethod().equals(MaterialLossRateEnum.LOSS_RATE_DEAL_MULTIPLY_METHOD.getCode())) {
                    planQuantity = planQuantity.multiply(BigDecimal.valueOf(1 + bomRawMaterialEntity.getLossRate()))
                            .add(BigDecimal.valueOf(bomRawMaterialEntity.getFixedDamage()));
                } else {
                    // 计划生产数量/(1-损耗率%)+固定损耗
                    planQuantity = planQuantity.divide(BigDecimal.valueOf(1 - bomRawMaterialEntity.getLossRate()), RoundingMode.HALF_UP)
                            .add(BigDecimal.valueOf(bomRawMaterialEntity.getFixedDamage()));
                }
                WorkOrderEntity workOrderEntity = workOrderService.lambdaQuery().eq(WorkOrderEntity::getWorkOrderNumber, materialListVO.getSourceOrderNumber()).one();
                WorkOrderExtendDTO workOrderExtendDTO = WorkOrderExtendDTO.getWorkOrderExtendDTO(JacksonUtil.convertObject(workOrderEntity, com.yelink.dfscommon.entity.dfs.WorkOrderEntity.class));
                try {
                    retList.add(BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO.builder()
                            .sourceOrderMaterialId(materialListVO.getSourceOrderMaterialId())
                            .businessUnitCode(materialListVO.getBusinessUnitCode())
                            .businessUnitName(materialListVO.getBusinessUnitName())
                            .sourceOrderNumber(materialListVO.getSourceOrderNumber())
                            .sourceOrderPushDownQuantity(materialListVO.getThisPushDownQuantity())
                            .sourceOrderType(pushDownConfig.getSourceOrderType())
                            .targetOrderType(pushDownConfig.getTargetOrderType())
                            .relateType(MaterialListRelateOrderEnum.WORK_ORDER.getCode())
                            .relateNumber(materialListVO.getSourceOrderNumber())
                            .relateMaterialCode(materialListVO.getMaterialCode())
                            .relateSkuId(materialListVO.getSkuId())
                            .relateQuantity(materialListVO.getThisPushDownQuantity())
                            .materialListPlanQuantity(workOrderPlanQuantity)
                            .materialCode(bomRawMaterialEntity.getCode())
                            .skuId(bomRawMaterialEntity.getSkuId())
                            .materialName(bomRawMaterialEntity.getMaterialFields().getName())
                            .materialFields(JacksonUtil.convertObject(materialEntity, com.yelink.dfscommon.entity.dfs.MaterialEntity.class))
                            .bomNumerator(bomRawMaterialEntity.getNum())
                            .bomDenominator(bomRawMaterialEntity.getNumber())
                            .planQuantity(planQuantity)
                            .referenceQuantity(planQuantity)
                            .bomVO(bomVO)
                            .subType(BomItemTypeEnum.ORDINARY_PARTS.getCode())
                            .subTypeName(BomItemTypeEnum.getNameByCode(BomItemTypeEnum.ORDINARY_PARTS.getCode()))
                            .bomRawMaterialId(bomRawMaterialEntity.getId())
                            .materialListExtendFieldOne(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldOne", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldTwo(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldTwo", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldThree(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldThree", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldFour(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldFour", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldFive(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldFive", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldSix(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldSix", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldSeven(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldSeven", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldEight(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldEight", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldNine(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldNine", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListExtendFieldTen(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListExtendFieldTen", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldOne(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldOne", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldTwo(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldTwo", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldThree(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldThree", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldFour(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldFour", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldFive(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldFive", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldSix(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldSix", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldSeven(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldSeven", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldEight(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldEight", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldNine(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldNine", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .materialListMaterialExtendFieldTen(ColumnUtil.getFieldMappingValue(fieldMappings, "materialListMaterialExtendFieldTen", workOrderExtendDTO, WorkOrderExtendDTO.class))
                            .build());
                } catch (Exception e) {
                    throw new ResponseException("字段映射异常");
                }
            }
            if (CollectionUtils.isEmpty(retList)) {
                throw new ResponseException(RespCodeEnum.NOT_PUSH_DOWN_WORK_ORDER_MATERIAL_LIST_BECAUSE_HAS_NO_DATA.fmtDes(materialListVO.getSourceOrderNumber()));
            }
            retAllList.addAll(retList);
        }
        return retAllList;
    }

    private void getLevelBomRawMaterial(BomRawMaterialEntity bomRawMaterialEntity, WorkOrderEntity workOrderEntity, List<BomRawMaterialEntity> bomRawMaterialEntities) {
        BomMaterialSelectDTO bomMaterialSelectDTO = BomMaterialSelectDTO.builder()
                .productionState(workOrderEntity.getBusinessType().equals(BusinessTypeEnum.TEST_WORK_ORDER.getTypeCode()) ? null : ProductionStateEnum.MASS_PRODUCTION.getCode())
                .materialCode(bomRawMaterialEntity.getCode())
                .skuId(bomRawMaterialEntity.getSkuId())
                .build();
        BomEntity subBomEntity = bomService.getNewBom(bomMaterialSelectDTO);
        if (Objects.isNull(subBomEntity) || CollectionUtils.isEmpty(subBomEntity.getBomRawMaterialEntities())) {
            return;
        }
        List<String> codes = subBomEntity.getBomRawMaterialEntities().stream().map(BomRawMaterialEntity::getCode).collect(Collectors.toList());
        Map<String, MaterialEntity> materialEntityMap = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, codes).list().stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
        // 批量查询SKU信息
        for (BomRawMaterialEntity rawMaterialEntity : subBomEntity.getBomRawMaterialEntities()) {
            // 设置物料字段
            MaterialEntity materialEntity = JacksonUtil.convertObject(materialEntityMap.get(rawMaterialEntity.getCode()), MaterialEntity.class);
            rawMaterialEntity.setMaterialFields(materialEntity);
        }
        bomRawMaterialEntities.addAll(subBomEntity.getBomRawMaterialEntities());
        for (BomRawMaterialEntity rawMaterialEntity : subBomEntity.getBomRawMaterialEntities()) {
            getLevelBomRawMaterial(rawMaterialEntity, workOrderEntity, bomRawMaterialEntities);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Async
    @Override
    public void bomPushWorkOrderMaterialList(BomPushWorkOrderMaterialListVO pushDown, String username, String code,
                                            com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        List<SourceOrderPushDownMaterialListVO> sourcePushDownMaterialList = pushDown.getSourcePushDownMaterialList();
        List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO> pushOrderMaterialList = pushDown.getPushOrderMaterialList();
        ActualPushDownConfigDTO pushDownConfig = null;
        // 下推的单据
        List<String> pushSourceOrderNumbers = sourcePushDownMaterialList.stream().map(SourceOrderPushDownMaterialListVO::getSourceOrderNumber).distinct().collect(Collectors.toList());
        String progressKey = RedisKeyPrefix.PUSH_DOWN_PROGRESS + code;
        // 初始化进度，获取锁（给单加锁,同一个单，在没有下推完成之前，不能多次下推）
        // 对用户也要加锁（如果不加，后续取缓存的时候有问题）
        commonService.initLockProgress(progressKey, pushSourceOrderNumbers, RedisKeyPrefix.WORK_ORDER_PUSH_DOWN_MATERIAL_LIST_LOCK, 30, TimeUnit.MINUTES, username);
        try {
            // 获取下推规则详情
            pushDownConfig = pushDownConfigService.getPushDownConfig(pushDown.getItemId());
            // 生产工单是否开启审批
            boolean enableApproval = approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER_MATERIAL_LIST.getCode());
            // 下推成生效状态,但开启了审批
            boolean approvalAndReleased = enableApproval && Integer.valueOf(pushDownConfig.getTargetOrderState()).equals(MaterialListStateEnum.RELEASED.getCode());
            Integer pushState = approvalAndReleased ? MaterialListStateEnum.CREATED.getCode() : Integer.parseInt(pushDownConfig.getTargetOrderState());
            List<String> pushCreateOrderNumbers = new ArrayList<>();
            List<OrderPushDownRecordEntity> recordEntities = new ArrayList<>();
            // 根据工单号分组
            Map<String, List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO>> map = pushOrderMaterialList.stream().collect(Collectors.groupingBy(BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO::getSourceOrderNumber));
            // 生成生产工单用料清单
            for (Map.Entry<String, List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO>> entry : map.entrySet()) {
                List<WorkOrderMaterialListMaterialEntity> addMaterialList = new ArrayList<>();
                List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO> list = entry.getValue();
                BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO targetOrderPushMaterialListVO = list.get(0);
                String materialListNumber = getWorkOrderMaterialListNumber(targetOrderPushMaterialListVO, pushDown.getRuleId());
                // 物料信息
                for (BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO materialListVO : list) {
                    addMaterialList.add(WorkOrderMaterialListMaterialEntity.builder()
                            .materialListPlanQuantity(materialListVO.getMaterialListPlanQuantity())
                            .materialCode(materialListVO.getMaterialCode())
                            .skuId(materialListVO.getSkuId())
                            .bomNumerator(materialListVO.getBomNumerator())
                            .bomDenominator(materialListVO.getBomDenominator())
                            .planQuantity(materialListVO.getPlanQuantity())
                            .referenceQuantity(materialListVO.getReferenceQuantity())
                            .subType(BomItemTypeEnum.ORDINARY_PARTS.getCode())
                            .bomRawMaterialId(materialListVO.getBomRawMaterialId())
                            .businessUnitCode(materialListVO.getBusinessUnitCode())
                            .businessUnitName(materialListVO.getBusinessUnitName())
                            .materialListMaterialExtendFieldOne(materialListVO.getMaterialListMaterialExtendFieldOne())
                            .materialListMaterialExtendFieldTwo(materialListVO.getMaterialListMaterialExtendFieldTwo())
                            .materialListMaterialExtendFieldThree(materialListVO.getMaterialListMaterialExtendFieldThree())
                            .materialListMaterialExtendFieldFour(materialListVO.getMaterialListMaterialExtendFieldFour())
                            .materialListMaterialExtendFieldFive(materialListVO.getMaterialListMaterialExtendFieldFive())
                            .materialListMaterialExtendFieldSix(materialListVO.getMaterialListMaterialExtendFieldSix())
                            .materialListMaterialExtendFieldSeven(materialListVO.getMaterialListMaterialExtendFieldSeven())
                            .materialListMaterialExtendFieldEight(materialListVO.getMaterialListMaterialExtendFieldEight())
                            .materialListMaterialExtendFieldNine(materialListVO.getMaterialListMaterialExtendFieldNine())
                            .materialListMaterialExtendFieldTen(materialListVO.getMaterialListMaterialExtendFieldTen())
                            .build());
                }
                // 单据信息
                BomVO bomVO = targetOrderPushMaterialListVO.getBomVO();
                WorkOrderMaterialListEntity build = WorkOrderMaterialListEntity.builder()
                        .materialListCode(materialListNumber)
                        .relateType(MaterialListRelateOrderEnum.WORK_ORDER.getCode())
                        .relateNumber(targetOrderPushMaterialListVO.getRelateNumber())
                        .relateMaterialCode(targetOrderPushMaterialListVO.getRelateMaterialCode())
                        .relateSkuId(targetOrderPushMaterialListVO.getRelateSkuId())
                        .relateQuantity(targetOrderPushMaterialListVO.getRelateQuantity())
                        .bomId(Objects.nonNull(bomVO) ? bomVO.getId() : null)
                        .bomVersionRevision(Objects.nonNull(bomVO) ? bomVO.getBomVersionRevision() : null)
                        .relatedMaterialList(addMaterialList)
                        .createBy(username)
                        .updateBy(username)
                        .materialListExtendFieldOne(targetOrderPushMaterialListVO.getMaterialListExtendFieldOne())
                        .materialListExtendFieldTwo(targetOrderPushMaterialListVO.getMaterialListExtendFieldTwo())
                        .materialListExtendFieldThree(targetOrderPushMaterialListVO.getMaterialListExtendFieldThree())
                        .materialListExtendFieldFour(targetOrderPushMaterialListVO.getMaterialListExtendFieldFour())
                        .materialListExtendFieldFive(targetOrderPushMaterialListVO.getMaterialListExtendFieldFive())
                        .materialListExtendFieldSix(targetOrderPushMaterialListVO.getMaterialListExtendFieldSix())
                        .materialListExtendFieldSeven(targetOrderPushMaterialListVO.getMaterialListExtendFieldSeven())
                        .materialListExtendFieldEight(targetOrderPushMaterialListVO.getMaterialListExtendFieldEight())
                        .materialListExtendFieldNine(targetOrderPushMaterialListVO.getMaterialListExtendFieldNine())
                        .materialListExtendFieldTen(targetOrderPushMaterialListVO.getMaterialListExtendFieldTen())
                        .build();
                add(build);
                // 需要创建的是生效状态
                if (!approvalAndReleased && pushState.equals(WorkOrderStateEnum.RELEASED.getCode())) {
                    build.setState(MaterialListStateEnum.RELEASED.getCode());
                    update(build);
                }
                pushCreateOrderNumbers.add(materialListNumber);
                // 记录下推日志
                addMaterialList = materialListMaterialService.lambdaQuery()
                        .eq(WorkOrderMaterialListMaterialEntity::getMaterialListId, build.getMaterialListId()).list();
                for (WorkOrderMaterialListMaterialEntity listMaterialEntity : addMaterialList) {
                    recordEntities.add(OrderPushDownRecordEntity.builder()
                            .sourceOrderType(targetOrderPushMaterialListVO.getSourceOrderType())
                            .sourceOrderNumber(targetOrderPushMaterialListVO.getSourceOrderNumber())
                            .sourceOrderMaterialId(targetOrderPushMaterialListVO.getSourceOrderMaterialId())
                            .materialCode(targetOrderPushMaterialListVO.getRelateMaterialCode())
                            .pushDownQuantity(targetOrderPushMaterialListVO.getSourceOrderPushDownQuantity())
                            .targetOrderType(targetOrderPushMaterialListVO.getTargetOrderType())
                            .targetOrderNumber(listMaterialEntity.getMaterialListCode())
                            .targetOrderPushDownQuantity(listMaterialEntity.getPlanQuantity().doubleValue())
                            .targetOrderMaterialCode(listMaterialEntity.getMaterialCode())
                            .targetOrderMaterialId(listMaterialEntity.getId())
                            .pushDownCode(code)
                            .createBy(username)
                            .build());
                }
            }
            // 记录下推记录
            List<OrderPushDownRecordEntity> savedRecords = orderPushDownRecordService.batchAddRecord(recordEntities);

            // 🔥 手动记录操作日志（批量操作，使用传入的上下文）
            String batchId = opLogManualRecorder.startBatch();
            for (OrderPushDownRecordEntity record : savedRecords) {
                String detail = String.format("""
                                从原单据号%s下推到【%s】%s
                                原单据下推数量：%.2f
                                目标单据物料编码：%s""",
                        record.getSourceOrderNumber(),
                        record.getTargetOrderTypeName(), record.getTargetOrderNumber(),
                        record.getPushDownQuantity(), record.getTargetOrderMaterialCode());

                opLogManualRecorder.recordWithContext(
                        OpLogRecordRequest.inBatch(
                                batchId,
                                "下推",
                                com.yelink.oplog.constant.OperationType.PUSH,
                                record.getTargetOrderTypeName(),
                                record.getTargetOrderNumber(),
                                detail,
                                username
                        ),
                        context  // 🔥 传入从主线程获取的上下文
                );
            }
            // 手动更新进度
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(String.format("下推了%s个生产工单用料清单，其中成功%s个，失败0个；", pushCreateOrderNumbers.size(), pushCreateOrderNumbers.size()));
            if (approvalAndReleased) {
                stringBuilder.append("\n当前单据已开启审批流程现已下推单据为创建态，请审批后进行生效。");
            }
            commonService.updateProgress(progressKey, 1.0, stringBuilder.toString());
        } catch (Exception e) {
            commonService.importProgressException(progressKey, e);
            log.warn("下推过程中出错", e);
        } finally {
            // 删除锁
            commonService.releaseLock(pushSourceOrderNumbers, RedisKeyPrefix.WORK_ORDER_PUSH_DOWN_MATERIAL_LIST_LOCK, username);
        }
    }

    /**
     * 获取前端配置的编码规则，拼接编码规则值，组装成生产工单号
     */
    private String getWorkOrderMaterialListNumber(BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO targetOrderPushMaterialListVO, Integer ruleId) {
        // 有ruleId时，使用编码规则生成编号
        // 人工输入的内容也要拿到
        Map<String, String> numberMap = new HashMap<>();
        if (StringUtils.isNotBlank(targetOrderPushMaterialListVO.getPrefixDetail())) {
            List<RuleDetailDTO> ruleDetailDTOs = JSONArray.parseArray(targetOrderPushMaterialListVO.getPrefixDetail(), RuleDetailDTO.class);
            for (RuleDetailDTO ruleDetailDTO : ruleDetailDTOs) {
                if (ruleDetailDTO.getCode().equals(RulePrefixEnum.ARTIFICIAL_TYPE.getCode())) {
                    numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), ruleDetailDTO.getValue());
                }
            }
        }
        RuleSeqDTO seqDTO = RuleSeqDTO.builder().id(ruleId).numberMap(numberMap).build();
        // 使用工具类创建重复检查函数并生成唯一编码
        return CodeDuplicateCheckUtil.generateUniqueCode(seqDTO, this, WorkOrderMaterialListEntity::getMaterialListCode);
    }


    @Override
    public List<BomEntity> getBomEntities(String materialCode, Integer skuId, String businessType) {
        MaterialEntitySelectDTO materialSelectDTO = new MaterialEntitySelectDTO();
        materialSelectDTO.setCodeList(Collections.singletonList(materialCode));

        Page<BomEntity> page = bomService.list(BomSelectDTO.builder()
                .state(String.valueOf(BomStateEnum.RELEASED.getCode()))
                // 判断业务类型是不是试产工单，如果是则要选择试产的BOM
                .productionState(businessType.equals(BusinessTypeEnum.TEST_WORK_ORDER.getTypeCode()) ? ProductionStateEnum.TEST_PRODUCTION.getCode() : ProductionStateEnum.MASS_PRODUCTION.getCode())
                .materialFields(materialSelectDTO)
                .skuId(skuId)
                .build());
        // 找不到则找BOM模板
        if (CollectionUtils.isEmpty(page.getRecords())) {
            page = bomService.list(BomSelectDTO.builder()
                    .isTemplate(true)
                    .state(String.valueOf(BomStateEnum.RELEASED.getCode()))
                    // 判断业务类型是不是试产工单，如果是则要选择试产的BOM
                    .productionState(businessType.equals(BusinessTypeEnum.TEST_WORK_ORDER.getTypeCode()) ? ProductionStateEnum.TEST_PRODUCTION.getCode() : ProductionStateEnum.MASS_PRODUCTION.getCode())
                    .skuId(skuId)
                    .build());
            if (CollectionUtils.isEmpty(page.getRecords())) {
                return new ArrayList<>();
            }
        }
        return page.getRecords();
    }

    @Override
    public List<OrderMaterialListVO> getPushDownMaterialList(OrderMaterialListDTO dto) {
        // 如果不支持反选下推，则直接返回
        if (Boolean.FALSE.equals(dto.getIsSupportMaterialLineReversePushDown())) {
            return new ArrayList<>();
        }
        List<WorkOrderMaterialListMaterialEntity> listMaterialEntities = materialListMaterialService.lambdaQuery()
                .in(WorkOrderMaterialListMaterialEntity::getMaterialListCode, dto.getOrderNumbers())
                .list();

//        List<WorkOrderMaterialListMaterialEntity> materialListMaterialEntities = materialListMaterialService.listByIds(dto.getOrderMaterialIds());
        // 获取物料列表
        Set<String> materialCodes = listMaterialEntities.stream().map(WorkOrderMaterialListMaterialEntity::getMaterialCode).collect(Collectors.toSet());
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> codeMaterialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        // 获取下推记录列表
        PushDownRecordSelectDTO recordSelectDTO = PushDownRecordSelectDTO.builder()
                .sourceOrderType(dto.getSourceOrderType())
                .targetOrderType(dto.getTargetOrderType())
                .sourceOrderMaterialIds(listMaterialEntities.stream().map(WorkOrderMaterialListMaterialEntity::getId).collect(Collectors.toList()))
                .build();
        Page<OrderPushDownRecordEntity> recordPage = pushDownRecordService.getRecordList(recordSelectDTO);
        Map<Integer, List<OrderPushDownRecordEntity>> map = recordPage.getRecords().stream().collect(Collectors.groupingBy(OrderPushDownRecordEntity::getSourceOrderMaterialId));
        List<OrderMaterialListVO> vos = listMaterialEntities.stream().map(o -> {
                    List<OrderPushDownRecordEntity> recordEntities = map.getOrDefault(o.getId(), new ArrayList<>());
                    // 过滤下推标识一致的数据（下推标识一致的数据说明是同一次的源单据下推）
                    List<OrderPushDownRecordEntity> distinctRecordEntities = recordEntities.stream().filter(WrapperUtil.distinctByKey(OrderPushDownRecordEntity::getPushDownCode)).collect(Collectors.toList());
                    int pushDownTimes = distinctRecordEntities.size();
                    // 过滤不需要计算在下推数量的数据
                    double pushDownQuantitySum = distinctRecordEntities.stream().filter(record -> !record.getIsAbnormal()).mapToDouble(OrderPushDownRecordEntity::getPushDownQuantity).sum();
                    String pushDownStatusName = pushDownQuantitySum == 0 ? "未下推" : pushDownQuantitySum < o.getPlanQuantity().doubleValue() ? "部分下推" : "已下推";
                    boolean materialPushDown = Objects.nonNull(dto.getOrderMaterialIds()) && dto.getOrderMaterialIds().contains(o.getId());
                    MaterialEntity material = codeMaterialMap.get(o.getMaterialCode());
                    return OrderMaterialListVO.builder()
                            .sourceOrderMaterialId(o.getId())
                            .businessUnitCode(o.getBusinessUnitCode())
                            .businessUnitName(o.getBusinessUnitName())
                            .sourceOrderNumber(o.getMaterialListCode())
                            .materialCode(o.getMaterialCode())
                            .materialName(Optional.ofNullable(material).map(MaterialEntity::getName).orElse(null))
                            .comp(Optional.ofNullable(material).map(MaterialEntity::getComp).orElse(null))
                            .skuId(o.getSkuId())
                            .planQuantity(o.getPlanQuantity().doubleValue())
                            // 下推数量 = 关联的下推记录的下推数量之和
                            .pushDownQuantity(pushDownQuantitySum)
                            // 下推次数 = 关联的下推记录个数总和
                            .pushDownTimes(pushDownTimes)
                            // 本次下推数量 = 计划数量 - 已下推数量
                            .thisPushDownQuantity(MathUtil.sub(o.getPlanQuantity().doubleValue(), pushDownQuantitySum) < 0 ? 0 : MathUtil.sub(o.getPlanQuantity().doubleValue(), pushDownQuantitySum))
                            // 下推状态
                            // 未下推(下推数量=0)、部分下推（0<下推数量<计划数量）、已下推（下推数量>=计划数量）
                            .pushDownStatusName(pushDownStatusName)
                            // 前端勾选的数据(按单查询时全勾选)
                            .isChoose(com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(dto.getOrderMaterialIds()) || materialPushDown)
                            .build();
                }
        ).collect(Collectors.toList());
        return vos;
    }

    @Override
    public void uploadCustomTemplate(MultipartFile file, String operationUsername) {
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName)) {
            throw new ResponseException(RespCodeEnum.FILE_NAME_NOT_EMPTY);
        }
        // 上传
        uploadService.uploadReferencedFile(UploadFileCodeEnum.WORK_ORDER_MATERIAL_LIST_TEMPLATE.getCode(), operationUsername, file);
    }

    @Override
    public byte[] downloadImportTemplate() throws IOException {
        Workbook templateWorkbook = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        InputStream inputStream = null;
        try {
            inputStream = getTransferTemplate();
            templateWorkbook = WorkbookFactory.create(inputStream);
            //删除说明sheet和目标数据sheet
            templateWorkbook.removeSheetAt(0);
            templateWorkbook.removeSheetAt(0);
            templateWorkbook.write(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } finally {
            ExcelUtil.closeWorkBook(templateWorkbook);
            IOUtils.closeQuietly(byteArrayOutputStream);
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 获取转换表格文件
     *
     * @return
     * @throws IOException
     */
    private InputStream getTransferTemplate() throws IOException {
        InputStream inputStream;
        byte[] download = uploadService.download(UploadFileCodeEnum.WORK_ORDER_MATERIAL_LIST_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            inputStream = new ByteArrayInputStream(download);
        } else {
            //默认模板
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource resource = resolver.getResource("classpath:template/workOrderMaterialListTemplate.xlsx");
            inputStream = resource.getInputStream();
        }
        return inputStream;
    }

    @Override
    public InputStream downloadCustomImportTemplate() throws IOException {
        byte[] download = uploadService.download(UploadFileCodeEnum.WORK_ORDER_MATERIAL_LIST_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            return new ByteArrayInputStream(download);
        }
        throw new ResponseException("未配置自定义转换模板");
    }

    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        //初始化锁 + 进度
        final String lockKey = RedisKeyPrefix.WORK_ORDER_MATERIAL_LIST_IMPORT_LOCK;
        importProgressService.initLockProgress(lockKey, importProgressKey);
        InputStream templateInputStream = null;
        File templateFile = null;
        try {
            //1、获取模板文件 ： 用户自定义/默认模板,转成文件
            templateInputStream = getTransferTemplate();
            templateFile = new File(PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX);
            if (!templateFile.getParentFile().exists()) {
                templateFile.getParentFile().mkdirs();
            }
            FileUtils.copyInputStreamToFile(templateInputStream, templateFile);
            //2、读取模板配置
            ExcelTemplateSetDTO excelTemplateSetDTO = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), ExcelTemplateSetDTO.class, 0, 3).get(0);
            //3、通过配置将数据转换并复制到模板原始数据
            List<WorkOrderMaterialListImportDTO> materialListImportDTOS = ExcelUtil.executeDataToTarget(WorkbookFactory.create(inputStream), templateFile, excelTemplateSetDTO, WorkOrderMaterialListImportDTO.class);
            //4、校验并转换数据
            List<WorkOrderMaterialListEntity> materialListEntities = this.verifyFormat(materialListImportDTOS, operationUsername);
            //5、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(materialListImportDTOS, WorkOrderMaterialListImportDTO.class, operationUsername);
            //6、保存导入记录
            int total = materialListImportDTOS.size();
            int countPass = CollectionUtils.isEmpty(materialListImportDTOS) ? 0 : (int) materialListImportDTOS.stream().filter(WorkOrderMaterialListImportDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.WORK_ORDER_MATERIAL_LIST_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.WORK_ORDER_MATERIAL_LIST_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(total - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //7、保存数据
            UnitUtil.formatObj(materialListEntities);
            int rowTotal = materialListEntities.size();
            int successCount = 0, failCount = total - countPass;
            if (rowTotal > 0) {
                for (int i = 0; i < rowTotal; i++) {
                    WorkOrderMaterialListEntity materialListEntity = materialListEntities.get(i);
                    this.save(materialListEntity);
                    // 合并相同物料，设置生产工单用料清单默认初始值并保存数据
                    setMaterialListInitData(materialListEntity, materialListEntity.getUpdateTime(), true);
                    // 推送新增生产工单用料清单的消息
                    messagePushToKafkaService.pushNewMessage(materialListEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_MATERIAL_LIST_ADD_MESSAGE);
                    pushToTask(true, materialListEntity);
                    successCount += materialListEntity.getRelatedMaterialList().size();
                    importProgressService.updateProgress(importProgressKey, false, total, successCount, failCount, fileName);
                }
            }
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, total, countPass, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.error("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(templateInputStream);
            IOUtils.closeQuietly(inputStream);
            FileUtils.deleteQuietly(templateFile);
            importProgressService.releaseLock(lockKey);
        }
    }

    /**
     * 校验并转换数据
     *
     * @param materialListImportDTOS
     * @return
     */
    private List<WorkOrderMaterialListEntity> verifyFormat(List<WorkOrderMaterialListImportDTO> materialListImportDTOS, String username) {
        boolean enableApproval = approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER_MATERIAL_LIST.getCode());
        boolean temp;
        StringBuilder verifyInfo;
        Date date = new Date();
        // 过滤出普通件，单号和物料编码拼接的key
        Set<String> listAndMaterialCodeSet = materialListImportDTOS.stream().filter(o -> StringUtils.isNotBlank(o.getMaterialListCode())
                        && StringUtils.isNotBlank(o.getMaterialCode()) && BomItemTypeEnum.ORDINARY_PARTS.getName().equals(o.getSubTypeName()))
                .map(o -> this.getKey(o.getMaterialListCode(), o.getMaterialCode())).collect(Collectors.toSet());
        //1、单条数据校验并补充数据
        for (WorkOrderMaterialListImportDTO materialListImportDTO : materialListImportDTOS) {
            temp = true;
            verifyInfo = new StringBuilder();
            //状态字段
            String stateName = materialListImportDTO.getStateName();
            Integer state = MaterialListStateEnum.getCodeByName(stateName);
            if (StringUtils.isBlank(stateName)) {
                materialListImportDTO.setState(MaterialListStateEnum.CREATED.getCode());
                materialListImportDTO.setStateName(MaterialListStateEnum.CREATED.getName());
            } else if (state == null || state > MaterialListStateEnum.RELEASED.getCode()) {
                verifyInfo.append("如果开启审批，只能是创建状态，否则，可为创建/生效状态；");
                temp = false;
            } else {
                materialListImportDTO.setState(state);
            }
            //生产工单用料清单编号
            if (StringUtils.isBlank(materialListImportDTO.getMaterialListCode())) {
                verifyInfo.append("生产工单用料清单编号不能为空；");
                temp = false;
            } else {
                if (!materialListImportDTO.getMaterialListCode().matches(Constant.CODE_REX)) {
                    verifyInfo.append("生产工单用料清单编号不合法；");
                    temp = false;
                } else {
                    Long count = this.lambdaQuery().eq(WorkOrderMaterialListEntity::getMaterialListCode, materialListImportDTO.getMaterialListCode()).count();
                    if (count > 0) {
                        verifyInfo.append("生产工单用料清单编号对应的生产工单用料清单编号已经存在系统中；");
                        temp = false;
                    }
                }
            }
            materialListImportDTO.setRelateType(MaterialListRelateOrderEnum.WORK_ORDER.getCode());
            //关联单据
            if (StringUtils.isBlank(materialListImportDTO.getRelateNumber())) {
                verifyInfo.append("关联单据编号不能为空；");
                temp = false;
            } else {
                WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(materialListImportDTO.getRelateNumber());
                List<Integer> workOrderUnEnableStates = Arrays.asList(WorkOrderStateEnum.CREATED.getCode(), WorkOrderStateEnum.CLOSED.getCode(),
                        WorkOrderStateEnum.CANCELED.getCode());
                if (workOrderEntity == null) {
                    verifyInfo.append("关联单据不存在；");
                    temp = false;
                } else if (workOrderUnEnableStates.contains(workOrderEntity.getState())) {
                    verifyInfo.append("关联单据非生效/投产/挂起/完成态；");
                    temp = false;
                } else {
                    materialListImportDTO.setRelateMaterialCode(workOrderEntity.getMaterialCode());
                    materialListImportDTO.setRelateQuantity(workOrderEntity.getPlanQuantity());
                    materialListImportDTO.setRelateSkuId(workOrderEntity.getSkuId());
                }
            }
            //审批人姓名
            if (StringUtils.isNotBlank(materialListImportDTO.getApproverName())) {
                SysUserEntity userEntity = userService.getOneByNickname(materialListImportDTO.getApproverName());
                if (userEntity == null) {
                    verifyInfo.append("审批人姓名不存在系统中；");
                    temp = false;
                } else {
                    materialListImportDTO.setApprover(userEntity.getUsername());
                }
            }
            //备注
            if (StringUtils.isNotBlank(materialListImportDTO.getRemark()) && materialListImportDTO.getRemark().length() > 50) {
                verifyInfo.append("备注长度不能超过50；");
                temp = false;
            }
            //计划生产数量
            if (materialListImportDTO.getMaterialListPlanQuantity() == null) {
                verifyInfo.append("计划生产数量不能为空；");
                temp = false;
            } else if (Double.compare(materialListImportDTO.getMaterialListPlanQuantity(), 0.0) <= 0) {
                verifyInfo.append("计划生产数量必须是正数；");
                temp = false;
            }
            // 物料编码
            List<MaterialAuxiliaryAttrEntity> auxiliaryAttrs = new ArrayList<>();
            if (StringUtils.isBlank(materialListImportDTO.getMaterialCode())) {
                verifyInfo.append("物料编码不能为空；");
                temp = false;
            } else {
                MaterialEntity materialEntity = materialService.getMaterialEntityByCode(materialListImportDTO.getMaterialCode());
                if (materialEntity == null) {
                    verifyInfo.append("物料不存在系统中；");
                    temp = false;
                } else if (!materialEntity.getState().equals(MaterialStateEnum.RELEASE.getCode())) {
                    verifyInfo.append("物料非生效态；");
                    temp = false;
                } else {
                    // 物料关联的特征参数
                    auxiliaryAttrs = materialEntity.getAuxiliaryAttrEntities();
                }
            }
            // 单据类型
            if (StringUtils.isBlank(materialListImportDTO.getOrderTypeName())) {
                OrderTypeInfoVO defaultOrderTypeVO = orderTypeConfigService.getDefaultOrderTypeCodeByCategoryCode(CategoryTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode());
                materialListImportDTO.setOrderType(defaultOrderTypeVO.getOrderType());
                materialListImportDTO.setBusinessType(defaultOrderTypeVO.getBusinessTypeCode());
            } else {
                OrderTypeInfoVO OrderTypeVO = orderTypeConfigService.getOrderTypeByCategoryCodeAndOrderTypeName(CategoryTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode(), materialListImportDTO.getOrderTypeName());
                if (OrderTypeVO == null) {
                    verifyInfo.append("未找到对应的单据类型；");
                    temp = false;
                } else {
                    materialListImportDTO.setOrderType(OrderTypeVO.getOrderType());
                    materialListImportDTO.setBusinessType(OrderTypeVO.getBusinessTypeCode());
                }
            }
            //校验物料特征参数 -> 填充skuId
            if (StringUtils.isNotBlank(materialListImportDTO.getAuxiliaryAttrValues())) {
                Set<String> attrValueNames = new HashSet<>(Arrays.asList(materialListImportDTO.getAuxiliaryAttrValues().split(Constant.SEP)));
                if (CollectionUtils.isEmpty(auxiliaryAttrs) || auxiliaryAttrs.size() != attrValueNames.size()) {
                    verifyInfo.append("只能导入该物料配置的特征参数；");
                    temp = false;
                } else {
                    // 查询特征参数值列表
                    Map<String, String> attrCodeNameMap = auxiliaryAttrs.stream().collect(Collectors.toMap(MaterialAuxiliaryAttrEntity::getAuxiliaryAttrCode, MaterialAuxiliaryAttrEntity::getAuxiliaryAttrName));
                    AuxiliaryAttrValueSelectDTO selectDTO = AuxiliaryAttrValueSelectDTO.builder()
                            .auxiliaryAttrCode(String.join(Constant.SEP, attrCodeNameMap.keySet()))
                            .build();
                    List<AuxiliaryAttrValueEntity> auxiliaryAttrValues = auxiliaryAttrValueService.getList(selectDTO);
                    Map<String, AuxiliaryAttrValueEntity> valueNameMap = auxiliaryAttrValues.stream().collect(Collectors.toMap(AuxiliaryAttrValueEntity::getValueName, v -> v));
                    List<MaterialAuxiliaryAttrSkuEntity> addSkuList = new ArrayList<>();
                    for (String attrValueName : attrValueNames) {
                        AuxiliaryAttrValueEntity auxiliaryAttrValueEntity = valueNameMap.get(attrValueName);
                        if (Objects.nonNull(auxiliaryAttrValueEntity)) {
                            addSkuList.add(MaterialAuxiliaryAttrSkuEntity.builder()
                                    .createBy(username)
                                    .createTime(date)
                                    .materialCode(materialListImportDTO.getMaterialCode())
                                    .auxiliaryAttrCode(auxiliaryAttrValueEntity.getAuxiliaryAttrCode())
                                    .auxiliaryAttrName(attrCodeNameMap.get(auxiliaryAttrValueEntity.getAuxiliaryAttrCode()))
                                    .valueCode(auxiliaryAttrValueEntity.getValueCode())
                                    .valueName(auxiliaryAttrValueEntity.getValueName())
                                    .build());
                        }
                    }
                    if (addSkuList.size() != attrValueNames.size()) {
                        verifyInfo.append("导入特征参数与系统需要配置的特征参数不匹配；");
                        temp = false;
                    } else {
                        try {
                            //新增物料sku
                            MaterialSkuInsertResDTO resDTO = materialSkuService.add(addSkuList, username);
                            materialListImportDTO.setSkuId(resDTO.getSkuId());
                        } catch (Exception e) {
                            verifyInfo.append("新增物料sku错误；");
                            temp = false;
                        }
                    }
                }
            }
            //计划用量
            if (materialListImportDTO.getPlanQuantity() == null) {
                verifyInfo.append("计划用量不能为空；");
                temp = false;
            } else if (Double.compare(materialListImportDTO.getPlanQuantity(), 0.0) <= 0) {
                verifyInfo.append("计划用量必须是正数；");
                temp = false;
            }
            //子项类型
            if (StringUtils.isBlank(materialListImportDTO.getSubTypeName())) {
                verifyInfo.append("子项类型不能为空；");
                temp = false;
            } else {
                Integer subType = BomItemTypeEnum.getCodeByName(materialListImportDTO.getSubTypeName());
                if (subType == null) {
                    verifyInfo.append("子项类型不合法；");
                    temp = false;
                } else {
                    materialListImportDTO.setSubType(subType);
                    if (BomItemTypeEnum.REPLACE_ITEM.getCode() == subType) {
                        //替换数量
                        if (materialListImportDTO.getRelateQuantity() == null) {
                            verifyInfo.append("替代件的替换数量不能为空；");
                            temp = false;
                        } else if (Double.compare(materialListImportDTO.getRelateQuantity(), 0.0) <= 0) {
                            verifyInfo.append("替代件的替换数量必须是正数；");
                            temp = false;
                        }
                        // 主物料编码
                        if (StringUtils.isBlank(materialListImportDTO.getMainMaterialCode())) {
                            verifyInfo.append("替代件的主物料编码不能为空；");
                            temp = false;
                        } else {
                            MaterialEntity mainMaterialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, materialListImportDTO.getMainMaterialCode()).one();
                            if (mainMaterialEntity == null) {
                                verifyInfo.append("替代件的主物料不存在系统中；");
                                temp = false;
                            }
                            if (!listAndMaterialCodeSet.contains(this.getKey(materialListImportDTO.getMaterialListCode(), materialListImportDTO.getMainMaterialCode()))) {
                                verifyInfo.append("该用料清单不存在对应的主物料");
                                temp = false;
                            }
                        }
                    } else {
                        materialListImportDTO.setReplaceQuantity(null);
                        materialListImportDTO.setMainMaterialCode(null);
                    }
                }
            }
            //业务单元编码
            if (!StringUtils.isEmpty(materialListImportDTO.getBusinessUnitCode())) {
                List<BusinessUnitVO> businessUnitVOS = businessUnitService.selectList(BusinessUnitSelectDTO.builder()
                        .fullCode(materialListImportDTO.getBusinessUnitCode())
                        .state(BusinessUnitStateEnum.RELEASED)
                        .build());
                if (CollectionUtils.isEmpty(businessUnitVOS)) {
                    verifyInfo.append("业务单元编码不存在系统中或不生效；");
                    temp = false;
                } else {
                    materialListImportDTO.setBusinessUnitName(businessUnitVOS.get(0).getName());
                }

            }
            materialListImportDTO.setVerifyPass(temp);
            if (Boolean.TRUE.equals(materialListImportDTO.getVerifyPass())) {
                materialListImportDTO.setImportResult("数据校验通过");
            } else {
                materialListImportDTO.setImportResult(verifyInfo.toString());
            }
        }
        //2、相同用料清单物料数据合并
        List<WorkOrderMaterialListEntity> list = new ArrayList<>();
        Map<String, List<WorkOrderMaterialListImportDTO>> collect = materialListImportDTOS.stream()
                .filter(WorkOrderMaterialListImportDTO::getVerifyPass)
                .collect(Collectors.groupingBy(WorkOrderMaterialListImportDTO::getMaterialListCode));
        for (String s : collect.keySet()) {
            List<WorkOrderMaterialListImportDTO> materialListImportDTOS1 = collect.get(s);
            WorkOrderMaterialListImportDTO materialListImportDTO = materialListImportDTOS1.get(0);
            List<WorkOrderMaterialListMaterialEntity> materialListMaterialEntities = new ArrayList<>();
            for (WorkOrderMaterialListImportDTO orderImportDTO : materialListImportDTOS1) {
                WorkOrderMaterialListMaterialEntity materialListEntity = JacksonUtil.convertObject(orderImportDTO, WorkOrderMaterialListMaterialEntity.class);
                materialListEntity.setBomDenominator(BigDecimal.ONE);
                materialListEntity.setBomNumerator(BigDecimal.ONE);
                materialListMaterialEntities.add(materialListEntity);
            }
            Integer state;
            Integer approvalStatus;
            if (!enableApproval) {
                state = materialListImportDTO.getState();
                approvalStatus = null;
            } else {
                state = MaterialListStateEnum.CREATED.getCode();
                approvalStatus = ApprovalStatusEnum.APPROVED.getCode();
            }
            WorkOrderMaterialListEntity materialListEntity = JacksonUtil.convertObject(materialListImportDTO, WorkOrderMaterialListEntity.class);
            materialListEntity.setState(state);
            materialListEntity.setApprovalStatus(approvalStatus);
            materialListEntity.setCreateBy(username);
            materialListEntity.setUpdateBy(username);
            materialListEntity.setCreateTime(Objects.nonNull(materialListImportDTO.getCreateTime()) ? materialListImportDTO.getCreateTime() : new Date());
            materialListEntity.setUpdateTime(date);
            materialListEntity.setRelatedMaterialList(materialListMaterialEntities);
            list.add(materialListEntity);
        }
        return list;
    }

    private String getKey(String materialListCode, String materialCode) {
        return materialListCode + "_materialCode_" + materialCode;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.WORK_ORDER_MATERIAL_LIST_IMPORT_PROGRESS);
    }

    /**
     * 批量获取物料的下推标识信息
     *
     * @param materialEntities 工单用料清单物料实体列表
     * @return 物料ID -> 下推标识信息列表的映射
     */
    @Override
    public Map<Integer, List<PushDownIdentifierInfoDTO>> batchGetPushDownIdentifierInfos(List<WorkOrderMaterialListMaterialEntity> materialEntities) {
        if (CollectionUtils.isEmpty(materialEntities)) {
            return new HashMap<>();
        }
        List<String> materialIds = materialEntities.stream()
                .filter(entity -> entity.getId() != null)
                .map(entity -> entity.getId().toString())
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(materialIds)) {
            return new HashMap<>();
        }
        // 批量查询下推标识信息
        Map<String, List<PushDownIdentifierInfoDTO>> identifierInfoMap = orderPushDownIdentifierService
                .batchGetPushDownIdentifierInfos(OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode(), materialIds, "production.workOrderMaterialsListPushDownConfig");
        // 转换为Integer类型的key
        Map<Integer, List<PushDownIdentifierInfoDTO>> result = new HashMap<>();
        for (Map.Entry<String, List<PushDownIdentifierInfoDTO>> entry : identifierInfoMap.entrySet()) {
            try {
                Integer materialId = Integer.valueOf(entry.getKey());
                result.put(materialId, entry.getValue());
            } catch (NumberFormatException e) {
                log.warn("无法转换物料ID: {}", entry.getKey());
            }
        }

        return result;
    }

    @Override
    public List<String> validateRelateWorkOrdersExist(List<String> relateNumbers) {
        if (CollectionUtils.isEmpty(relateNumbers)) {
            return Collections.emptyList();
        }

        // 去重
        List<String> uniqueRelateNumbers = relateNumbers.stream()
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        if (uniqueRelateNumbers.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询工单是否存在
        List<WorkOrderEntity> existingWorkOrders = workOrderService.simpleList(uniqueRelateNumbers);
        Set<String> existingWorkOrderNumbers = existingWorkOrders.stream()
                .map(WorkOrderEntity::getWorkOrderNumber)
                .collect(Collectors.toSet());

        // 返回不存在的工单编号
        return uniqueRelateNumbers.stream()
                .filter(relateNumber -> !existingWorkOrderNumbers.contains(relateNumber))
                .collect(Collectors.toList());
    }

    /**
     * 批量填充关联工单的物料编码和SKU ID，以及BOM相关字段
     *
     * @param entities 需要填充的实体列表
     * @param dtos     对应的DTO列表，用于获取bomCode
     */
    private void populateRelatedWorkOrderAndBomFields(List<WorkOrderMaterialListEntity> entities, List<WorkOrderMaterialListUpdateInsertDTO> dtos) {
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }

        // 创建DTO映射，用于根据materialListCode查找对应的DTO
        Map<String, WorkOrderMaterialListUpdateInsertDTO> dtoMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(dtos)) {
            dtoMap = dtos.stream()
                    .collect(Collectors.toMap(WorkOrderMaterialListUpdateInsertDTO::getMaterialListCode, dto -> dto));
        }

        // 收集所有关联单据编号
        List<String> relateNumbers = entities.stream()
                .map(WorkOrderMaterialListEntity::getRelateNumber)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询工单信息
        Map<String, WorkOrderEntity> workOrderMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(relateNumbers)) {
            List<WorkOrderEntity> workOrders = workOrderService.simpleList(relateNumbers);
            workOrderMap = workOrders.stream()
                    .collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, entity -> entity));
        }

        // 收集所有BOM编码和版本的组合
        List<BomCodeVersionPair> bomPairs = new ArrayList<>();
        Map<String, WorkOrderMaterialListUpdateInsertDTO> finalDtoMap = dtoMap;
        for (WorkOrderMaterialListEntity entity : entities) {
            WorkOrderMaterialListUpdateInsertDTO dto = finalDtoMap.get(entity.getMaterialListCode());
            if (dto != null && StringUtils.isNotBlank(dto.getOriginNum()) && StringUtils.isNotBlank(dto.getBomVersion())) {
                bomPairs.add(new BomCodeVersionPair(dto.getOriginNum(), dto.getBomVersion()));
            }
        }
        bomPairs = bomPairs.stream().distinct().collect(Collectors.toList());

        // 批量查询BOM信息
        Map<String, BomEntity> bomMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(bomPairs)) {
            // 收集所有的originNum用于查询
            List<String> originNums = bomPairs.stream()
                    .map(BomCodeVersionPair::getOriginNum)
                    .distinct()
                    .collect(Collectors.toList());

            BomSelectDTO bomSelectDTO = BomSelectDTO.builder()
                    .originNums(originNums)
                    .state(String.valueOf(BomStateEnum.RELEASED.getCode()))
                    .isTemplate(false)
                    .build();
            Page<BomEntity> bomPage = bomService.list(bomSelectDTO);

            // 使用安全的key构建Map
            bomMap = bomPage.getRecords().stream()
                    .collect(Collectors.toMap(
                            entity -> new BomCodeVersionPair(entity.getOriginNum(), entity.getVersion()).getKey(),
                            entity -> entity
                    ));
        }

        // 填充字段
        Map<String, BomEntity> finalBomMap = bomMap;
        Map<String, WorkOrderEntity> finalWorkOrderMap = workOrderMap;
        for (WorkOrderMaterialListEntity entity : entities) {
            // 填充工单相关字段
            WorkOrderEntity workOrder = finalWorkOrderMap.get(entity.getRelateNumber());
            if (workOrder != null) {
                entity.setRelateMaterialCode(workOrder.getMaterialCode());
                entity.setRelateSkuId(workOrder.getSkuId());
                entity.setRelateQuantity(workOrder.getPlanQuantity());
            }

            // 填充BOM相关字段
            WorkOrderMaterialListUpdateInsertDTO dto = finalDtoMap.get(entity.getMaterialListCode());
            if (dto != null && StringUtils.isNotBlank(dto.getOriginNum()) && StringUtils.isNotBlank(dto.getBomVersion())) {
                String bomKey = new BomCodeVersionPair(dto.getOriginNum(), dto.getBomVersion()).getKey();
                BomEntity bom = finalBomMap.get(bomKey);
                if (bom != null) {
                    entity.setBomId(bom.getId());
                    // 查询bom关联的修订次数
                    Integer latestVersionRevision = versionChangeRecordService.getLatestVersionRevision(VersionChangeRecordSelectDTO.builder()
                            .relateType(VersionModelIdEnum.BOM)
                            .relateId(bom.getId())
                            .build());
                    entity.setBomVersionRevision(latestVersionRevision);
                }
            }

            // 处理关联物料列表中的skuName到skuId转换
            if (!CollectionUtils.isEmpty(entity.getRelatedMaterialList()) && dto != null) {
                processSkuNameToSkuIdConversion(entity.getRelatedMaterialList(), dto.getRelatedMaterialList());
            }
        }
    }

    /**
     * 处理关联物料列表中的skuName到skuId转换
     *
     * @param materialEntities 物料实体列表
     * @param materialDtos     物料DTO列表
     */
    private void processSkuNameToSkuIdConversion(List<WorkOrderMaterialListMaterialEntity> materialEntities,
                                                 List<WorkOrderMaterialListMaterialDTO> materialDtos) {
        if (CollectionUtils.isEmpty(materialEntities) || CollectionUtils.isEmpty(materialDtos)) {
            return;
        }

        // 创建DTO映射，用于根据物料编码查找对应的DTO
        Map<String, WorkOrderMaterialListMaterialDTO> dtoMap = materialDtos.stream()
                .filter(dto -> StringUtils.isNotBlank(dto.getMaterialCode()))
                .collect(Collectors.toMap(WorkOrderMaterialListMaterialDTO::getMaterialCode, dto -> dto, (existing, replacement) -> existing));

        // 批量收集所有需要转换的skuName
        List<String> skuNames = materialDtos.stream()
                .map(WorkOrderMaterialListMaterialDTO::getSkuName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询skuName到skuId的映射
        Map<String, Integer> skuNameToIdMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(skuNames)) {
            List<SkuEntity> skuEntities = skuService.getSkuList(SkuDetailDTO.builder().names(skuNames).build());
            skuNameToIdMap = skuEntities.stream()
                    .collect(Collectors.toMap(SkuEntity::getSkuName, SkuEntity::getSkuId));
        }

        // 处理每个物料实体的skuName到skuId转换
        for (WorkOrderMaterialListMaterialEntity materialEntity : materialEntities) {
            WorkOrderMaterialListMaterialDTO dto = dtoMap.get(materialEntity.getMaterialCode());
            if (dto != null && StringUtils.isNotBlank(dto.getSkuName())) {
                // 优先使用skuName查找skuId
                Integer skuIdFromName = skuNameToIdMap.get(dto.getSkuName());
                if (skuIdFromName != null) {
                    materialEntity.setSkuId(skuIdFromName);
                } else {
                    log.warn("未找到对应的特征参数: {}, 物料编码: {}", dto.getSkuName(), dto.getMaterialCode());
                    // 如果找不到对应的skuName，但DTO中有skuId，则使用skuId
                    if (dto.getSkuId() != null) {
                        materialEntity.setSkuId(dto.getSkuId());
                    }
                }
            } else if (dto != null && dto.getSkuId() != null) {
                // 如果没有skuName但有skuId，则使用skuId
                materialEntity.setSkuId(dto.getSkuId());
            }
        }
    }

    /**
     * BOM编码和版本组合的内部类
     */
    private static class BomCodeVersionPair {
        private final String originNum;
        private final String bomVersion;
        private final String key;

        public BomCodeVersionPair(String originNum, String bomVersion) {
            this.originNum = originNum;
            this.bomVersion = bomVersion;
            // 使用不太可能出现在编码中的分隔符组合
            this.key = originNum + "||##||" + bomVersion;
        }

        public String getOriginNum() {
            return originNum;
        }

        public String getBomVersion() {
            return bomVersion;
        }

        public String getKey() {
            return key;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            BomCodeVersionPair that = (BomCodeVersionPair) o;
            return Objects.equals(originNum, that.originNum) && Objects.equals(bomVersion, that.bomVersion);
        }

        @Override
        public int hashCode() {
            return Objects.hash(originNum, bomVersion);
        }
    }

    /**
     * 验证BOM是否存在
     *
     * @param dtos DTO列表
     * @return 不存在的BOM编码和版本组合列表
     */
    private List<String> validateBomExists(List<WorkOrderMaterialListUpdateInsertDTO> dtos) {
        if (CollectionUtils.isEmpty(dtos)) {
            return Collections.emptyList();
        }

        // 收集所有需要验证的BOM编码和版本组合
        List<BomCodeVersionPair> bomPairs = dtos.stream()
                .filter(dto -> StringUtils.isNotBlank(dto.getOriginNum()) && StringUtils.isNotBlank(dto.getBomVersion()))
                .map(dto -> new BomCodeVersionPair(dto.getOriginNum(), dto.getBomVersion()))
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(bomPairs)) {
            return Collections.emptyList();
        }

        // 收集所有的originNum用于查询
        List<String> originNums = bomPairs.stream()
                .map(BomCodeVersionPair::getOriginNum)
                .distinct()
                .collect(Collectors.toList());

        // 查询存在的BOM
        BomSelectDTO bomSelectDTO = BomSelectDTO.builder()
                .originNums(originNums)
                .state(String.valueOf(BomStateEnum.RELEASED.getCode()))
                .isTemplate(false)
                .build();
        Page<BomEntity> bomPage = bomService.list(bomSelectDTO);

        // 构建存在的BOM编码和版本组合集合
        Set<String> existingBomKeys = bomPage.getRecords().stream()
                .map(entity -> new BomCodeVersionPair(entity.getOriginNum(), entity.getVersion()).getKey())
                .collect(Collectors.toSet());

        // 返回不存在的BOM编码和版本组合的key列表
        return bomPairs.stream()
                .filter(pair -> !existingBomKeys.contains(pair.getKey()))
                .map(BomCodeVersionPair::getKey)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderMaterialListBatchInsertResultVO batchInsert(WorkOrderMaterialListBatchInsertDTO dto) {
        List<WorkOrderMaterialListUpdateInsertDTO> materialLists = dto.getMaterialLists();
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderMaterialListBatchInsertResultVO.WorkOrderMaterialListBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的用料清单，使用Map避免重复查询
        List<String> allMaterialListCodes = materialLists.stream()
                .map(WorkOrderMaterialListUpdateInsertDTO::getMaterialListCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Set<String> existingMaterialListCodes = new HashSet<>();
        if (CollectionUtils.isNotEmpty(allMaterialListCodes)) {
            List<WorkOrderMaterialListEntity> existingMaterialLists = lambdaQuery()
                    .in(WorkOrderMaterialListEntity::getMaterialListCode, allMaterialListCodes)
                    .list();
            existingMaterialListCodes = existingMaterialLists.stream()
                    .map(WorkOrderMaterialListEntity::getMaterialListCode)
                    .collect(Collectors.toSet());
        }

        // 批量校验关联工单是否存在
        List<String> allRelateNumbers = materialLists.stream()
                .map(WorkOrderMaterialListUpdateInsertDTO::getRelateNumber)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        List<String> nonExistentWorkOrders = validateRelateWorkOrdersExist(allRelateNumbers);
        Set<String> nonExistentWorkOrderSet = new HashSet<>(nonExistentWorkOrders);

        // 批量校验BOM是否存在
        List<String> nonExistentBoms = validateBomExists(materialLists);
        Set<String> nonExistentBomSet = new HashSet<>(nonExistentBoms);

        // 第一阶段：验证所有数据
        List<WorkOrderMaterialListEntity> validEntities = new ArrayList<>();
        for (WorkOrderMaterialListUpdateInsertDTO materialListDto : materialLists) {
            try {
                String materialListCode = materialListDto.getMaterialListCode();

                // 校验用料清单编号是否已存在
                if (existingMaterialListCodes.contains(materialListCode)) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchInsertResultVO.WorkOrderMaterialListBatchInsertFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("生产工单用料清单编号已存在")
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_ALREADY_EXISTS.getMsgCode())
                            .build());
                    continue;
                }

                // 校验关联工单是否存在
                if (nonExistentWorkOrderSet.contains(materialListDto.getRelateNumber())) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchInsertResultVO.WorkOrderMaterialListBatchInsertFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("关联的生产工单不存在: " + materialListDto.getRelateNumber())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 校验BOM字段：bomCode和bomVersion必须同时提供或同时为空
                if ((StringUtils.isNotBlank(materialListDto.getOriginNum()) && StringUtils.isBlank(materialListDto.getBomVersion())) ||
                        (StringUtils.isBlank(materialListDto.getOriginNum()) && StringUtils.isNotBlank(materialListDto.getBomVersion()))) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchInsertResultVO.WorkOrderMaterialListBatchInsertFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("BOM编码和BOM版本必须同时提供或同时为空")
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                            .build());
                    continue;
                }

                // 校验BOM是否存在
                if (StringUtils.isNotBlank(materialListDto.getOriginNum()) && StringUtils.isNotBlank(materialListDto.getBomVersion())) {
                    String bomKey = new BomCodeVersionPair(materialListDto.getOriginNum(), materialListDto.getBomVersion()).getKey();
                    if (nonExistentBomSet.contains(bomKey)) {
                        resultBuilder.addFailure(WorkOrderMaterialListBatchInsertResultVO.WorkOrderMaterialListBatchInsertFailureVO.builder()
                                .materialListCode(materialListCode)
                                .failureReason("BOM不存在: " + materialListDto.getOriginNum() + " 版本: " + materialListDto.getBomVersion())
                                .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                .errorCode(RespCodeEnum.DFS_BOM_NOT_FOUND.getMsgCode())
                                .build());
                        continue;
                    }
                }

                // 转换为实体对象
                WorkOrderMaterialListEntity entity = JacksonUtil.convertObject(materialListDto, WorkOrderMaterialListEntity.class);

                // 设置默认值
                if (entity.getState() == null) {
                    entity.setState(MaterialListStateEnum.CREATED.getCode());
                }

                validEntities.add(entity);
                resultBuilder.addSuccess(materialListCode);

            } catch (Exception e) {
                log.error("生产工单用料清单批量新增验证失败: materialListCode={}, error={}", materialListDto.getMaterialListCode(), e.getMessage(), e);
                resultBuilder.addFailure(WorkOrderMaterialListBatchInsertResultVO.WorkOrderMaterialListBatchInsertFailureVO.builder()
                        .materialListCode(materialListDto.getMaterialListCode())
                        .failureReason("验证失败: " + e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            WorkOrderMaterialListBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增生产工单用料清单操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 批量填充关联工单的物料编码和SKU ID，以及BOM相关字段
        populateRelatedWorkOrderAndBomFields(validEntities, materialLists);

        // 第二阶段：执行新增操作
        for (WorkOrderMaterialListEntity entity : validEntities) {
            try {
                // 调用现有的add方法进行新增
                add(entity);
            } catch (Exception e) {
                log.error("生产工单用料清单新增执行失败: materialListCode={}, error={}", entity.getMaterialListCode(), e.getMessage(), e);
                throw new BatchOperationException("生产工单用料清单新增执行失败，用料清单编号：" + entity.getMaterialListCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建成功结果
        return JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderMaterialListBatchUpdateResultVO batchUpdate(WorkOrderMaterialListBatchUpdateDTO dto) {
        List<WorkOrderMaterialListUpdateInsertDTO> materialLists = dto.getMaterialLists();
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的用料清单
        List<String> allMaterialListCodes = materialLists.stream()
                .map(WorkOrderMaterialListUpdateInsertDTO::getMaterialListCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, WorkOrderMaterialListEntity> existingMaterialListMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(allMaterialListCodes)) {
            List<WorkOrderMaterialListEntity> existingMaterialLists = lambdaQuery()
                    .in(WorkOrderMaterialListEntity::getMaterialListCode, allMaterialListCodes)
                    .list();
            existingMaterialListMap = existingMaterialLists.stream()
                    .collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListCode, entity -> entity));

            // 批量查询并填充子物料数据
            populateRelatedMaterialList(existingMaterialLists);
        }

        // 批量校验关联工单是否存在
        List<String> allRelateNumbers = materialLists.stream()
                .map(WorkOrderMaterialListUpdateInsertDTO::getRelateNumber)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        List<String> nonExistentWorkOrders = validateRelateWorkOrdersExist(allRelateNumbers);
        Set<String> nonExistentWorkOrderSet = new HashSet<>(nonExistentWorkOrders);

        // 批量校验BOM是否存在
        List<String> nonExistentBoms = validateBomExists(materialLists);
        Set<String> nonExistentBomSet = new HashSet<>(nonExistentBoms);

        // 批量校验物料编码是否存在
        List<String> allMaterialCodes = materialLists.stream()
                .filter(materialListDto -> CollectionUtils.isNotEmpty(materialListDto.getRelatedMaterialList()))
                .flatMap(materialListDto -> materialListDto.getRelatedMaterialList().stream())
                .map(WorkOrderMaterialListMaterialDTO::getMaterialCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Set<String> nonExistentMaterialCodes = new HashSet<>();
        if (!CollectionUtils.isEmpty(allMaterialCodes)) {
            Set<String> existingMaterialCodes = materialService.listByCodes(new HashSet<>(allMaterialCodes), MaterialEntity::getCode)
                    .keySet();

            // 找出不存在的物料编码
            nonExistentMaterialCodes = allMaterialCodes.stream()
                    .filter(materialCode -> !existingMaterialCodes.contains(materialCode))
                    .collect(Collectors.toSet());
        }

        // 第一阶段：验证所有数据
        List<WorkOrderMaterialListEntity> validEntities = new ArrayList<>();
        for (WorkOrderMaterialListUpdateInsertDTO materialListDto : materialLists) {
            try {
                String materialListCode = materialListDto.getMaterialListCode();

                // 校验用料清单是否存在
                WorkOrderMaterialListEntity existingEntity = existingMaterialListMap.get(materialListCode);
                if (existingEntity == null) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("生产工单用料清单不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 校验关联工单是否存在
                if (nonExistentWorkOrderSet.contains(materialListDto.getRelateNumber())) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("关联的生产工单不存在: " + materialListDto.getRelateNumber())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 校验BOM字段：bomCode和bomVersion必须同时提供或同时为空
                if ((StringUtils.isNotBlank(materialListDto.getOriginNum()) && StringUtils.isBlank(materialListDto.getBomVersion())) ||
                        (StringUtils.isBlank(materialListDto.getOriginNum()) && StringUtils.isNotBlank(materialListDto.getBomVersion()))) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("BOM编码和BOM版本必须同时提供或同时为空")
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                            .build());
                    continue;
                }

                // 校验BOM是否存在
                if (StringUtils.isNotBlank(materialListDto.getOriginNum()) && StringUtils.isNotBlank(materialListDto.getBomVersion())) {
                    String bomKey = new BomCodeVersionPair(materialListDto.getOriginNum(), materialListDto.getBomVersion()).getKey();
                    if (nonExistentBomSet.contains(bomKey)) {
                        resultBuilder.addFailure(WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO.builder()
                                .materialListCode(materialListCode)
                                .failureReason("BOM不存在: " + materialListDto.getOriginNum() + " 版本: " + materialListDto.getBomVersion())
                                .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                .errorCode(RespCodeEnum.DFS_BOM_NOT_FOUND.getMsgCode())
                                .build());
                        continue;
                    }
                }

                // 校验物料编码是否存在
                boolean hasInvalidMaterial = false;
                if (CollectionUtils.isNotEmpty(materialListDto.getRelatedMaterialList())) {
                    for (WorkOrderMaterialListMaterialDTO materialDto : materialListDto.getRelatedMaterialList()) {
                        if (StringUtils.isNotBlank(materialDto.getMaterialCode()) &&
                                nonExistentMaterialCodes.contains(materialDto.getMaterialCode())) {
                            resultBuilder.addFailure(WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO.builder()
                                    .materialListCode(materialListCode)
                                    .failureReason("生产工单用料清单关联的物料不存在: " + materialDto.getMaterialCode())
                                    .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                    .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_NOT_FOUND.getMsgCode())
                                    .build());
                            hasInvalidMaterial = true;
                            break; // 找到第一个无效物料就跳出内层循环
                        }
                    }
                }

                if (hasInvalidMaterial) {
                    continue; // 跳过当前用料清单的处理
                }

                // 转换为实体对象，保留原有ID
                WorkOrderMaterialListEntity entity = JacksonUtil.convertObject(materialListDto, WorkOrderMaterialListEntity.class);
                // 通过materialListCode查找到的现有实体，赋值materialListId避免更新时报错
                entity.setMaterialListId(existingEntity.getMaterialListId());

                validEntities.add(entity);
                resultBuilder.addSuccess(materialListCode);

            } catch (Exception e) {
                log.error("生产工单用料清单批量更新验证失败: materialListCode={}, error={}", materialListDto.getMaterialListCode(), e.getMessage(), e);
                resultBuilder.addFailure(WorkOrderMaterialListBatchUpdateResultVO.WorkOrderMaterialListBatchUpdateFailureVO.builder()
                        .materialListCode(materialListDto.getMaterialListCode())
                        .failureReason("验证失败: " + e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            WorkOrderMaterialListBatchUpdateResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListBatchUpdateResultVO.class);
            throw new BatchOperationException("批量更新生产工单用料清单操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 批量填充关联工单的物料编码和SKU ID，以及BOM相关字段
        populateRelatedWorkOrderAndBomFields(validEntities, materialLists);

        // 第二阶段：执行更新操作
        for (WorkOrderMaterialListEntity entity : validEntities) {
            try {
                // 获取现有实体
                WorkOrderMaterialListEntity existingEntity = existingMaterialListMap.get(entity.getMaterialListCode());

                // 智能合并子物料列表
                if (entity.getRelatedMaterialList() != null) {
                    List<WorkOrderMaterialListMaterialEntity> mergedMaterials = mergeRelatedMaterialList(
                            existingEntity.getRelatedMaterialList(),
                            entity.getRelatedMaterialList()
                    );
                    entity.setRelatedMaterialList(mergedMaterials);
                }

                // 填充现有数据到新对象，保留未更新的字段
                FieldUtil.copyValueTo(existingEntity, entity);

                // 调用现有的update方法进行更新
                update(entity);
            } catch (Exception e) {
                log.error("生产工单用料清单更新执行失败: materialListCode={}, error={}", entity.getMaterialListCode(), e.getMessage(), e);
                throw new BatchOperationException("生产工单用料清单更新执行失败，用料清单编号：" + entity.getMaterialListCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建成功结果
        return JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListBatchUpdateResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderMaterialListBatchDeleteResultVO batchDelete(WorkOrderMaterialListBatchDeleteDTO dto) {
        List<String> allMaterialListCodes = dto.getMaterialListCodes();
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderMaterialListBatchDeleteResultVO.WorkOrderMaterialListBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        Map<String, WorkOrderMaterialListEntity> existingMaterialListMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(allMaterialListCodes)) {
            List<WorkOrderMaterialListEntity> existingMaterialLists = lambdaQuery()
                    .in(WorkOrderMaterialListEntity::getMaterialListCode, allMaterialListCodes)
                    .list();
            existingMaterialListMap = existingMaterialLists.stream()
                    .collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListCode, entity -> entity));
        }

        // 第一阶段：验证所有数据
        List<Integer> validMaterialListIds = new ArrayList<>();
        for (String materialListCode : allMaterialListCodes) {
            try {

                // 校验编号不能为空
                if (StringUtils.isBlank(materialListCode)) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchDeleteResultVO.WorkOrderMaterialListBatchDeleteFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("生产工单用料清单编号不能为空")
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CODE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                // 校验用料清单是否存在
                WorkOrderMaterialListEntity existingEntity = existingMaterialListMap.get(materialListCode);
                if (existingEntity == null) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchDeleteResultVO.WorkOrderMaterialListBatchDeleteFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("生产工单用料清单不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 校验状态是否允许删除（只有创建状态才能删除）
                if (MaterialListStateEnum.CREATED.getCode() != existingEntity.getState()) {
                    resultBuilder.addFailure(WorkOrderMaterialListBatchDeleteResultVO.WorkOrderMaterialListBatchDeleteFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("只有创建状态的生产工单用料清单才能删除")
                            .errorType(BatchOperationErrorType.INVALID_STATE)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_STATE_INVALID.getMsgCode())
                            .build());
                    continue;
                }

                validMaterialListIds.add(existingEntity.getMaterialListId());
                resultBuilder.addSuccess(materialListCode);

            } catch (Exception e) {
                log.error("生产工单用料清单批量删除验证失败: materialListCode={}, error={}", materialListCode, e.getMessage(), e);
                resultBuilder.addFailure(WorkOrderMaterialListBatchDeleteResultVO.WorkOrderMaterialListBatchDeleteFailureVO.builder()
                        .materialListCode(materialListCode)
                        .failureReason("验证失败: " + e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            WorkOrderMaterialListBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除生产工单用料清单操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行删除操作
        for (Integer materialListId : validMaterialListIds) {
            try {
                // 调用现有的delete方法进行删除
                delete(materialListId);
            } catch (Exception e) {
                log.error("生产工单用料清单删除执行失败: materialListId={}, error={}", materialListId, e.getMessage(), e);
                throw new BatchOperationException("生产工单用料清单删除执行失败，用料清单ID：" + materialListId + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建成功结果
        return JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListBatchDeleteResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderMaterialListSyncResultVO sync(List<WorkOrderMaterialListUpdateInsertDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderMaterialListSyncResultVO.WorkOrderMaterialListSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的用料清单
        List<String> allMaterialListCodes = dtos.stream()
                .map(WorkOrderMaterialListUpdateInsertDTO::getMaterialListCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, WorkOrderMaterialListEntity> existingMaterialListMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(allMaterialListCodes)) {
            List<WorkOrderMaterialListEntity> existingMaterialLists = lambdaQuery()
                    .in(WorkOrderMaterialListEntity::getMaterialListCode, allMaterialListCodes)
                    .list();
            existingMaterialListMap = existingMaterialLists.stream()
                    .collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListCode, entity -> entity));

            // 批量查询并填充子物料数据
            populateRelatedMaterialList(existingMaterialLists);
        }

        // 批量校验关联工单是否存在
        List<String> allRelateNumbers = dtos.stream()
                .map(WorkOrderMaterialListUpdateInsertDTO::getRelateNumber)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        List<String> nonExistentWorkOrders = validateRelateWorkOrdersExist(allRelateNumbers);
        Set<String> nonExistentWorkOrderSet = new HashSet<>(nonExistentWorkOrders);

        // 批量校验BOM是否存在
        List<String> nonExistentBoms = validateBomExists(dtos);
        Set<String> nonExistentBomSet = new HashSet<>(nonExistentBoms);

        // 批量校验物料编码是否存在
        List<String> allMaterialCodes = dtos.stream()
                .filter(materialListDto -> CollectionUtils.isNotEmpty(materialListDto.getRelatedMaterialList()))
                .flatMap(materialListDto -> materialListDto.getRelatedMaterialList().stream())
                .map(WorkOrderMaterialListMaterialDTO::getMaterialCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Set<String> nonExistentMaterialCodes = new HashSet<>();
        if (!CollectionUtils.isEmpty(allMaterialCodes)) {
            Set<String> existingMaterialCodes = materialService.listByCodes(new HashSet<>(allMaterialCodes), MaterialEntity::getCode)
                    .keySet();

            // 找出不存在的物料编码
            nonExistentMaterialCodes = allMaterialCodes.stream()
                    .filter(materialCode -> !existingMaterialCodes.contains(materialCode))
                    .collect(Collectors.toSet());
        }

        // 第一阶段：验证所有数据
        for (WorkOrderMaterialListUpdateInsertDTO materialListDto : dtos) {
            try {
                String materialListCode = materialListDto.getMaterialListCode();

                // 校验关联工单是否存在
                if (nonExistentWorkOrderSet.contains(materialListDto.getRelateNumber())) {
                    resultBuilder.addFailure(WorkOrderMaterialListSyncResultVO.WorkOrderMaterialListSyncFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("关联的生产工单不存在: " + materialListDto.getRelateNumber())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 校验BOM字段：bomCode和bomVersion必须同时提供或同时为空
                if ((StringUtils.isNotBlank(materialListDto.getOriginNum()) && StringUtils.isBlank(materialListDto.getBomVersion())) ||
                        (StringUtils.isBlank(materialListDto.getOriginNum()) && StringUtils.isNotBlank(materialListDto.getBomVersion()))) {
                    resultBuilder.addFailure(WorkOrderMaterialListSyncResultVO.WorkOrderMaterialListSyncFailureVO.builder()
                            .materialListCode(materialListCode)
                            .failureReason("BOM编码和BOM版本必须同时提供或同时为空")
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                            .build());
                    continue;
                }

                // 校验BOM是否存在
                if (StringUtils.isNotBlank(materialListDto.getOriginNum()) && StringUtils.isNotBlank(materialListDto.getBomVersion())) {
                    String bomKey = new BomCodeVersionPair(materialListDto.getOriginNum(), materialListDto.getBomVersion()).getKey();
                    if (nonExistentBomSet.contains(bomKey)) {
                        resultBuilder.addFailure(WorkOrderMaterialListSyncResultVO.WorkOrderMaterialListSyncFailureVO.builder()
                                .materialListCode(materialListCode)
                                .failureReason("BOM不存在: " + materialListDto.getOriginNum() + " 版本: " + materialListDto.getBomVersion())
                                .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                .errorCode(RespCodeEnum.DFS_BOM_NOT_FOUND.getMsgCode())
                                .build());
                        continue;
                    }
                }

                // 校验物料编码是否存在
                boolean hasInvalidMaterial = false;
                if (CollectionUtils.isNotEmpty(materialListDto.getRelatedMaterialList())) {
                    for (WorkOrderMaterialListMaterialDTO materialDto : materialListDto.getRelatedMaterialList()) {
                        if (StringUtils.isNotBlank(materialDto.getMaterialCode()) &&
                                nonExistentMaterialCodes.contains(materialDto.getMaterialCode())) {
                            resultBuilder.addFailure(WorkOrderMaterialListSyncResultVO.WorkOrderMaterialListSyncFailureVO.builder()
                                    .materialListCode(materialListCode)
                                    .failureReason("生产工单用料清单关联的物料不存在: " + materialDto.getMaterialCode())
                                    .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                    .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_NOT_FOUND.getMsgCode())
                                    .build());
                            hasInvalidMaterial = true;
                            break; // 找到第一个无效物料就跳出内层循环
                        }
                    }
                }

                if (hasInvalidMaterial) {
                    continue; // 跳过当前用料清单的处理
                }

                // 验证通过，添加到成功列表
                resultBuilder.addSuccess(materialListCode);

            } catch (Exception e) {
                log.error("生产工单用料清单同步验证失败: materialListCode={}, error={}", materialListDto.getMaterialListCode(), e.getMessage(), e);
                resultBuilder.addFailure(WorkOrderMaterialListSyncResultVO.WorkOrderMaterialListSyncFailureVO.builder()
                        .materialListCode(materialListDto.getMaterialListCode())
                        .failureReason("验证失败: " + e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            WorkOrderMaterialListSyncResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListSyncResultVO.class);
            throw new BatchOperationException("同步生产工单用料清单操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行同步操作
        List<String> insertedCodes = new ArrayList<>();
        List<String> updatedCodes = new ArrayList<>();

        for (String materialListCode : resultBuilder.getSuccessCodes()) {
            try {
                WorkOrderMaterialListUpdateInsertDTO materialListDto = dtos.stream()
                        .filter(dto1 -> materialListCode.equals(dto1.getMaterialListCode()))
                        .findFirst()
                        .orElse(null);

                if (materialListDto != null) {
                    boolean isUpdate = existingMaterialListMap.containsKey(materialListCode);

                    if (isUpdate) {
                        // 更新操作
                        WorkOrderMaterialListEntity existingEntity = existingMaterialListMap.get(materialListCode);
                        WorkOrderMaterialListEntity entity = JacksonUtil.convertObject(materialListDto, WorkOrderMaterialListEntity.class);
                        // 通过materialListCode查找到的现有实体，赋值materialListId避免更新时报错
                        entity.setMaterialListId(existingEntity.getMaterialListId());
                        // 填充关联工单的物料编码和SKU ID，以及BOM相关字段
                        populateRelatedWorkOrderAndBomFields(Collections.singletonList(entity), Collections.singletonList(materialListDto));

                        // 智能合并子物料列表
                        if (entity.getRelatedMaterialList() != null) {
                            List<WorkOrderMaterialListMaterialEntity> mergedMaterials = mergeRelatedMaterialList(
                                    existingEntity.getRelatedMaterialList(),
                                    entity.getRelatedMaterialList()
                            );
                            entity.setRelatedMaterialList(mergedMaterials);
                        }

                        // 填充现有数据到新对象，保留未更新的字段
                        FieldUtil.copyValueTo(existingEntity, entity);
                        update(entity);
                        updatedCodes.add(materialListCode);
                    } else {
                        // 新增操作
                        WorkOrderMaterialListEntity entity = JacksonUtil.convertObject(materialListDto, WorkOrderMaterialListEntity.class);
                        // 填充关联工单的物料编码和SKU ID，以及BOM相关字段
                        populateRelatedWorkOrderAndBomFields(Collections.singletonList(entity), Collections.singletonList(materialListDto));
                        // 不传状态，默认生成生效的单据
                        if (entity.getState() != null && entity.getState() == MaterialListStateEnum.CREATED.getCode()) {
                            add(entity);
                        } else {
                            addReleasedOrder(entity);
                        }
                        insertedCodes.add(materialListCode);
                    }
                }
            } catch (Exception e) {
                log.error("生产工单用料清单同步执行失败: materialListCode={}, error={}", materialListCode, e.getMessage(), e);
                throw new BatchOperationException("生产工单用料清单同步执行失败，用料清单编号：" + materialListCode + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建成功结果
        WorkOrderMaterialListSyncResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderMaterialListSyncResultVO.class);
        result.setInsertedCodes(insertedCodes);
        result.setUpdatedCodes(updatedCodes);
        return result;
    }

    @Override
    public WorkOrderMaterialListVO detailV2(WorkOrderMaterialListDetailQueryDTO dto) {
        // 参数校验：编号和ID至少有一个不为空
        if (StringUtils.isBlank(dto.getMaterialListCode()) && dto.getMaterialListId() == null) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CODE_REQUIRED.fmtDes("生产工单用料清单编号和ID至少需要提供一个"));
        }

        WorkOrderMaterialListEntity entity = null;

        // 优先使用编号查询
        if (StringUtils.isNotBlank(dto.getMaterialListCode())) {
            entity = this.lambdaQuery()
                    .eq(WorkOrderMaterialListEntity::getMaterialListCode, dto.getMaterialListCode())
                    .one();
        }
        // 编号为空时使用ID查询
        else if (dto.getMaterialListId() != null) {
            entity = this.lambdaQuery()
                    .eq(WorkOrderMaterialListEntity::getMaterialListId, dto.getMaterialListId())
                    .one();
        }
        // 校验用料清单是否存在
        if (entity == null) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_NOT_FOUND.fmtDes(": " + entity.getMaterialListCode()));
        }
        WorkOrderMaterialListEntity detail = detail(entity.getMaterialListId());
        // 转换为VO
        WorkOrderMaterialListVO vo = JacksonUtil.convertObject(detail, WorkOrderMaterialListVO.class);
        // 根据queryAddition参数查询附加信息
//        List<String> queryAddition = dto.getQueryAddition();
//        if (CollectionUtils.isNotEmpty(queryAddition)) {
//            // 查询关联的物料列表
//            if (queryAddition.contains("relatedMaterialList")) {
//                List<WorkOrderMaterialListMaterialEntity> relatedMaterialList = materialListMaterialService.listMaterialListMaterials(entity.getMaterialListId());
//                vo.setRelatedMaterialList(relatedMaterialList);
//            }
//            // 查询物料字段信息
//            if (queryAddition.contains("materialFields")) {
//                if (StringUtils.isNotBlank(entity.getRelateMaterialCode())) {
//                    MaterialEntity materialEntity = materialService.lambdaQuery()
//                            .eq(MaterialEntity::getCode, entity.getRelateMaterialCode())
//                            .one();
//                    vo.setMaterialFields(JacksonUtil.convertObject(materialEntity, MaterialFieldVO.class));
//                }
//            }
//        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Integer> batchInsertMaterials(WorkOrderMaterialListMaterialBatchInsertDTO dto) {
        List<WorkOrderMaterialListMaterialInsertDTO> materials = dto.getMaterials();
        List<Integer> insertedIds = new ArrayList<>();

        // 参数校验
        if (CollectionUtils.isEmpty(materials)) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_REQUIRED);
        }

        // 批量查询用料清单
        List<String> materialListCodes = materials.stream()
                .map(WorkOrderMaterialListMaterialInsertDTO::getMaterialListCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        if (materialListCodes.size() != materials.stream().map(WorkOrderMaterialListMaterialInsertDTO::getMaterialListCode).filter(StringUtils::isNotBlank).count()) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CODE_REQUIRED.fmtDes("用料清单编号不能为空"));
        }

        Map<String, WorkOrderMaterialListEntity> materialListMap = this.lambdaQuery()
                .in(WorkOrderMaterialListEntity::getMaterialListCode, materialListCodes)
                .list().stream()
                .collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListCode, entity -> entity));

        // 检查是否所有用料清单都存在
        for (String code : materialListCodes) {
            if (!materialListMap.containsKey(code)) {
                throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_NOT_FOUND.fmtDes(": " + code));
            }
        }

        // 批量校验物料编码是否存在
        List<String> allMaterialCodes = materials.stream()
                .flatMap(materialDto -> materialDto.getMaterials().stream())
                .map(WorkOrderMaterialListMaterialInsertDTO.WorkOrderMaterialListMaterials::getMaterialCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(allMaterialCodes)) {
            Set<String> existingMaterialCodes = materialService.listByCodes(new HashSet<>(allMaterialCodes), MaterialEntity::getCode)
                    .keySet();

            // 检查是否所有物料编码都存在
            for (String materialCode : allMaterialCodes) {
                if (!existingMaterialCodes.contains(materialCode)) {
                    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_NOT_FOUND.fmtDes("生产工单用料清单关联的物料不存在: " + materialCode));
                }
            }
        }

        // 批量新增物料行
        for (WorkOrderMaterialListMaterialInsertDTO materialDto : materials) {
            try {
                WorkOrderMaterialListEntity materialListEntity = materialListMap.get(materialDto.getMaterialListCode());

                // 批量处理skuName到skuId的转换
                List<String> skuNames = materialDto.getMaterials().stream()
                        .map(WorkOrderMaterialListMaterialInsertDTO.WorkOrderMaterialListMaterials::getSkuName)
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .collect(Collectors.toList());

                Map<String, Integer> skuNameToIdMap = new HashMap<>();
                if (!CollectionUtils.isEmpty(skuNames)) {
                    List<SkuEntity> skuEntities = skuService.getSkuList(SkuDetailDTO.builder().names(skuNames).build());
                    skuNameToIdMap = skuEntities.stream()
                            .collect(Collectors.toMap(SkuEntity::getSkuName, SkuEntity::getSkuId));

                    // 检查是否所有skuName都找到了对应的skuId
                    for (String skuName : skuNames) {
                        if (!skuNameToIdMap.containsKey(skuName)) {
                            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.fmtDes("未找到对应的特征参数: " + skuName));
                        }
                    }
                }

                // 处理每个物料行
                for (WorkOrderMaterialListMaterialInsertDTO.WorkOrderMaterialListMaterials materialData : materialDto.getMaterials()) {

                    // 处理skuName到skuId的转换
                    Integer finalSkuId = materialData.getSkuId();
                    if (StringUtils.isNotBlank(materialData.getSkuName())) {
                        finalSkuId = skuNameToIdMap.get(materialData.getSkuName());
                    }

                    // 转换为实体对象
                    WorkOrderMaterialListMaterialEntity material = JacksonUtil.convertObject(materialData, WorkOrderMaterialListMaterialEntity.class);
                    material.setSkuId(Objects.isNull(finalSkuId) ? 0 : finalSkuId); // 设置转换后的skuId
                    material.setMaterialListId(materialListEntity.getMaterialListId());
                    material.setMaterialListCode(materialDto.getMaterialListCode());

                    // 设置默认值
                    if (material.getBomNumerator() == null) {
                        material.setBomNumerator(BigDecimal.ONE);
                    }
                    if (material.getBomDenominator() == null) {
                        material.setBomDenominator(BigDecimal.ONE);
                    }
                    if (material.getSubType() == null) {
                        material.setSubType(BomItemTypeEnum.ORDINARY_PARTS.getCode()); // 默认为标准件
                    }
                    // 调用物料行服务进行新增
                    materialListMaterialService.save(material);
                    insertedIds.add(material.getId());
                }

            } catch (Exception e) {
                log.error("批量新增生产工单用料清单物料行失败: materialListCode={}, error={}", materialDto.getMaterialListCode(), e.getMessage(), e);
                throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.fmtDes("新增物料行失败: " + e.getMessage()));
            }
        }

        return insertedIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Integer> batchUpdateMaterials(WorkOrderMaterialListMaterialBatchUpdateDTO dto) {
        List<WorkOrderMaterialListMaterialUpdateDTO> materials = dto.getMaterials();
        List<Integer> updatedIds = new ArrayList<>();

        // 参数校验
        if (CollectionUtils.isEmpty(materials)) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_REQUIRED.fmtDes("物料行列表不能为空"));
        }

        // 批量查询用料清单
        List<String> materialListCodes = materials.stream()
                .map(WorkOrderMaterialListMaterialUpdateDTO::getMaterialListCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        if (materialListCodes.size() != materials.stream().map(WorkOrderMaterialListMaterialUpdateDTO::getMaterialListCode).filter(StringUtils::isNotBlank).count()) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CODE_REQUIRED.fmtDes("生产工单用料清单编号不能为空"));
        }

        Map<String, WorkOrderMaterialListEntity> materialListMap = this.lambdaQuery()
                .in(WorkOrderMaterialListEntity::getMaterialListCode, materialListCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListCode, entity -> entity));

        // 检查是否所有用料清单都存在
        for (String code : materialListCodes) {
            if (!materialListMap.containsKey(code)) {
                throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_NOT_FOUND.fmtDes(": " + code));
            }
        }

        // 批量校验物料编码是否存在（只校验非空的物料编码）
        List<String> allMaterialCodes = materials.stream()
                .flatMap(materialDto -> materialDto.getMaterials().stream())
                .map(WorkOrderMaterialListMaterialUpdateDTO.WorkOrderMaterialListMaterials::getMaterialCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(allMaterialCodes)) {
            Set<String> existingMaterialCodes = materialService.listByCodes(new HashSet<>(allMaterialCodes), MaterialEntity::getCode)
                    .keySet();

            // 检查是否所有物料编码都存在
            for (String materialCode : allMaterialCodes) {
                if (!existingMaterialCodes.contains(materialCode)) {
                    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_NOT_FOUND.fmtDes("生产工单用料清单关联的物料不存在: " + materialCode));
                }
            }
        }

        // 批量更新物料行
        for (WorkOrderMaterialListMaterialUpdateDTO materialDto : materials) {
            try {
                WorkOrderMaterialListEntity materialListEntity = materialListMap.get(materialDto.getMaterialListCode());

                // 批量查询现有的物料行数据
                List<Integer> materialIds = materialDto.getMaterials().stream()
                        .map(WorkOrderMaterialListMaterialUpdateDTO.WorkOrderMaterialListMaterials::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (materialIds.size() != materialDto.getMaterials().size()) {
                    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_ID_REQUIRED.fmtDes("物料行ID不能为空"));
                }

                Map<Integer, WorkOrderMaterialListMaterialEntity> oldMaterialMap = materialListMaterialService.listByIds(materialIds)
                        .stream()
                        .collect(Collectors.toMap(WorkOrderMaterialListMaterialEntity::getId, entity -> entity));

                // 检查是否所有物料行都存在
                for (Integer materialId : materialIds) {
                    if (!oldMaterialMap.containsKey(materialId)) {
                        throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_NOT_FOUND.fmtDes("物料行不存在，ID: " + materialId));
                    }
                }

                // 批量处理skuName到skuId的转换
                List<String> skuNames = materialDto.getMaterials().stream()
                        .map(WorkOrderMaterialListMaterialUpdateDTO.WorkOrderMaterialListMaterials::getSkuName)
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .collect(Collectors.toList());

                Map<String, Integer> skuNameToIdMap = new HashMap<>();
                if (!CollectionUtils.isEmpty(skuNames)) {
                    List<SkuEntity> skuEntities = skuService.getSkuList(SkuDetailDTO.builder().names(skuNames).build());
                    skuNameToIdMap = skuEntities.stream()
                            .collect(Collectors.toMap(SkuEntity::getSkuName, SkuEntity::getSkuId));

                    // 检查是否所有skuName都找到了对应的skuId
                    for (String skuName : skuNames) {
                        if (!skuNameToIdMap.containsKey(skuName)) {
                            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.fmtDes("未找到对应的特征参数: " + skuName));
                        }
                    }
                }

                // 处理每个物料行
                for (WorkOrderMaterialListMaterialUpdateDTO.WorkOrderMaterialListMaterials materialData : materialDto.getMaterials()) {
                    WorkOrderMaterialListMaterialEntity oldMaterial = oldMaterialMap.get(materialData.getId());

                    // 处理skuName到skuId的转换
                    Integer finalSkuId = materialData.getSkuId();
                    if (StringUtils.isNotBlank(materialData.getSkuName())) {
                        finalSkuId = skuNameToIdMap.get(materialData.getSkuName());
                    }

                    // 转换为实体对象
                    WorkOrderMaterialListMaterialEntity material = JacksonUtil.convertObject(materialData, WorkOrderMaterialListMaterialEntity.class);
                    material.setSkuId(Objects.isNull(finalSkuId) ? 0 : finalSkuId); // 设置转换后的skuId
                    material.setMaterialListId(materialListEntity.getMaterialListId());
                    material.setMaterialListCode(materialDto.getMaterialListCode());
                    // 填充现有数据到新对象，保留未更新的字段
                    FieldUtil.copyValueTo(oldMaterial, material);

                    // 调用物料行服务进行更新
                    materialListMaterialService.updateById(material);
                    updatedIds.add(material.getId());
                }

            } catch (Exception e) {
                log.error("批量更新生产工单用料清单物料行失败: materialListCode={}, error={}", materialDto.getMaterialListCode(), e.getMessage(), e);
                throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR.fmtDes("更新物料行失败: " + e.getMessage()));
            }
        }

        return updatedIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Integer> batchDeleteMaterials(WorkOrderMaterialListMaterialBatchDeleteDTO dto) {
        List<Integer> materialIds = dto.getMaterialIds();
        List<Integer> deletedIds = new ArrayList<>();

        // 参数校验
        if (CollectionUtils.isEmpty(materialIds)) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_ID_REQUIRED);
        }

        // 批量删除物料行
        for (Integer materialId : materialIds) {
            try {
                // 校验ID不能为空
                if (materialId == null) {
                    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_MATERIAL_ID_REQUIRED);
                }

                // 调用物料行服务进行删除
                materialListMaterialService.removeById(materialId);
                deletedIds.add(materialId);
            } catch (Exception e) {
                log.error("批量删除生产工单用料清单物料行失败: materialId={}, error={}", materialId, e.getMessage(), e);
                throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_VALIDATION_ERROR);
            }
        }

        return deletedIds;
    }

    @Override
    public Long exportTaskV2(WorkOrderMaterialExportReq queryDTO, String username) {
        DataExportParam<MaterialListSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.WORK_ORDER_MATERIAL_LIST_EXPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.WORK_ORDER_MATERIAL_LIST_EXPORT.name());
        dataExportParam.setCreateUserCode(username);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(QueryDTO.class.getName(), queryDTO);
        parameters.put("cleanSheetNames", "数据源");
        parameters.put("templateId", queryDTO.getTemplateId());
        parameters.put("templateSheetName", "数据源");
        dataExportParam.setParameters(parameters);
        return excelService.doExport(dataExportParam, WorkOrderMaterialListExportV2Handler.class);
    }

    @Override
    public void batchUpdateState(BatchChangeStateDTO batchChangeStateDTO, String username) {
        List<WorkOrderMaterialListEntity> list = this.getDetailByIds(batchChangeStateDTO.getIds());
        if (org.springframework.util.CollectionUtils.isEmpty(list)) {
            return;
        }
        // 改状态时，要求状态都是一样的才能改
        long stateCount = list.stream().map(WorkOrderMaterialListEntity::getState).distinct().count();
        if (stateCount > 1) {
            throw new ResponseException(RespCodeEnum.MUST_BE_IN_THE_SAME_STATE_TO_MODIFY);
        }
        Integer preState = list.get(0).getState();
        Integer newState = batchChangeStateDTO.getState();
        if (preState.equals(newState)) {
            return;
        }
        // 不可直接从创建状态改成完成状态
        if (Objects.equals(OrderStateEnum.CREATED.getCode(), preState)
                && Objects.equals(OrderStateEnum.FINISHED.getCode(), newState)) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CANNOT_MODIFY_FROM_CREATE_TO_COMPLETE);
        }
        // 不可直接从创建状态改为取消状态
        //if (Objects.equals(OrderStateEnum.CREATED.getCode(), preState)
        //        && Objects.equals(OrderStateEnum.CANCELED.getCode(), newState)) {
        //    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CANNOT_MODIFY_FROM_CREATE_TO_CANCEL);
        //}
        // 不可直接从完成状态改为取消状态
        //if (Objects.equals(OrderStateEnum.FINISHED.getCode(), preState)
        //        && Objects.equals(OrderStateEnum.CANCELED.getCode(), newState)) {
        //    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CANNOT_MODIFY_FROM_FINISHED_TO_CANCEL);
        //}
        // 状态变更必须是从小到大
        //if (newState < preState) {
        //    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_INVALID_STATE_TRANSITION);
        //}
        // 不可以从生效状态改为关闭状态
        //if (Objects.equals(OrderStateEnum.RELEASED.getCode(), preState)
        //        && Objects.equals(OrderStateEnum.CLOSED.getCode(), newState)) {
        //    throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CANNOT_MODIFY_FROM_RELEASED_TO_CLOSED);
        //}
        //开启审批后不可直接将创建状态改为生效
        boolean enableApproval = approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER_MATERIAL_LIST.getCode());
        if (enableApproval
                && Objects.equals(OrderStateEnum.CREATED.getCode(), preState)
                && Objects.equals(OrderStateEnum.RELEASED.getCode(), newState)) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CANNOT_MODIFY_FROM_CREATE_TO_EFFECTIVE_AFTER_APPROVAL);
        }

        for (WorkOrderMaterialListEntity entity : list) {
            entity.setState(newState);
            this.update(entity);
        }
    }

    private List<WorkOrderMaterialListEntity> getDetailByIds(List<Integer> ids) {
        List<WorkOrderMaterialListEntity> workOrderMaterialListEntityList = new ArrayList<>();
        ids.forEach(integer -> {
            workOrderMaterialListEntityList.add(this.detail(integer));
        });
        return workOrderMaterialListEntityList;
    }

}
