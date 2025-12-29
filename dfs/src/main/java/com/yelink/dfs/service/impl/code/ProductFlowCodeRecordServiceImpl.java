package com.yelink.dfs.service.impl.code;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.BarcodeFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.constant.code.ProductFlowCodeQualityStateEnum;
import com.yelink.dfs.constant.code.ScannerQualityStateEnum;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.constant.defect.DealEnum;
import com.yelink.dfs.constant.defect.WorkOrderUnqualifiedSourceEnum;
import com.yelink.dfs.constant.model.FacilitiesCountTypeEnum;
import com.yelink.dfs.constant.product.CraftProcedureInspectMethodEnum;
import com.yelink.dfs.constant.product.InspectTriggerConditionEnum;
import com.yelink.dfs.constant.product.MaterialInspectMethodEnum;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.code.MaterialReplaceEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordExtendEntity;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.code.dto.CodeTargetRecordExportDTO;
import com.yelink.dfs.entity.code.dto.DeviceInformationDTO;
import com.yelink.dfs.entity.code.dto.DeviceInformationExportDTO;
import com.yelink.dfs.entity.code.dto.FeedRecordExportDTO;
import com.yelink.dfs.entity.code.dto.FlowCodeRecordExportDTO;
import com.yelink.dfs.entity.code.dto.MaintainRecordExportDTO;
import com.yelink.dfs.entity.code.dto.ProcedureCardDTO;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeInfromationDTO;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeRecordImportDTO;
import com.yelink.dfs.entity.code.dto.TraceReportDTO;
import com.yelink.dfs.entity.code.dto.UnqualifiedExportDTO;
import com.yelink.dfs.entity.code.dto.WorkOrderProcedureProcessDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderWrapperDTO;
import com.yelink.dfs.entity.order.vo.WorkOrderTraceBarcodeVO;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.dto.CheckInspectSchemeDTO;
import com.yelink.dfs.entity.screen.dto.FacilitiesDTO;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.code.MaterialReplaceMapper;
import com.yelink.dfs.mapper.code.ProductFlowCodeRecordMapper;
import com.yelink.dfs.mapper.feed.FeedRecordMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderDayCountMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordQueryDTO;
import com.yelink.dfs.open.v2.code.vo.ProductFlowCodeRecordVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.code.CodeRelevanceService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordExtendService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.UnqualifiedCommonService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.MaterialInspectMethodService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.FeedOperationTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.FeedStateEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.ExportBillBatchDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import com.yelink.dfscommon.entity.common.ExcelExportTemplateSetDTO;
import com.yelink.dfscommon.entity.dfs.UnqualifiedMaintainCountResultEntity;
import com.yelink.dfscommon.entity.dfs.barcode.RecordDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelDeleteRowUtils;
import com.yelink.dfscommon.utils.ExcelManageUtils;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.PageData;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.dfscommon.utils.PdfUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author yangyang
 * @Description 生产流水码记录
 * @Date 2022/3/31 14:40
 */
@Slf4j
@Service
public class ProductFlowCodeRecordServiceImpl extends ServiceImpl<ProductFlowCodeRecordMapper, ProductFlowCodeRecordEntity> implements ProductFlowCodeRecordService {

    @Autowired
    @Lazy
    private ProductionLineService productionLineService;
    @Autowired
    private FacilitiesService facilitiesService;
    @Autowired
    private CraftProcedureService craftProcedureService;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;
    @Autowired
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Autowired
    private CodeTargetRecordService codeTargetRecordService;
    @Autowired
    private ProductFlowCodeService productFlowCodeService;
    @Autowired
    private MaintainRecordService maintainRecordService;
    @Resource
    private FeedRecordMapper feedRecordMapper;
    @Resource
    private MaterialReplaceMapper materialReplaceMapper;
    @Autowired
    private ProductFlowCodeRecordMapper productFlowCodeRecordMapper;
    @Autowired
    private CodeRelevanceService codeRelevanceService;
    @Autowired
    private IndicatorService indicatorService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Autowired
    private TargetDictService targetDictService;
    @Autowired
    private ModelUploadFileService modelUploadFileService;
    @Autowired
    private FastDfsClientService fastDfsClientService;
    @Autowired
    private UnqualifiedCommonService unqualifiedCommonService;
    @Autowired
    private RecordWorkOrderDayCountMapper recordWorkOrderDayCountMapper;
    @Autowired
    private ExtProductOrderInterface extProductOrderInterface;
    @Autowired
    private RecordWorkOrderUnqualifiedMapper recordWorkOrderUnqualifiedMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private BaseTypeService baseTypeService;
    @Autowired
    private CodeReportService codeReportService;
    @Autowired
    private BusinessConfigValueService businessConfigValueService;
    @Autowired
    private MaterialInspectMethodService materialInspectMethodService;
    @Autowired
    private WorkPropertise workPropertise;
    @Autowired
    private ReportLineService reportLineService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private ProductFlowCodeRecordExtendService codeRecordExtendService;
    @Resource
    private OrderWorkOrderService orderWorkOrderService;

    @Override
    public Page<ProductFlowCodeRecordEntity> list(CodeRecordSelectDTO codeRecordSelectDTO) {
        if (codeRecordSelectDTO.getCurrentPage() != null) {
            codeRecordSelectDTO.setCurrent(codeRecordSelectDTO.getCurrentPage());
        }
        Page<ProductFlowCodeRecordEntity> page = codeRecordSelectDTO.limitPage(ProductFlowCodeRecordEntity.class);
        List<String> workOrderNumbers = null;
        if(StringUtils.isNotEmpty(codeRecordSelectDTO.getWorkCenterId())) {
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderService.buildWrapper(workOrderWrapper, WorkOrderWrapperDTO.builder()
                    .workCenterIds(codeRecordSelectDTO.getWorkCenterId())
                    .procedureIds(null)
                    .build()
            );
            List<WorkOrderEntity> workOrderEntities = workOrderService.list(workOrderWrapper);
            if (CollectionUtils.isEmpty(workOrderEntities)) {
                return page;
            }
            workOrderNumbers = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        }
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getRelationNumber, codeRecordSelectDTO.getRelationNumber());
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getProductOrderNumber, codeRecordSelectDTO.getProductOrderNumber());
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getProductFlowCode, codeRecordSelectDTO.getProductFlowCode());
        wrapper.in(!CollectionUtils.isEmpty(workOrderNumbers), ProductFlowCodeRecordEntity::getRelationNumber, workOrderNumbers);
        wrapper.in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getType()), ProductFlowCodeRecordEntity::getType,codeRecordSelectDTO.getType());
        wrapper.in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getFacId()), ProductFlowCodeRecordEntity::getFacId, codeRecordSelectDTO.getFacId());
        wrapper.in(StringUtils.isNotBlank(codeRecordSelectDTO.getFacIds()), ProductFlowCodeRecordEntity::getFacId, StringUtils.isNotBlank(codeRecordSelectDTO.getFacIds()) ? Arrays.stream(codeRecordSelectDTO.getFacIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null);
        wrapper.in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getLineId()), ProductFlowCodeRecordEntity::getLineId, codeRecordSelectDTO.getLineId());
        wrapper.in(StringUtils.isNotBlank(codeRecordSelectDTO.getLineIds()), ProductFlowCodeRecordEntity::getLineId, StringUtils.isNotBlank(codeRecordSelectDTO.getLineIds()) ? Arrays.stream(codeRecordSelectDTO.getLineIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null);
        wrapper.ge(codeRecordSelectDTO.getStartId()!=null,ProductFlowCodeRecordEntity::getId,codeRecordSelectDTO.getStartId());
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getMaterialCode, codeRecordSelectDTO.getMaterialCode());
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getMaterialName, codeRecordSelectDTO.getMaterialName());
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getState, codeRecordSelectDTO.getState());
        WrapperUtil.eq(wrapper, ProductFlowCodeRecordEntity::getIsMaintain, codeRecordSelectDTO.getIsMaintain());
        if (StringUtils.isNotBlank(codeRecordSelectDTO.getProdureName()) || StringUtils.isNotEmpty(codeRecordSelectDTO.getFinalProcedureIds())) {
            List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.lambdaQuery()
                    .like(StringUtils.isNotBlank(codeRecordSelectDTO.getProdureName()), CraftProcedureEntity::getProcedureName, codeRecordSelectDTO.getProdureName())
                    .in(StringUtils.isNotEmpty(codeRecordSelectDTO.getFinalProcedureIds()), CraftProcedureEntity::getProcedureId, StringUtils.isNotEmpty(codeRecordSelectDTO.getFinalProcedureIds()) ? Arrays.stream(codeRecordSelectDTO.getFinalProcedureIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null)
                    .list();
            if (CollectionUtils.isEmpty(craftProcedureEntityList)) {
                return page;
            }
            wrapper.in(ProductFlowCodeRecordEntity::getProdureId, craftProcedureEntityList.stream().map(CraftProcedureEntity::getId).collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(codeRecordSelectDTO.getSaleOrderNumber())) {
            List<String> list = workOrderService.lambdaQuery().eq(WorkOrderEntity::getSaleOrderNumber, codeRecordSelectDTO.getSaleOrderNumber())
                    .list()
                    .stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(list)) {
                return page;
            }
            wrapper.in(ProductFlowCodeRecordEntity::getRelationNumber, list);
        }
        if (StringUtils.isNotBlank(codeRecordSelectDTO.getBatch())) {
            List<ProductFlowCodeEntity> productFlowCodeEntities = productFlowCodeService.lambdaQuery().like(ProductFlowCodeEntity::getBatch, codeRecordSelectDTO.getBatch()).list();
            if (CollectionUtils.isEmpty(productFlowCodeEntities)) {
                return page;
            }
            List<String> productFlowCodes = productFlowCodeEntities.stream().map(ProductFlowCodeEntity::getProductFlowCode).collect(Collectors.toList());
            wrapper.in(ProductFlowCodeRecordEntity::getProductFlowCode, productFlowCodes);
        }
        if (StringUtils.isNotBlank(codeRecordSelectDTO.getReportByName())) {
            List<String> usernames = sysUserService.listKeyword(codeRecordSelectDTO.getReportByName()).stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(usernames)) {
                return page;
            }
            wrapper.in(ProductFlowCodeRecordEntity::getReportBy, usernames);
        }
        //时间
        WrapperUtil.between(wrapper, ProductFlowCodeRecordEntity::getReportTime, codeRecordSelectDTO.getStartTime(), codeRecordSelectDTO.getEndTime());
        wrapper.orderByDesc(ProductFlowCodeRecordEntity::getReportTime)
                .orderByDesc(ProductFlowCodeRecordEntity::getId);
        if (codeRecordSelectDTO.getCurrentPage() == null || codeRecordSelectDTO.getSize() == null) {
            codeRecordSelectDTO.setCurrentPage(1);
            codeRecordSelectDTO.setSize(1000000);
        }
        // 补报
        Boolean supplementaryReport = codeRecordSelectDTO.getSupplementaryReport();
        if (supplementaryReport != null) {
            List<Integer> supplementaryReportRecordIds = codeRecordExtendService.lambdaQuery().select(ProductFlowCodeRecordExtendEntity::getCodeRecordId)
                    .eq(ProductFlowCodeRecordExtendEntity::getSupplementaryReport, true)
                    .list().stream().map(ProductFlowCodeRecordExtendEntity::getCodeRecordId).collect(Collectors.toList());
            if (Boolean.TRUE.equals(supplementaryReport)) {
                // 查补报记录
                if (CollectionUtils.isEmpty(supplementaryReportRecordIds)) {
                    return page;
                } else {
                    wrapper.in(ProductFlowCodeRecordEntity::getId, supplementaryReportRecordIds);
                }
            } else {
                // 查正常记录
                wrapper.notIn(!CollectionUtils.isEmpty(supplementaryReportRecordIds), ProductFlowCodeRecordEntity::getId, supplementaryReportRecordIds);
            }
        }
        this.page(page, wrapper);
        List<ProductFlowCodeRecordEntity> records = page.getRecords();
        showStateAndNameBatch(records);
        page.setRecords(records);
        return page;
    }


    @Override
    public ProductFlowCodeRecordEntity getDetailById(Integer id) {
        ProductFlowCodeRecordEntity productFlowCodeRecordEntity = this.getById(id);
        showStateAndName(productFlowCodeRecordEntity);
        return productFlowCodeRecordEntity;
    }

    @Override
    public ProductFlowCodeRecordEntity getSimpleDetailById(Integer id) {
        ProductFlowCodeRecordEntity productFlowCodeRecordEntity = this.getById(id);
        showStateAndName(productFlowCodeRecordEntity);
        return productFlowCodeRecordEntity;
    }

    @Deprecated
    @Override
    public void exportExcel(String workOrder, String startTime, String endTime, String productFlowCode, Integer facName, HttpServletResponse response) throws IOException {
        List<ProductFlowCodeRecordEntity> list = productFlowCodeRecordMapper.selectListDetail(workOrder, startTime, endTime, productFlowCode, facName);
        if (list.size() > 100000) {
            throw new ResponseException("数据过大，请增加筛选条件");
        }
        if (!CollectionUtils.isEmpty(list)) {
            List<ProductFlowCodeRecordImportDTO> dtos = JSONArray.parseArray(JSONObject.toJSONString(list), ProductFlowCodeRecordImportDTO.class);
            EasyExcelUtil.export(response, null, null, dtos, ProductFlowCodeRecordImportDTO.class);
        }
    }

    @Override
    public List<FacilitiesDTO> getFacList() {
        List<FacilitiesDTO> facilitiesDTOList = new ArrayList<>();
        List<FacilitiesEntity> facilitiesEntityList = facilitiesService.getAllFac();
        if (!CollectionUtils.isEmpty(facilitiesEntityList)) {
            for (FacilitiesEntity facilitiesEntity : facilitiesEntityList) {
                facilitiesDTOList.add(FacilitiesDTO.builder().fid(facilitiesEntity.getFid())
                        .fname(facilitiesEntity.getFname()).build());
            }
        } else {
            facilitiesDTOList = new ArrayList<>();
        }
        return facilitiesDTOList;
    }

    private void showStateAndName(ProductFlowCodeRecordEntity recordEntity) {
        //产线名称
        ProductionLineEntity lineEntity = productionLineService.getById(recordEntity.getLineId());
        if (lineEntity != null) {
            recordEntity.setLineName(lineEntity.getName());
        }
        //工位名称
        FacilitiesEntity fac = facilitiesService.getById(recordEntity.getFacId());
        if (fac != null) {
            recordEntity.setFacName(fac.getFname());
        }
        //工序名称
        CraftProcedureEntity craftProcedure = craftProcedureService.getById(recordEntity.getProdureId());
        if (craftProcedure != null) {
            recordEntity.setProdureName(craftProcedure.getProcedureName());
            recordEntity.setProcedureName(craftProcedure.getProcedureName());
            recordEntity.setProcedureAlias(craftProcedure.getAlias());
        }
        //类型名称
        recordEntity.setTypeName(ProductFlowCodeTypeEnum.getNameByCode(recordEntity.getType()));

        //状态名称
        recordEntity.setStateName(ProductFlowCodeRecordStateEnum.getNameByCode(recordEntity.getState()));
        // 质量状态
        if (Boolean.TRUE.equals(recordEntity.getIsReport())) {
            recordEntity.setQualityState(ScannerQualityStateEnum.QUALIFIED.getCode());
        } else {
            recordEntity.setQualityState(ScannerQualityStateEnum.UNQUALIFIED.getCode());
        }
        // 获取关联批次
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.lambdaQuery().eq(ProductFlowCodeEntity::getProductFlowCode, recordEntity.getProductFlowCode()).one();
        if (Objects.nonNull(productFlowCodeEntity)) {
            recordEntity.setBatch(productFlowCodeEntity.getBatch());
        }
        recordEntity.setQualityStateName(ScannerQualityStateEnum.getNameByCode(recordEntity.getQualityState()));
        if (StringUtils.isNotBlank(recordEntity.getReportBy())) {
            List<String> userNames = Arrays.stream(recordEntity.getReportBy().split(Constant.SEP)).collect(Collectors.toList());
            recordEntity.setReportByName(sysUserService.getNicknamesByUsernames(userNames));
        }
        // 扩展信息
        recordEntity.setCodeRecordExtendEntity(codeRecordExtendService.getEntity(recordEntity.getId()));
    }

    private void showStateAndNameBatch(List<ProductFlowCodeRecordEntity> recordEntityList) {
        if(CollectionUtils.isEmpty(recordEntityList)){
            return;
        }
        Set<Integer> productionLineIds = new HashSet<>();
        Set<Integer> fids = new HashSet<>();
        Set<Integer>  craftProcedureIds = new HashSet<>();
        Set<String>  productFlowCodeCodes = new HashSet<>();
        List<Integer> codeRecordExtendIds = new ArrayList<>();
        Set<String> names = new HashSet<>();
        Set<String> relationNumbers = new HashSet<>();
        for(ProductFlowCodeRecordEntity productFlowCodeRecordEntity:recordEntityList){
            productionLineIds.add(productFlowCodeRecordEntity.getLineId());
            fids.add(productFlowCodeRecordEntity.getFacId());
            craftProcedureIds.add(productFlowCodeRecordEntity.getProdureId());
            productFlowCodeCodes.add(productFlowCodeRecordEntity.getProductFlowCode());
            codeRecordExtendIds.add(productFlowCodeRecordEntity.getId());
            if(StringUtils.isNotBlank(productFlowCodeRecordEntity.getReportBy())) {
                names.addAll(Arrays.asList(productFlowCodeRecordEntity.getReportBy().split(Constant.SEP)));
            }
            relationNumbers.add(productFlowCodeRecordEntity.getRelationNumber());
        }
        //制造单元
        Map<Integer,ProductionLineEntity> lineEntityMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(productionLineIds)){
            lineEntityMap = productionLineService.lambdaQuery().in(ProductionLineEntity::getProductionLineId,productionLineIds).list()
           .stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId,Function.identity()));
        }
        //工位
        Map<Integer,FacilitiesEntity> facilitiesEntityMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(fids)){
            facilitiesEntityMap=facilitiesService.lambdaQuery().in(FacilitiesEntity::getFid,fids).list()
                    .stream().collect(Collectors.toMap(FacilitiesEntity::getFid,Function.identity()));
        }
        //工艺工序
        Map<Integer,CraftProcedureEntity> craftProcedureEntityMap= new HashMap<>();
        if(!CollectionUtils.isEmpty(craftProcedureIds)){
            craftProcedureEntityMap=craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getId,craftProcedureIds).list()
                    .stream().collect(Collectors.toMap(CraftProcedureEntity::getId,Function.identity()));
        }
        //流水码
        Map<String,ProductFlowCodeEntity> productFlowCodeEntityMap= new HashMap<>();
        if(!CollectionUtils.isEmpty(productFlowCodeCodes)){
            productFlowCodeEntityMap=productFlowCodeService.lambdaQuery().in(ProductFlowCodeEntity::getProductFlowCode,productFlowCodeCodes).list()
                    .stream().collect(Collectors.toMap(ProductFlowCodeEntity::getProductFlowCode,Function.identity()));
        }
        //扩展表
        Map<Integer,ProductFlowCodeRecordExtendEntity> recordExtendEntityMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(codeRecordExtendIds)){
            recordExtendEntityMap=codeRecordExtendService.lambdaQuery().in(ProductFlowCodeRecordExtendEntity::getCodeRecordId,codeRecordExtendIds).list()
                    .stream().collect(Collectors.toMap(ProductFlowCodeRecordExtendEntity::getCodeRecordId,Function.identity()));
        }
        //工单和工作中心
        Map<String, WorkOrderEntity> workOrderNumberEntityMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(relationNumbers)) {
            List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, relationNumbers).list();
            workOrderService.showWorkOrdersExtraName(workOrderEntities, ShowExtraNameDTO.builder().procedure(true).build());
             workOrderNumberEntityMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        }
        //用户名
        Map<String,String> nameMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(names)){
            nameMap = sysUserService.getUserNameNickMap(names);
        }

        for(ProductFlowCodeRecordEntity recordEntity:recordEntityList){
            //产线名称
            ProductionLineEntity lineEntity = lineEntityMap.get(recordEntity.getLineId());
            if (lineEntity != null) {
                recordEntity.setLineName(lineEntity.getName());
            }
            //工位名称
            FacilitiesEntity fac = facilitiesEntityMap.get(recordEntity.getFacId());
            if (fac != null) {
                recordEntity.setFacName(fac.getFname());
            }
            //工序名称
            CraftProcedureEntity craftProcedure = craftProcedureEntityMap.get(recordEntity.getProdureId());
            if (craftProcedure != null) {
                recordEntity.setProdureName(craftProcedure.getProcedureName());
                recordEntity.setProcedureName(craftProcedure.getProcedureName());
                recordEntity.setProcedureAlias(craftProcedure.getAlias());
                recordEntity.setCraftProcedureVO(JacksonUtil.convertObject(craftProcedure, CraftProcedureVO.class));
            }
            //类型名称
            recordEntity.setTypeName(ProductFlowCodeTypeEnum.getNameByCode(recordEntity.getType()));

            //状态名称
            recordEntity.setStateName(ProductFlowCodeRecordStateEnum.getNameByCode(recordEntity.getState()));
            // 质量状态
            if (Boolean.TRUE.equals(recordEntity.getIsReport())) {
                recordEntity.setQualityState(ScannerQualityStateEnum.QUALIFIED.getCode());
            } else {
                recordEntity.setQualityState(ScannerQualityStateEnum.UNQUALIFIED.getCode());
            }

            // 获取关联批次
            ProductFlowCodeEntity productFlowCodeEntity =productFlowCodeEntityMap.get(recordEntity.getProductFlowCode());
            if (Objects.nonNull(productFlowCodeEntity)) {
                recordEntity.setBatch(productFlowCodeEntity.getBatch());
            }
            recordEntity.setQualityStateName(ScannerQualityStateEnum.getNameByCode(recordEntity.getQualityState()));
            // 扩展信息
            if(recordExtendEntityMap.get(recordEntity.getId())==null){
                recordEntity.setCodeRecordExtendEntity(ProductFlowCodeRecordExtendEntity.builder()
                        .codeRecordId(recordEntity.getId())
                        .supplementaryReport(false)
                        .build());
            }else {
                recordEntity.setCodeRecordExtendEntity(recordExtendEntityMap.get(recordEntity.getId()));
            }
            //真实姓名
            if (StringUtils.isNotBlank(recordEntity.getReportBy())) {
                List<String> userNames = Arrays.stream(recordEntity.getReportBy().split(Constant.SEP)).collect(Collectors.toList());
                List<String> userNickNames = new ArrayList<>();
                for(String userName:userNames){
                    userNickNames.add(nameMap.get(userName));
                }
                recordEntity.setReportByName(userNickNames.stream().collect(Collectors.joining(Constant.SEP)));
            }
            WorkOrderEntity workOrder = workOrderNumberEntityMap.get(recordEntity.getRelationNumber());
            if(workOrder != null) {
                recordEntity.setWorkCenterId(workOrder.getWorkCenterId());
                recordEntity.setWorkCenterName(workOrder.getWorkCenterName());
                recordEntity.setSaleOrderNumber(workOrder.getSaleOrderNumber());
            }
        }
    }

    /**
     * 统计工单不同工位的扫码数
     *
     * @param workOrderNumber
     * @param type
     * @return
     */
    @Override
    public Double getReportCount(String workOrderNumber, String type) {
        //统计扫码数
        Double count = null;
        if (Constant.REPORT_LINE.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .eq(CodeReportEntity::getRelationNumber, workOrderNumber).eq(CodeReportEntity::getIsReport, true).count());
        } else if (Constant.INPUT_RECORD.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .eq(CodeReportEntity::getRelationNumber, workOrderNumber).eq(CodeReportEntity::getIsInput, true).count());
        } else if (Constant.UNQUALIFIED_LINE.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .eq(CodeReportEntity::getRelationNumber, workOrderNumber).eq(CodeReportEntity::getIsUnqualified, true).count());
        } else if (Constant.FIRST_UNQUALIFIED.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .eq(CodeReportEntity::getRelationNumber, workOrderNumber).eq(CodeReportEntity::getIsFirstUnqualified, true).count());
        }
        return count;
    }

    /**
     * 统计工单不同工位的扫码数
     *
     * @param workOrderNumbers
     * @param type
     * @return
     */
    public Double getReportCounts(List<String> workOrderNumbers, String type) {
        //统计扫码数
        Double count = null;
        if (Constant.REPORT_LINE.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .in(CodeReportEntity::getRelationNumber, workOrderNumbers).eq(CodeReportEntity::getIsReport, true).count());
        } else if (Constant.INPUT_RECORD.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .in(CodeReportEntity::getRelationNumber, workOrderNumbers).eq(CodeReportEntity::getIsInput, true).count());
        } else if (Constant.UNQUALIFIED_LINE.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .in(CodeReportEntity::getRelationNumber, workOrderNumbers).eq(CodeReportEntity::getIsUnqualified, true).count());
        } else if (Constant.FIRST_UNQUALIFIED.equals(type)) {
            count = Double.valueOf(codeReportService.lambdaQuery()
                    .in(CodeReportEntity::getRelationNumber, workOrderNumbers).eq(CodeReportEntity::getIsFirstUnqualified, true).count());
        }
        return count;
    }


    /**
     * 刷新报工数据并报工
     *
     * @param productFlowCodeRecordEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Async
    public void refreshCodeAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity){
         this.refreshCodeReport(productFlowCodeRecordEntity);
         this.reportLineMca(productFlowCodeRecordEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
    }
    /**
     * 添加条码报工记录-完成数
     *
     * @param productFlowCodeRecordEntity
     */
    @Override
    public void refreshCodeReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity) {
        //添加条码报工记录
        CodeReportEntity codeReportEntity = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getRelationNumber, productFlowCodeRecordEntity.getRelationNumber())
                .eq(CodeReportEntity::getProductFlowCode, productFlowCodeRecordEntity.getProductFlowCode())
                .eq(CodeReportEntity::getVersion, productFlowCodeRecordEntity.getVersion())
                .one();
        if (codeReportEntity == null) {
            codeReportEntity = CodeReportEntity.builder()
                    .relationNumber(productFlowCodeRecordEntity.getRelationNumber())
                    .productFlowCode(productFlowCodeRecordEntity.getProductFlowCode())
                    .isReport(true)
                    .reportBy(productFlowCodeRecordEntity.getReportBy())
                    .reportTime(productFlowCodeRecordEntity.getReportTime())
                    .reportFacId(productFlowCodeRecordEntity.getFacId())
                    .reportProdureId(productFlowCodeRecordEntity.getProdureId())
                    .version(productFlowCodeRecordEntity.getVersion())
                    .lineId(productFlowCodeRecordEntity.getLineId())
                    .createTime(new Date())
                    .build();
            codeReportService.save(codeReportEntity);
        } else {
            codeReportEntity.setIsReport(true);
            if (codeReportEntity.getReportTime() == null) {
                codeReportEntity.setReportTime(productFlowCodeRecordEntity.getReportTime());
            }
            if (codeReportEntity.getReportFacId() == null) {
                codeReportEntity.setReportFacId(productFlowCodeRecordEntity.getFacId());
            }
            if (codeReportEntity.getReportProdureId() == null) {
                codeReportEntity.setReportProdureId(productFlowCodeRecordEntity.getProdureId());
            }
            if (codeReportEntity.getReportBy() == null) {
                codeReportEntity.setReportBy(productFlowCodeRecordEntity.getReportBy());
            }
            codeReportEntity.setIsUnqualified(false);
            codeReportEntity.setUnqualifiedTime(null);
            codeReportEntity.setUnqualifiedBy(null);
            codeReportEntity.setVersion(productFlowCodeRecordEntity.getVersion());
            codeReportService.updateById(codeReportEntity);
        }
    }

    /**
     * 刷新工单报工
     *
     * @param workOrderNumber
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportLineMca(String workOrderNumber, Date date) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.REPORT_LINE_MCA + workOrderNumber + date, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }
        try {
            //有手动报工则不予处理
            Long reportCount =reportLineService.lambdaQuery().eq(ReportLineEntity::getWorkOrder,workOrderNumber).ge(ReportLineEntity::getFinishCount,1.0).count();
            if(reportCount>0){
                return;
            }
            WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
            // 报工时，读取产品检验控制配置，工艺工序的检验方案控制配置（检验对应检验类型的送检单，合格才能通过）
            CheckInspectSchemeDTO schemeDTO = CheckInspectSchemeDTO.builder()
                    .workOrderEntity(workOrder)
                    .materialInspectMethodCode(MaterialInspectMethodEnum.PRODUCT_ORDER_BY_ONE_OF_WORK_ORDERS_REPORT.getCode())
                    .craftProcedureInspectMethodCode(CraftProcedureInspectMethodEnum.WORK_ORDER_REPORT.getCode())
                    .inspectTriggerCodes(Arrays.asList(InspectTriggerConditionEnum.CHECK_BY_EVERY_REPORT.getCode(), InspectTriggerConditionEnum.CHECK_BY_FIRST_REPORT.getCode(), InspectTriggerConditionEnum.SHIFT_CHANGE_CHECK_BY_REPORT.getCode(), InspectTriggerConditionEnum.CROSS_NEW_DATE_CHECK_BY_REPORT.getCode()))
                    .abnormalBehavior(Constant.WORK_ORDER_REPORT)
                    .build();
            materialInspectMethodService.checkInspectSchemeController(schemeDTO);
            Double finishCount = recordWorkOrderDayCountMapper.selectReportCount(workOrderNumber, null, null);

            //更新自动报工记录成功，更新工单
            WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
                    .finishCount(finishCount).build();
            build.setProgress(MathUtil.divideDouble(build.getFinishCount(), getQuantity(workOrder), 4));
            workOrderService.updateById(build);

            //更新工单每日完成量
            workOrder.setFinishCount(build.getFinishCount());

            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        recordWorkOrderDayCountService.updateWorkOrderDayCountFlowCode(workOrder, date);
                        if (StringUtils.isNotBlank(workOrder.getProductOrderNumber())) {
                            //如果是订单流水码需要根据订单号查询到工单
                            ProductOrderEntity orderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(workOrder.getProductOrderNumber()).build());
                            messagePushToKafkaService.pushNewMessage(orderEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
                        }
                    }
                });
            }
            //更新投入产出表(一分钟一条)
            //recordLineInputOutputOrderService.insertPerMin(now, workOrder.getLineId(), workOrder.getWorkOrderNumber(), null, build.getFinishCount());
            //发送websocket消息
            workOrderService.sendWebSocket(workOrder);

        } finally {
            redisTemplate.delete(RedisKeyPrefix.REPORT_LINE_MCA + workOrderNumber + date);
        }
    }

    /**
     * 同时刷新投入记录并报工
     * 同时刷新完成记录并报工
     *
     * @param productFlowCodeRecordEntity
     */
    @Async
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refreshCodeInputAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity){
        this.refreshCodeInput(productFlowCodeRecordEntity);
        this.inputLine(productFlowCodeRecordEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
        this.refreshCodeReport(productFlowCodeRecordEntity);
        this.reportLineMca(productFlowCodeRecordEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
    }


    /**
     * 刷新投入记录并报工
     *
     * @param productFlowCodeRecordEntity
     */
    @Async
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refreshCodeAndInput(ProductFlowCodeRecordEntity productFlowCodeRecordEntity){
      this.refreshCodeInput(productFlowCodeRecordEntity);
      this.inputLine(productFlowCodeRecordEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
    }
    /**
     * 添加条码报工记录-投入数
     *
     * @param productFlowCodeRecordEntity
     */
    public void refreshCodeInput(ProductFlowCodeRecordEntity productFlowCodeRecordEntity) {
        //添加条码报工记录
        CodeReportEntity codeReportEntity = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getRelationNumber, productFlowCodeRecordEntity.getRelationNumber())
                .eq(CodeReportEntity::getProductFlowCode, productFlowCodeRecordEntity.getProductFlowCode())
                .eq(CodeReportEntity::getVersion, productFlowCodeRecordEntity.getVersion())
                .one();
        if (codeReportEntity == null) {
            codeReportEntity = CodeReportEntity.builder()
                    .relationNumber(productFlowCodeRecordEntity.getRelationNumber())
                    .productFlowCode(productFlowCodeRecordEntity.getProductFlowCode())
                    .isInput(true)
                    .inputTime(productFlowCodeRecordEntity.getReportTime())
                    .version(productFlowCodeRecordEntity.getVersion())
                    .lineId(productFlowCodeRecordEntity.getLineId())
                    .createTime(new Date())
                    .build();
            codeReportService.save(codeReportEntity);
        } else {
            codeReportEntity.setIsInput(true);
            if (codeReportEntity.getInputTime() == null) {
                codeReportEntity.setInputTime(productFlowCodeRecordEntity.getReportTime());
            }
            codeReportEntity.setVersion(productFlowCodeRecordEntity.getVersion());
            codeReportService.updateById(codeReportEntity);
        }
    }

    /**
     * 刷新工单投入数
     *
     * @param workOrderNumber
     */
    @Override
//    @Transactional(rollbackFor = Exception.class)
    public void inputLine(String workOrderNumber, Date date) {

        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.INPUT_LINE + workOrderNumber + date, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }
        try {
            WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
            Double count = recordWorkOrderDayCountMapper.selectInputCount(workOrderNumber, null);
            WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
                    .inputTotal(count).build();
            workOrderService.updateById(build);
            workOrder.setInputTotal(count);
            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        recordWorkOrderDayCountService.updateWorkOrderDayInputFlowCode(workOrder, date);
                    }
                });
            }
            //发送websocket消息
            workOrderService.sendWebSocket(workOrder);
        } finally {
            redisTemplate.delete(RedisKeyPrefix.INPUT_LINE + workOrderNumber + date);
        }

    }

    /**
     * 取消不良状态并刷新报工
     *
     * @param productFlowCodeRecordEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Async
    public void cancelCodeUnqualifiedAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity) {
        this.cancelCodeUnqualified(productFlowCodeRecordEntity);
        this.unqualifiedLine(productFlowCodeRecordEntity.getRelationNumber(), productFlowCodeRecordEntity.getReportTime());
    }
    /**
     * 取消条码不良记录
     *
     * @param productFlowCodeRecordEntity
     */
    @Override
    public void cancelCodeUnqualified(ProductFlowCodeRecordEntity productFlowCodeRecordEntity) {
        //添加条码报工记录
        CodeReportEntity codeReportEntity = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getRelationNumber, productFlowCodeRecordEntity.getRelationNumber())
                .eq(CodeReportEntity::getProductFlowCode, productFlowCodeRecordEntity.getProductFlowCode())
                .eq(CodeReportEntity::getVersion, productFlowCodeRecordEntity.getVersion())
                .one();
        if (codeReportEntity == null) {
            return;
        } else {
            codeReportEntity.setIsUnqualified(false);
            codeReportService.updateById(codeReportEntity);
        }
    }

    /**
     * 标记不良并报工
     * @param productFlowCodeRecordEntity
     */
    @Async
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refreshCodeUnqualifiedAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity){
      this.refreshCodeUnqualified(productFlowCodeRecordEntity);
      this.unqualifiedLine(productFlowCodeRecordEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
        this.reportLineMca(productFlowCodeRecordEntity.getRelationNumber(), productFlowCodeRecordEntity.getReportTime());
    }
    /**
     * 添加条码报工记录-不良数
     *
     * @param productFlowCodeRecordEntity
     */
    @Override
    public void refreshCodeUnqualified(ProductFlowCodeRecordEntity productFlowCodeRecordEntity) {
        //添加条码报工记录
        CodeReportEntity codeReportEntity = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getRelationNumber, productFlowCodeRecordEntity.getRelationNumber())
                .eq(CodeReportEntity::getProductFlowCode, productFlowCodeRecordEntity.getProductFlowCode())
                .eq(CodeReportEntity::getVersion, productFlowCodeRecordEntity.getVersion())
                .one();
        if (codeReportEntity==null) {
            codeReportEntity = CodeReportEntity.builder()
                    .relationNumber(productFlowCodeRecordEntity.getRelationNumber())
                    .productFlowCode(productFlowCodeRecordEntity.getProductFlowCode())
                    .isReport(false)
                    .isUnqualified(true)
                    .unqualifiedBy(productFlowCodeRecordEntity.getReportBy())
                    .unqualifiedTime(productFlowCodeRecordEntity.getReportTime())
                    .isFirstUnqualified(true)
                    .firstUnqualifiedTime(productFlowCodeRecordEntity.getReportTime())
                    .lineId(productFlowCodeRecordEntity.getLineId())
                    .version(productFlowCodeRecordEntity.getVersion())
                    .createTime(new Date())
                    .build();
            codeReportService.save(codeReportEntity);
        } else {
            codeReportEntity.setIsReport(false);
            codeReportEntity.setReportBy(null);
            codeReportEntity.setReportTime(null);
            codeReportEntity.setIsUnqualified(true);
            codeReportEntity.setIsFirstUnqualified(true);
            if (codeReportEntity.getUnqualifiedTime() == null) {
                codeReportEntity.setUnqualifiedTime(productFlowCodeRecordEntity.getReportTime());
            }
            if (codeReportEntity.getFirstUnqualifiedTime() == null) {
                codeReportEntity.setFirstUnqualifiedTime(productFlowCodeRecordEntity.getReportTime());
            }
            if (codeReportEntity.getUnqualifiedBy() == null) {
                codeReportEntity.setUnqualifiedBy(productFlowCodeRecordEntity.getReportBy());
            }
            codeReportEntity.setVersion(productFlowCodeRecordEntity.getVersion());
            codeReportService.updateById(codeReportEntity);
        }
    }

    /**
     * 刷新工单不良数
     *
     * @param workOrderNumber
     */
    @Override
    public void unqualifiedLine(String workOrderNumber, Date date) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.UNQUALIFIED_LINE + workOrderNumber + date, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }
        try {
            WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
            Double count = recordWorkOrderDayCountMapper.selectUnqualifiedCount(workOrderNumber, null, null);
            workOrder.setUnqualified(count);
            WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
                    .unqualified(count).build();
            workOrderService.updateByIdAndDefectConfig(build, WorkOrderUnqualifiedSourceEnum.QualityInspection);
            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        recordWorkOrderDayCountService.updateWorkOrderDayUnqualifiedFlowCode(workOrder, date);
                        if (StringUtils.isNotBlank(workOrder.getProductOrderNumber())) {
                            //如果是订单流水码需要根据订单号查询到工单
                            ProductOrderEntity orderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(workOrder.getProductOrderNumber()).build());
                            messagePushToKafkaService.pushNewMessage(orderEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
                        }
                    }
                });
            }
            //发送websocket消息
            workOrderService.sendWebSocket(workOrder);
        } finally {
            redisTemplate.delete(RedisKeyPrefix.UNQUALIFIED_LINE + workOrderNumber + date);
        }
    }

    private Double getQuantity(WorkOrderEntity workOrderEntity) {
        Double packageQuantity = workOrderEntity.getPackageQuantity();
        Double planQuantity = workOrderEntity.getPlanQuantity();
        return packageQuantity != null ? packageQuantity : planQuantity;
    }


    /**
     * 获取追溯列表
     *
     * @param traceReportDTO
     * @return
     */
    @Override
    public Page<ProductFlowCodeEntity> traceReportList(TraceReportDTO traceReportDTO) {
        Page<ProductFlowCodeEntity> page = new Page<>();
        LambdaQueryWrapper<ProductFlowCodeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(lambdaQueryWrapper, ProductFlowCodeEntity::getProductFlowCode, traceReportDTO.getProductFlowCode());
        WrapperUtil.eq(lambdaQueryWrapper, ProductFlowCodeEntity::getMaterialCode, traceReportDTO.getMaterialCode());
        WrapperUtil.eq(lambdaQueryWrapper, ProductFlowCodeEntity::getMaterialName, traceReportDTO.getMaterialName());
        WrapperUtil.eq(lambdaQueryWrapper, ProductFlowCodeEntity::getRelationNumber, traceReportDTO.getRelationNumber());
        WrapperUtil.eq(lambdaQueryWrapper, ProductFlowCodeEntity::getRelationNumber, traceReportDTO.getProductOrderNumber());
        if (StringUtils.isNotBlank(traceReportDTO.getType())) {
            lambdaQueryWrapper.in(ProductFlowCodeEntity::getType, Arrays.asList(traceReportDTO.getType().split(Constant.SEP)));
        }
        lambdaQueryWrapper.like(StringUtils.isNotBlank(traceReportDTO.getBatch()), ProductFlowCodeEntity::getBatch, traceReportDTO.getBatch());
        WrapperUtil.between(lambdaQueryWrapper, ProductFlowCodeEntity::getStartTime, traceReportDTO.getStartTime(), traceReportDTO.getEndTime());
        lambdaQueryWrapper.orderByDesc(ProductFlowCodeEntity::getEndTime)
                .orderByDesc(ProductFlowCodeEntity::getId);
        // 根据物料筛选
        if (StringUtils.isNotBlank(traceReportDTO.getMaterialNames())) {
            List<String> codes = this.getCodesByMaterial(traceReportDTO.getMaterialNames());
            if (CollectionUtils.isEmpty(codes)) {
                return new Page<>();
            }
            lambdaQueryWrapper.in(ProductFlowCodeEntity::getProductFlowCode, codes);
        }
        Integer currentPage = traceReportDTO.getCurrentPage();
        Integer size = traceReportDTO.getSize();
        if (currentPage == null || size == null) {
            List<ProductFlowCodeEntity> list = productFlowCodeService.list(lambdaQueryWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = productFlowCodeService.page(new Page<>(currentPage, size), lambdaQueryWrapper);
        }
        //拿到投入和产出时间
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            for (ProductFlowCodeEntity productFlowCodeEntity : page.getRecords()) {
                productFlowCodeEntity.setTypeName(ProductFlowCodeTypeEnum.getNameByCode(productFlowCodeEntity.getType()));
                //拿到关联物料
                productFlowCodeEntity.setMaterialNames(this.getMaterialStringByCode(productFlowCodeEntity.getProductFlowCode()));
                if (Objects.nonNull(productFlowCodeEntity.getType())&&ProductFlowCodeTypeEnum.ORDER_PRODUCT_CODE.getCode() == productFlowCodeEntity.getType()) {
                    productFlowCodeEntity.setProductOrderNumber(productFlowCodeEntity.getRelationNumber());
                    productFlowCodeEntity.setRelationNumber(null);
                }
            }
        }
        return page;
    }


    /**
     * 根据物料编码拿到扫码记录id集合
     *
     * @param materialNames
     * @return
     */
    private List<String> getCodesByMaterial(String materialNames) {
        //上料记录表
        LambdaQueryWrapper<FeedRecordEntity> feedRecordWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(feedRecordWrapper, FeedRecordEntity::getMaterialName, materialNames);
        List<FeedRecordEntity> feedRecordEntityList = feedRecordMapper.selectList(feedRecordWrapper);
        //物料替换表
        LambdaQueryWrapper<MaterialReplaceEntity> materialReplaceWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(materialReplaceWrapper, MaterialReplaceEntity::getMaterialName, materialNames);
        List<MaterialReplaceEntity> materialReplaceEntityList = materialReplaceMapper.selectList(materialReplaceWrapper);
        List<Integer> resultList = new ArrayList<>();
        resultList.addAll(feedRecordEntityList.stream().map(FeedRecordEntity::getCodeRecordId).collect(Collectors.toList()));
        resultList.addAll(materialReplaceEntityList.stream().map(MaterialReplaceEntity::getCodeRecordId).collect(Collectors.toList()));
        List<Integer> ids = resultList.stream().distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(ProductFlowCodeRecordEntity::getProductFlowCode).in(ProductFlowCodeRecordEntity::getId, ids);
        List<ProductFlowCodeRecordEntity> productFlowCodeRecordEntityList = this.list(lambdaQueryWrapper);
        return productFlowCodeRecordEntityList.stream().map(ProductFlowCodeRecordEntity::getProductFlowCode).collect(Collectors.toList());
    }

    /**
     * 拿到条码涉及的所有物料，逗号分割
     *
     * @param code
     * @return
     */
    private String getMaterialStringByCode(String code) {
        FeedRecordService feedRecordService = SpringUtil.getBean(FeedRecordService.class);
        //拿到条码所有扫码记录
        List<Integer> recordIds = feedRecordService.getRecordIds(code);
        if (recordIds == null) {
            return null;
        }
        //上料记录表
        LambdaQueryWrapper<FeedRecordEntity> feedRecordWrapper = new LambdaQueryWrapper<>();
        feedRecordWrapper.in(FeedRecordEntity::getCodeRecordId, recordIds);
        List<String> materialNames = feedRecordMapper.selectList(feedRecordWrapper).stream().map(FeedRecordEntity::getMaterialName).collect(Collectors.toList());
        //物料替换表
        LambdaQueryWrapper<MaterialReplaceEntity> materialReplaceWrapper = new LambdaQueryWrapper<>();
        materialReplaceWrapper.in(MaterialReplaceEntity::getCodeRecordId, recordIds);
        materialNames.addAll(materialReplaceMapper.selectList(materialReplaceWrapper).stream().map(MaterialReplaceEntity::getMaterialName).collect(Collectors.toList()));
        return StringUtils.join(materialNames.stream().distinct().toArray(), Constant.SEP);
    }

    /**
     * 获取生产过程信息列表
     *
     * @param productFlowCode
     * @return
     */
    @Override
    public Map<String, Object> getCourse(String productFlowCode) {
        BomService bomService = SpringUtil.getBean(BomService.class);
        //获取过程信息列表
        List<ProductFlowCodeRecordEntity> productFlowCodeRecordEntityList = this.courseList(productFlowCode);
        //统计基本信息
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(productFlowCode);
        if (productFlowCodeEntity == null) {
            throw new ResponseException("解析不到对应流水码");
        }
        ProductFlowCodeInfromationDTO productFlowCodeInfromationDTO = new ProductFlowCodeInfromationDTO();
        BeanUtils.copyProperties(productFlowCodeEntity, productFlowCodeInfromationDTO);

        if (!CollectionUtils.isEmpty(productFlowCodeRecordEntityList)) {
            productFlowCodeInfromationDTO.setFinishedProductCode(productFlowCodeRecordEntityList.get(productFlowCodeRecordEntityList.size() - 1).getProductFlowCode());
            productFlowCodeInfromationDTO.setStartTime(productFlowCodeRecordEntityList.get(0).getStartTime());
            productFlowCodeInfromationDTO.setEndTime(productFlowCodeRecordEntityList.get(productFlowCodeRecordEntityList.size() - 1).getEndTime());
        }
        //订单流水码
        if (productFlowCodeEntity.getRelationType().equals(CodeRelationTypeEnum.PRODUCT_ORDER.getCode())) {
            productFlowCodeInfromationDTO.setProductOrderNumber(productFlowCodeEntity.getRelationNumber());
            String workOrderNumbers = productFlowCodeRecordEntityList.stream().map(ProductFlowCodeRecordEntity::getRelationNumber).distinct().collect(Collectors.joining(Constant.SEP));
            productFlowCodeInfromationDTO.setRelationNumber(workOrderNumbers);
            ProductOrderEntity orderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(productFlowCodeEntity.getRelationNumber()).build());
            if (orderEntity != null) {
                // 根据订单物料找最新的BOM
                BomEntity bom = bomService.getLatestBomByCode(orderEntity.getProductOrderMaterial().getMaterialCode(), orderEntity.getProductOrderMaterial().getSkuId());
                if (bom != null) {
                    productFlowCodeInfromationDTO.setBomCode(bom.getBomRawMaterialEntities().get(0).getBomNum());
                    productFlowCodeInfromationDTO.setBomVersion(bom.getBomRawMaterialEntities().get(0).getVersion());
                }
            }
        } else if (productFlowCodeEntity.getRelationType().equals(CodeRelationTypeEnum.WORK_ORDER.getCode())){
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(productFlowCodeEntity.getRelationNumber());
            BomEntity latestBom = bomService.getLatestSimpleBom(productFlowCodeInfromationDTO.getMaterialCode(), workOrderEntity.getSkuId());
            if (latestBom != null) {
                productFlowCodeInfromationDTO.setBomCode(latestBom.getCode());
                productFlowCodeInfromationDTO.setBomVersion(latestBom.getVersion());
            }
        }


        Map<String, List<ProductFlowCodeRecordEntity>> productFlowCodeRecordEntityMap = productFlowCodeRecordEntityList.stream().collect(Collectors.groupingBy(ProductFlowCodeRecordEntity::getLineName));
        Map<String, Object> resultMap = new HashMap<>(2);
        resultMap.put("basicInformation", productFlowCodeInfromationDTO);
        resultMap.put("courseList", productFlowCodeRecordEntityMap);
        return resultMap;
    }

    /**
     * 获取生产过程信息列表
     *
     * @param productFlowCode
     * @return
     */
    private List<ProductFlowCodeRecordEntity> courseList(String productFlowCode) {
        //拿到所有关联条码
        Set<String> set = this.getRelevanceCodes(productFlowCode);
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(ProductFlowCodeRecordEntity::getProductFlowCode, set)
                .orderByAsc(ProductFlowCodeRecordEntity::getReportTime);
        List<ProductFlowCodeRecordEntity> listTemp = this.list(lambdaQueryWrapper);
        if (CollectionUtils.isEmpty(listTemp)) {
            return listTemp;
        }
        Map<String, String> codeMap = new HashMap<>();
        for (ProductFlowCodeRecordEntity productFlowCodeRecordEntity : listTemp) {
            CraftProcedureEntity craftProcedureEntity = craftProcedureService.getById(productFlowCodeRecordEntity.getProdureId());
            if(craftProcedureEntity!=null) {
                productFlowCodeRecordEntity.setProdureName(craftProcedureEntity.getProcedureName());
                productFlowCodeRecordEntity.setProdureRemark(craftProcedureEntity.getRemark());
            }
            productFlowCodeRecordEntity.setReportBy(sysUserService.getNicknameByUsername(productFlowCodeRecordEntity.getReportBy()));
            productFlowCodeRecordEntity.setOldTime(DateUtil.getTimeDifference(productFlowCodeRecordEntity.getStartTime(), productFlowCodeRecordEntity.getEndTime()));
            productFlowCodeRecordEntity.setIsMaintainName(productFlowCodeRecordEntity.getIsMaintain() ? "是" : "否");
            CraftProcedureEntity craftProcedureBackEntity = craftProcedureService.getById(productFlowCodeRecordEntity.getBackCraftProcedureId());
            productFlowCodeRecordEntity.setBackCraftProcedureName(craftProcedureBackEntity == null ? null : craftProcedureBackEntity.getProcedureName());
            productFlowCodeRecordEntity.setMaintainTypeName(MaintainTypeEnum.getNameByCode(productFlowCodeRecordEntity.getMaintainType()));
            ProductionLineEntity productionLineEntity = productionLineService.getById(productFlowCodeRecordEntity.getLineId());
            productFlowCodeRecordEntity.setLineName(productionLineEntity == null ? "未知产线" : productionLineEntity.getName());
            productFlowCodeRecordEntity.setStateName(ProductFlowCodeRecordStateEnum.getNameByCode(productFlowCodeRecordEntity.getState()));
            FacilitiesEntity facilitiesEntity = facilitiesService.getById(productFlowCodeRecordEntity.getFacId());
            productFlowCodeRecordEntity.setFacName(facilitiesEntity == null ? null : facilitiesEntity.getFname());
            if(productFlowCodeRecordEntity.getIsMaintain()&&StringUtils.isBlank(productFlowCodeRecordEntity.getProcedureName())){
                productFlowCodeRecordEntity.setProdureName("维修");
            }
            if(productFlowCodeRecordEntity.getIsQuality()&&StringUtils.isBlank(productFlowCodeRecordEntity.getProcedureName())){
                productFlowCodeRecordEntity.setProdureName("质检");
            }
            //拿到直接关联条码
            if (!codeMap.containsKey(productFlowCodeRecordEntity.getProductFlowCode())) {
                LambdaQueryWrapper<CodeRelevanceEntity> codeRelevanceQueryWrapper = new LambdaQueryWrapper<>();
                codeRelevanceQueryWrapper.eq(CodeRelevanceEntity::getCode, productFlowCodeRecordEntity.getProductFlowCode());
                List<CodeRelevanceEntity> codeRelevanceEntityList = new ArrayList<>(codeRelevanceService.list(codeRelevanceQueryWrapper));
                String codes = StringUtils.join(codeRelevanceEntityList.stream().map(CodeRelevanceEntity::getRelevanceCode).distinct().collect(Collectors.toList()), Constant.SEP);
                productFlowCodeRecordEntity.setCodeRelevance(codes);
                codeMap.put(productFlowCodeRecordEntity.getProductFlowCode(), codes);
            } else {
                productFlowCodeRecordEntity.setCodeRelevance(codeMap.get(productFlowCodeRecordEntity.getProductFlowCode()));
            }
            // 扩展信息
            productFlowCodeRecordEntity.setCodeRecordExtendEntity(codeRecordExtendService.getEntity(productFlowCodeRecordEntity.getId()));
        }
        return listTemp;
    }

    /**
     * 拿到条码的关联码，包括自己
     *
     * @return
     */
    @Override
    public Set<String> getRelevanceCodes(String code) {
        Set<String> result=new HashSet<>();
        Object object=redisTemplate.opsForValue().get(RedisKeyPrefix.SCANNER_RELEVANCE_CODES + code);
        if(object!=null) {
            result = JSONObject.parseObject((String)object,Set.class);
        }else {
            Set<String> set = new HashSet<>();
            List<String> codes = new ArrayList<>(1);
            codes.add(code);
            Set<String> setFront = getRelevanceCodeByCode(set, codes, false);
            set = new HashSet<>();
            codes = new ArrayList<>(1);
            codes.add(code);
            Set<String> setBack = getRelevanceCodeByCode(set, codes, true);
            result.addAll(setFront);
            result.addAll(setBack);
        }
        if(result!=null){
            redisTemplate.opsForValue().set(RedisKeyPrefix.SCANNER_RELEVANCE_CODES + code, JSONObject.toJSONString(result), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
        }
        return result;
    }

    @Override
    public PageData<WorkOrderTraceBarcodeVO> listWorkOrderTraceBarcode(Integer current, Integer size, String
            workOrderNumber, String barcode) {
        // 流水码
        Page<ProductFlowCodeRecordEntity> page = this.lambdaQuery()
                .select(ProductFlowCodeRecordEntity::getProductFlowCode)
                .eq(ProductFlowCodeRecordEntity::getRelationNumber, workOrderNumber)
                .like(StringUtils.isNotBlank(barcode), ProductFlowCodeRecordEntity::getProductFlowCode, barcode)
                .last("GROUP BY product_flow_code")
                .page(new Page<>(current, size));
        List<String> productFlowCodes = page.getRecords().stream().map(ProductFlowCodeRecordEntity::getProductFlowCode).collect(Collectors.toList());

        List<WorkOrderTraceBarcodeVO> res = new ArrayList<>();
        if (!CollectionUtils.isEmpty(productFlowCodes)) {
            List<ProductFlowCodeRecordEntity> flowCodeRecords = this.lambdaQuery()
                    .in(ProductFlowCodeRecordEntity::getProductFlowCode, productFlowCodes)
                    .list();
            Map<String, List<ProductFlowCodeRecordEntity>> flowCodeRecordsMap = flowCodeRecords.stream().collect(Collectors.groupingBy(ProductFlowCodeRecordEntity::getProductFlowCode));

            List<FacilitiesEntity> facilitiesList = facilitiesService.getAllFac();
            // 投入工位
            List<Integer> inputFids = facilitiesList.stream().filter(FacilitiesEntity::getIsInput).map(FacilitiesEntity::getFid).collect(Collectors.toList());
            // 产出工位
            List<Integer> outputFids = facilitiesList.stream()
                    .filter(temp -> !temp.getIsCheck().equals(FacilitiesCountTypeEnum.NONE.getCode()))
                    .map(FacilitiesEntity::getFid)
                    .collect(Collectors.toList());
            Map<Integer, String> fidNameMap = facilitiesList.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));
            for (String productFlowCode : productFlowCodes) {
                List<ProductFlowCodeRecordEntity> tempFlowCodeRecords = flowCodeRecordsMap.get(productFlowCode);
                // 按创建时间从小到大（从晚到新）
                List<ProductFlowCodeRecordEntity> sortList = tempFlowCodeRecords.stream().sorted(Comparator.comparing(ProductFlowCodeRecordEntity::getReportTime)).collect(Collectors.toList());
                // 优先取投入工位、或产出工位 投入工位有多个时取过站记录中最先的工位 / 产出工位有多个时取过站记录中最晚的工位
                //如果没有投入工位、产出工位，第一个过站记录，开始时间、投入工位；最后一个过站记录，结束时间、产出工位
                ProductFlowCodeRecordEntity firstRecord = sortList.get(0);
                ProductFlowCodeRecordEntity lastRecord = sortList.get(sortList.size() - 1);
                if (!CollectionUtils.isEmpty(inputFids)) {
                    for (ProductFlowCodeRecordEntity recordEntity : sortList) {
                        if (inputFids.contains(recordEntity.getFacId())) {
                            firstRecord = recordEntity;
                            break;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(outputFids)) {
                    for (int i = sortList.size() - 1; i >= 0; i--) {
                        if (outputFids.contains(sortList.get(i).getFacId())) {
                            lastRecord = sortList.get(i);
                            break;
                        }
                    }
                }
                res.add(WorkOrderTraceBarcodeVO.builder()
                        .barcode(productFlowCode)
                        .inputFid(firstRecord.getFacId())
                        .inputFname(fidNameMap.get(firstRecord.getFacId()))
                        .inputTime(firstRecord.getStartTime())
                        .produceFid(lastRecord.getFacId())
                        .produceFname(fidNameMap.get(lastRecord.getFacId()))
                        .produceTime(lastRecord.getEndTime())
                        .build());
            }
        }
        return new PageData<>(current, size, Long.valueOf(page.getTotal()).intValue(), res);
    }

    @Override
    public void disableRecordByFid(RecordDTO disableRecordDTO) {
        updateProductFlowCodeRecordState(disableRecordDTO, ProductFlowCodeRecordStateEnum.DISABLE.getCode());
    }

    @Override
    public void completeRecordByFid(RecordDTO disableRecordDTO) {
        updateProductFlowCodeRecordState(disableRecordDTO, ProductFlowCodeRecordStateEnum.COMPLETE.getCode());
    }

    private void updateProductFlowCodeRecordState(RecordDTO disableRecordDTO, Integer state) {
        LambdaUpdateWrapper<ProductFlowCodeRecordEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(ProductFlowCodeRecordEntity::getState, state);
        lambdaUpdateWrapper.eq(Objects.nonNull(disableRecordDTO.getProductFlowCode()), ProductFlowCodeRecordEntity::getProductFlowCode, disableRecordDTO.getProductFlowCode());
        lambdaUpdateWrapper.in(!CollectionUtils.isEmpty(disableRecordDTO.getProductFlowCodes()), ProductFlowCodeRecordEntity::getProductFlowCode, disableRecordDTO.getProductFlowCodes());
        if (disableRecordDTO.getFid() != null) {
            lambdaUpdateWrapper.eq(ProductFlowCodeRecordEntity::getFacId, disableRecordDTO.getFid());
        }
        if (disableRecordDTO.getCraftProcedureId() != null) {
            lambdaUpdateWrapper.eq(ProductFlowCodeRecordEntity::getProdureId, disableRecordDTO.getCraftProcedureId());
        }
        if (StringUtils.isNotBlank(disableRecordDTO.getWorkOrderNumber())) {
            lambdaUpdateWrapper.eq(ProductFlowCodeRecordEntity::getRelationNumber, disableRecordDTO.getWorkOrderNumber());
        }
        this.update(lambdaUpdateWrapper);
        String tempProductFlowCode = Objects.nonNull(disableRecordDTO.getProductFlowCode()) ? disableRecordDTO.getProductFlowCode() : disableRecordDTO.getProductFlowCodes().get(0);
        ProductFlowCodeEntity productFlowCode = productFlowCodeService.getByProductFlowCode(tempProductFlowCode);
        if (ProductFlowCodeTypeEnum.PRODUCT_FLOW_CODE.getCode() == productFlowCode.getType()) {
            // 刷新工单报工
            this.reportLineMca(productFlowCode.getRelationNumber(), null);
            //刷新投入数
            this.inputLine(productFlowCode.getRelationNumber(), null);
        }
    }


    /**
     * 递归拿到所有关联条码(不关联同分支条码)
     *
     * @param set
     * @param codes
     * @param direction 方向0-前 1-后
     * @return
     */
    private Set<String> getRelevanceCodeByCode(Set<String> set, List<String> codes, Boolean direction) {
        if (CollectionUtils.isEmpty(codes)) {
            return set;
        }
        List<String> resultList = new ArrayList<>();
        for (String code : codes) {
            if (set.contains(code)) {
                continue;
            }
            LambdaQueryWrapper<CodeRelevanceEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            if (direction) {
                lambdaQueryWrapper.eq(CodeRelevanceEntity::getCode, code);
            } else {
                lambdaQueryWrapper.eq(CodeRelevanceEntity::getRelevanceCode, code);
            }
            List<CodeRelevanceEntity> list = codeRelevanceService.list(lambdaQueryWrapper);
            List<String> codeList = list.stream().map(CodeRelevanceEntity::getCode).collect(Collectors.toList());
            List<String> relevanceList = list.stream().map(CodeRelevanceEntity::getRelevanceCode).collect(Collectors.toList());
            codeList.addAll(relevanceList);
            List<String> oneList = codeList.stream().distinct().collect(Collectors.toList());
            resultList.addAll(oneList);
        }
        set.addAll(codes);
        if (!CollectionUtils.isEmpty(resultList)) {
            getRelevanceCodeByCode(set, resultList, direction);
        }
        return set;

    }

    /**
     * 获取生产过程信息详情
     *
     * @param codeRecordId
     * @return
     */
    @Override
    public Map<String, Object> courseDetail(Integer codeRecordId) {
        Map<String, Object> resultMap = new HashMap<>(4);
        // 1、物料信息
        // 1.1、上料信息
        LambdaQueryWrapper<FeedRecordEntity> feedRecordQueryWrapper = new LambdaQueryWrapper<>();
        feedRecordQueryWrapper.eq(FeedRecordEntity::getCodeRecordId, codeRecordId);
        List<FeedRecordEntity> feedRecordEntityList = feedRecordMapper.selectList(feedRecordQueryWrapper);
        if (!CollectionUtils.isEmpty(feedRecordEntityList)) {
            for (FeedRecordEntity feedRecordEntity : feedRecordEntityList) {
                feedRecordEntity.setOperation(FeedOperationTypeEnum.getNameByCode(feedRecordEntity.getOperationType()));
                feedRecordEntity.setStateName(FeedStateEnum.getNameByCode(feedRecordEntity.getState()));
            }
        }
        ////1.2、物料替换信息
        //LambdaQueryWrapper<MaterialReplaceEntity> materialReplaceWrapper = new LambdaQueryWrapper<>();
        //materialReplaceWrapper.eq(MaterialReplaceEntity::getCodeRecordId, codeRecordId);
        //List<MaterialReplaceEntity> materialReplaceEntityList = materialReplaceMapper.selectList(materialReplaceWrapper);
        //if (!CollectionUtils.isEmpty(materialReplaceEntityList)) {
        //    for (MaterialReplaceEntity materialReplaceEntity : materialReplaceEntityList) {
        //        FeedRecordEntity feedRecordEntityBefore = FeedRecordEntity.builder()
        //                .materialCode(materialReplaceEntity.getMaterialCode())
        //                .materialName(materialReplaceEntity.getMaterialName())
        //                .feedTime(materialReplaceEntity.getReplaceTime())
        //                .feedBy(materialReplaceEntity.getReplaceBy())
        //                .operation("替换前")
        //                .build();
        //        feedRecordEntityList.add(feedRecordEntityBefore);
        //        FeedRecordEntity feedRecordEntityAfter = FeedRecordEntity.builder()
        //                .materialCode(materialReplaceEntity.getReplaceMaterialCode())
        //                .materialName(materialReplaceEntity.getReplaceMaterialName())
        //                .feedTime(materialReplaceEntity.getReplaceTime())
        //                .feedBy(sysUserService.getNicknameByUsername(materialReplaceEntity.getReplaceBy()))
        //                .operation("替换后")
        //                .build();
        //        feedRecordEntityList.add(feedRecordEntityAfter);
        //    }
        //}
        if (!CollectionUtils.isEmpty(feedRecordEntityList)) {
            resultMap.put("materialInformation", feedRecordEntityList);
        }
        //2、检验信息
        LambdaQueryWrapper<CodeTargetRecordEntity> targetRecordQueryWrapper = new LambdaQueryWrapper<>();
        targetRecordQueryWrapper.eq(CodeTargetRecordEntity::getCodeRecordId, codeRecordId);
        List<CodeTargetRecordEntity> targetRecordEntityList = codeTargetRecordService.list(targetRecordQueryWrapper);
        if (!CollectionUtils.isEmpty(targetRecordEntityList)) {
            for (CodeTargetRecordEntity codeTargetRecordEntity : targetRecordEntityList) {
                ProcedureInspectionConfigEntity procedureInspectionConfigEntity = procedureInspectionConfigService.getProcedureInspectionConfigDetail(codeTargetRecordEntity.getProcedureInspectionConfigId());
                if (procedureInspectionConfigEntity == null) {
                    continue;
                }
                codeTargetRecordEntity.setInspectionStandard(procedureInspectionConfigEntity.getInspectionStandard());
                codeTargetRecordEntity.setStandardValue(procedureInspectionConfigEntity.getStandardValue());
                codeTargetRecordEntity.setComparator(procedureInspectionConfigEntity.getComparator());
                codeTargetRecordEntity.setDownLimit(procedureInspectionConfigEntity.getDownLimit());
                codeTargetRecordEntity.setUpperLimit(procedureInspectionConfigEntity.getUpperLimit());
                codeTargetRecordEntity.setReportBy(sysUserService.getNicknameByUsername(codeTargetRecordEntity.getReportBy()));
            }
            resultMap.put("checkingInformation", targetRecordEntityList);
        }
        //3、维修信息
        LambdaQueryWrapper<MaintainRecordEntity> maintainRecordQueryWrapper = new LambdaQueryWrapper<>();
        maintainRecordQueryWrapper.eq(MaintainRecordEntity::getCodeRecordId, codeRecordId);
        List<MaintainRecordEntity> maintainRecordEntityList = maintainRecordService.list(maintainRecordQueryWrapper);
        if (!CollectionUtils.isEmpty(maintainRecordEntityList)) {
            maintainRecordService.setNameByList(maintainRecordEntityList);
            resultMap.put("maintainInformation", maintainRecordEntityList);
        }
        //4、设备信息
        ProductFlowCodeRecordEntity productFlowCodeRecordEntity = productFlowCodeRecordMapper.selectById(codeRecordId);
        if (productFlowCodeRecordEntity != null && StringUtils.isNotBlank(productFlowCodeRecordEntity.getDeviceId()) && StringUtils.isNotBlank(productFlowCodeRecordEntity.getTargetName()) && productFlowCodeRecordEntity.getStartTime() != null) {
            //结束时间为空或者相差大于一小时取一小时
            Date temDate = DateUtil.addHour(productFlowCodeRecordEntity.getStartTime(), 1);
            Date endDate;
            if (productFlowCodeRecordEntity.getEndTime() == null || productFlowCodeRecordEntity.getEndTime().after(temDate)) {
                endDate = DateUtil.addHour(productFlowCodeRecordEntity.getStartTime(), 1);
            } else {
                endDate = productFlowCodeRecordEntity.getEndTime();
            }
            List<DeviceInformationDTO> deviceInformationDTOList = new ArrayList<>();
            for (String targetName : productFlowCodeRecordEntity.getTargetName().split(Constant.SEP)) {
                List<IndicatorEntityDTO> list = indicatorService.getListByDeviceAndTime(productFlowCodeRecordEntity.getDeviceId().split(Constant.SEP), targetName, productFlowCodeRecordEntity.getStartTime(), endDate);
                if (CollectionUtils.isEmpty(list)) {
                    continue;
                }
                List<Integer> deviceIds = list.stream().map(IndicatorEntityDTO::getDeviceId).distinct().collect(Collectors.toList());
                List<DeviceEntity> deviceEntityList = deviceService.listByIds(deviceIds);
                DoubleSummaryStatistics statistics = null;
                try {
                    statistics = list.stream().mapToDouble(o -> Double.parseDouble(o.getDataVal())).summaryStatistics();
                } catch (Exception e) {
                    log.error("获取指标平均值失败");
                }
                TargetDictEntity targetDictEntity = targetDictService.getByTargetName(targetName);
                DeviceInformationDTO deviceInformationDTO = DeviceInformationDTO.builder()
                        .deviceName(StringUtils.join(deviceEntityList.stream().map(DeviceEntity::getDeviceName).collect(Collectors.toList()), Constant.SEP))
                        .deviceCode(StringUtils.join(deviceEntityList.stream().map(DeviceEntity::getDeviceCode).collect(Collectors.toList()), Constant.SEP))
                        .averageValue(statistics == null ? null : MathUtil.round(statistics.getAverage(), 2))
                        .targetName(targetDictEntity == null ? null : targetDictEntity.getTargetCnname())
                        .maxValue(statistics == null ? null : statistics.getMax())
                        .minValue(statistics == null ? null : statistics.getMin()).build();
                deviceInformationDTOList.add(deviceInformationDTO);
            }
            resultMap.put("deviceInformation", deviceInformationDTOList);

        }
        //检验信息
        LambdaQueryWrapper<RecordWorkOrderUnqualifiedEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(RecordWorkOrderUnqualifiedEntity::getCodeRecordId, codeRecordId);
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedList = recordWorkOrderUnqualifiedMapper.selectList(lambdaQueryWrapper);
        if (!CollectionUtils.isEmpty(unqualifiedList)) {
            for (RecordWorkOrderUnqualifiedEntity entity : unqualifiedList) {
                entity.setDefectTypeName(baseTypeService.getDefectTypeNameByCode(entity.getDefectType()));
            }
            resultMap.put("unqualifiedInformation", unqualifiedList);
        }
        return resultMap;
    }


    @Override
    public void uploadCustomExportTemplate(MultipartFile file, String username) {
        ExcelUtil.checkImportExcelFile(file);
        // 保存文件到fast-dfs并应用
        modelUploadFileService.uploadReferencedFile(file, ModelUploadFileEnum.FLOW_CODE_RECORD.getCode(), username);
    }

    @Override
    public byte[] downloadCustomExportTemplate(Integer id) {
        return new byte[0];
    }

    @Override
    public File asposePrintDataToPdf(ExportBillBatchDTO batchDTO) {
        String excelDirectoryPath = null;
        String pdfDirectoryPath = null;
        try {
            //处理数据生成Excel
            excelDirectoryPath = dealDataConvertExcel(batchDTO);
            //临时文件夹
            pdfDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID() + File.separator;
            boolean mkdirs = new File(pdfDirectoryPath).mkdirs();
            if (mkdirs) {
                File[] files = new File(excelDirectoryPath).listFiles();
                for (int i = 0; i < Objects.requireNonNull(files).length; i++) {
                    //调整行高
                    ExcelManageUtils.changeExcelHeight(files[i].getPath());
                    //excel文件转成pdf文件
                    PdfUtil.excelToPdf(files[i], pdfDirectoryPath);
                }
                //多个pdf文件合成一个pdf文件
                String targetPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + batchDTO.getFileName() + Constant.PDF;
                return PdfUtil.mergePdf(pdfDirectoryPath, targetPath);
            }
        } catch (Exception e) {
            log.error("生成二维码失败", e);
        } finally {
            //删除模板文件
            if (excelDirectoryPath != null) {
                FileUtils.deleteQuietly(new File(excelDirectoryPath));
            }
            if (pdfDirectoryPath != null) {
                FileUtils.deleteQuietly(new File(pdfDirectoryPath));
            }
        }
        return null;
    }

    /**
     * 处理数据生成Excel并返回
     *
     * @param batchDTO
     * @return
     */
    private String dealDataConvertExcel(ExportBillBatchDTO batchDTO) throws Exception {
        List<String> productFlowCodes = batchDTO.getExportBillNumberList();
        List<ProcedureCardDTO> cardDTOS = getProcedureCardDtos(productFlowCodes);
        if (CollectionUtils.isEmpty(cardDTOS)) {
            throw new ResponseException("数据为空,请确认");
        }
        //下载模板文件
        File templateFile = getTemplateFile(batchDTO.getFileAddress());
        //读取二维码导出配置
        List<ExcelExportTemplateSetDTO> exportTemplateSetDTOS = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), ExcelExportTemplateSetDTO.class, 7, 3);
        //3、将数据列表根据模板转成多个excel
        String path = writeExcel(cardDTOS, templateFile);
        //处理生成二维码
        createCode(exportTemplateSetDTOS, path);
        return path;
    }

    private void createCode(List<ExcelExportTemplateSetDTO> exportTemplateSetDTOS, String path) throws Exception {
        File[] files = new File(path).listFiles();
        if (files.length > 0) {
            //删除其余Excel,否则读取映射后的数据会有问题
            ExcelManageUtils.dealExcel(files, 1, 7, false);
            for (int i = 0; i < Objects.requireNonNull(files).length; i++) {
                ExcelDeleteRowUtils.deleteExcelFormula(files[i].getPath());
                Workbook workbook = new XSSFWorkbook(files[i].getPath());
                Sheet sheet = workbook.getSheetAt(0);
                //遍历配置信息
                for (ExcelExportTemplateSetDTO excelExportTemplateSetDTO : exportTemplateSetDTOS) {//获取转换前数据
                    Row row = sheet.getRow(excelExportTemplateSetDTO.getY1());
                    Cell cell = row.getCell(excelExportTemplateSetDTO.getX1());
                    ExcelDeleteRowUtils.clearExcelFormal(cell);
                    String stringCellValue = cell.getStringCellValue();
                    if (!(ObjectUtils.isEmpty(stringCellValue))) {
                        try {
                            //清空生成二维码文本数据
                            cell.setCellValue("");
                            //生成二维码或一维码
                            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                            if ("二维码".equals(excelExportTemplateSetDTO.getCodeType())) {
                                ExcelManageUtils.createCode(outputStream, stringCellValue, workbook, sheet, excelExportTemplateSetDTO, BarcodeFormat.QR_CODE);
                            }
                            if ("条形码".equals(excelExportTemplateSetDTO.getCodeType())) {
                                ExcelManageUtils.createCode(outputStream, stringCellValue, workbook, sheet, excelExportTemplateSetDTO, BarcodeFormat.CODE_128);
                            }
                            // 把对应的生成的条码写入
                            workbook.write(outputStream);
                            // 关闭流
                            outputStream.close();
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                workbook.close();
                //删除空白行
                ExcelDeleteRowUtils.deleteExcelEmptyRows(files[i].getPath(), null == exportTemplateSetDTOS.get(0).getCount() || exportTemplateSetDTOS.get(0).getCount() == 8 ? 1 : exportTemplateSetDTOS.get(0).getCount());
            }
        }
    }

    private String writeExcel(List<ProcedureCardDTO> cardDTOS, File templateFile) {
        //建立一级文件夹
        String excelDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID() + File.separator;
        boolean mkdirResult = new File(excelDirectoryPath).mkdir();
        if (!mkdirResult) {
            throw new ResponseException(RespCodeEnum.PERMISSION_DENIED);
        }
        try {
            //遍历流水码，一个流水码一个excel
            for (ProcedureCardDTO cardDTO : cardDTOS) {
                //创建写入数据的excel文件
                File excelFile = new File(excelDirectoryPath + UUID.randomUUID() + Constant.XLSX);
                boolean targetFile = excelFile.createNewFile();
                if (targetFile) {
                    ExcelWriter excelWriter = EasyExcelFactory.write(excelFile)
                            .withTemplate(templateFile)
                            .excelType(ExcelTypeEnum.XLSX)
                            .build();
                    Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
                    String sheetName = workbook.getSheetAt(1).getSheetName();
                    String sheetName1 = workbook.getSheetAt(2).getSheetName();
                    String sheetName2 = workbook.getSheetAt(3).getSheetName();
                    String sheetName3 = workbook.getSheetAt(4).getSheetName();
                    String sheetName4 = workbook.getSheetAt(5).getSheetName();
                    String sheetName5 = workbook.getSheetAt(6).getSheetName();
                    int numberOfSheets = workbook.getNumberOfSheets();
                    //移除剩下的excel
                    int index = 1;
                    while (index < numberOfSheets) {
                        workbook.removeSheetAt(1);
                        index++;
                    }
                    //写工序记录
                    WriteSheet writeSheet = EasyExcelFactory.writerSheet(sheetName)
                            .head(FlowCodeRecordExportDTO.class)
                            .build();
                    excelWriter.write(cardDTO.getFlowCodeRecordExports(), writeSheet);
                    //写上料记录
                    WriteSheet writeSheet1 = EasyExcelFactory.writerSheet(sheetName1)
                            .head(FeedRecordExportDTO.class)
                            .build();
                    excelWriter.write(cardDTO.getFeedRecordExports(), writeSheet1);
                    //写工序检验
                    WriteSheet writeSheet2 = EasyExcelFactory.writerSheet(sheetName2)
                            .head(CodeTargetRecordExportDTO.class)
                            .build();
                    excelWriter.write(cardDTO.getTargetRecordExports(), writeSheet2);
                    //写设备指标
                    WriteSheet writeSheet3 = EasyExcelFactory.writerSheet(sheetName3)
                            .head(DeviceInformationExportDTO.class)
                            .build();
                    excelWriter.write(cardDTO.getTargetRecordExports(), writeSheet3);
                    //写质检信息
                    WriteSheet writeSheet4 = EasyExcelFactory.writerSheet(sheetName4)
                            .head(UnqualifiedExportDTO.class)
                            .build();
                    excelWriter.write(cardDTO.getUnqualifiedExports(), writeSheet4);
                    //写维修信息
                    WriteSheet writeSheet5 = EasyExcelFactory.writerSheet(sheetName5)
                            .head(MaintainRecordExportDTO.class)
                            .build();
                    excelWriter.write(cardDTO.getMaintainRecordExports(), writeSheet5);
                    //给sheet命名
                    workbook.setSheetName(0, cardDTO.getProductFlowCode().replaceAll(com.yelink.dfscommon.constant.Constant.EXCEL_SHEET_NAME, com.yelink.dfscommon.constant.Constant.Empty));
                    excelWriter.finish();
                }
            }
        } catch (Exception e) {
            log.error("数据转换成excel错误", e);
        } finally {
            FileUtils.deleteQuietly(templateFile);
        }
        return excelDirectoryPath;
    }


    private List<ProcedureCardDTO> getProcedureCardDtos(List<String> productFlowCodes) {
        //工序记录，上料记录，工序检验，设备指标，质检信息，维修信息
        List<ProcedureCardDTO> cardDTOS = new ArrayList<>();
        //查询数据
        for (String productFlowCode : productFlowCodes) {
            List<FeedRecordExportDTO> feedRecordExports = new ArrayList<>();
            List<CodeTargetRecordExportDTO> targetRecordExports = new ArrayList<>();
            List<DeviceInformationExportDTO> deviceInformationExports = new ArrayList<>();
            //获取过程信息列表(工序记录)
            List<ProductFlowCodeRecordEntity> productFlowCodeRecords = this.courseList(productFlowCode);
            List<FlowCodeRecordExportDTO> recordExportDTOS = JSONArray.parseArray(JSONObject.toJSONString(productFlowCodeRecords), FlowCodeRecordExportDTO.class);
            for (ProductFlowCodeRecordEntity flowCodeRecord : productFlowCodeRecords) {
                Integer id = flowCodeRecord.getId();
                String produreName = flowCodeRecord.getProdureName();
                String lineName = flowCodeRecord.getLineName();
                Date startTime = flowCodeRecord.getStartTime();
                Map<String, Object> detailMap = courseDetail(id);
                //上料记录
                if (detailMap.containsKey("materialInformation")) {
                    List<FeedRecordEntity> feedRecords = (List<FeedRecordEntity>) detailMap.get("materialInformation");
                    List<FeedRecordExportDTO> feedRecordDtos = JSONArray.parseArray(JSONObject.toJSONString(feedRecords), FeedRecordExportDTO.class);
                    if (!CollectionUtils.isEmpty(feedRecordDtos)) {
                        for (FeedRecordExportDTO feedRecordDTO : feedRecordDtos) {
                            feedRecordDTO.setProdureName(produreName);
                            feedRecordDTO.setLineName(lineName);
                            feedRecordDTO.setStartTime(startTime);
                        }
                        feedRecordExports.addAll(feedRecordDtos);
                    }
                }
                //检验信息
                if (detailMap.containsKey("checkingInformation")) {
                    List<CodeTargetRecordEntity> codeTargetRecords = (List<CodeTargetRecordEntity>) detailMap.get("checkingInformation");
                    List<CodeTargetRecordExportDTO> targetRecords = JSONArray.parseArray(JSONObject.toJSONString(codeTargetRecords), CodeTargetRecordExportDTO.class);
                    if (!CollectionUtils.isEmpty(targetRecords)) {
                        for (CodeTargetRecordExportDTO targetRecordExportDTO : targetRecords) {
                            targetRecordExportDTO.setProdureName(produreName);
                            targetRecordExportDTO.setLineName(lineName);
                            targetRecordExportDTO.setStartTime(startTime);
                        }
                        targetRecordExports.addAll(targetRecords);
                    }
                }
                //设备指标
                if (detailMap.containsKey("deviceInformation")) {
                    List<DeviceInformationDTO> deviceInformations = (List<DeviceInformationDTO>) detailMap.get("deviceInformation");
                    List<DeviceInformationExportDTO> deviceInformationDtos = JSONArray.parseArray(JSONObject.toJSONString(deviceInformations), DeviceInformationExportDTO.class);
                    if (!CollectionUtils.isEmpty(deviceInformationDtos)) {
                        for (DeviceInformationExportDTO deviceInformationDto : deviceInformationDtos) {
                            deviceInformationDto.setProdureName(produreName);
                            deviceInformationDto.setLineName(lineName);
                            deviceInformationDto.setStartTime(startTime);
                        }
                        deviceInformationExports.addAll(deviceInformationDtos);
                    }
                }
            }
            //质检信息
            List<RecordWorkOrderUnqualifiedEntity> unqualifieds = unqualifiedCommonService.getListByBarCode(productFlowCode);
            List<UnqualifiedExportDTO> unqualifiedExportDtos = JSONArray.parseArray(JSONObject.toJSONString(unqualifieds), UnqualifiedExportDTO.class);
            //维修信息
            List<MaintainRecordEntity> maintainRecords = maintainRecordService.getListByBarCode(productFlowCode);
            List<MaintainRecordExportDTO> maintainRecordExportDtos = JSONArray.parseArray(JSONObject.toJSONString(maintainRecords), MaintainRecordExportDTO.class);
            //处理产线
            List<Integer> fids = Stream.concat(unqualifiedExportDtos.stream().map(UnqualifiedExportDTO::getFid), maintainRecordExportDtos.stream().map(MaintainRecordExportDTO::getFid))
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Integer, String> facLineMap = new HashMap<>();
            if (!CollectionUtils.isEmpty(fids)) {
                List<FacilitiesEntity> facilities = facilitiesService.listByIds(fids);
                Map<Integer, Integer> facMap = facilities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getProductionLineId));
                List<ProductionLineEntity> lineEntities = productionLineService.listByIds(new HashSet<>(facMap.values()));
                Map<Integer, String> lineMap = lineEntities.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
                for (FacilitiesEntity facility : facilities) {
                    Integer fid = facility.getFid();
                    Integer lineId = facMap.get(fid);
                    facLineMap.put(fid, lineMap.get(lineId));
                }
            }
            unqualifiedExportDtos.forEach(o -> o.setLineName(facLineMap.get(o.getFid())));
            maintainRecordExportDtos.forEach(o -> o.setLineName(facLineMap.get(o.getFid())));

            ProcedureCardDTO build = ProcedureCardDTO.builder()
                    .productFlowCode(productFlowCode)
                    .flowCodeRecordExports(recordExportDTOS)
                    .feedRecordExports(feedRecordExports)
                    .targetRecordExports(targetRecordExports)
                    .deviceInformationExports(deviceInformationExports)
                    .unqualifiedExports(unqualifiedExportDtos)
                    .maintainRecordExports(maintainRecordExportDtos)
                    .build();
            cardDTOS.add(build);
        }
        return cardDTOS;
    }

    /**
     * 根据文件地址下载文件
     *
     * @param fileUrl fast-dfs文件地址
     * @return
     */
    private File getTemplateFile(String fileUrl) {
        try {
            String temFilePath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + UUID.randomUUID() + Constant.XLSX;
            File file = new File(temFilePath);
            byte[] bytes;
            if (StringUtils.isBlank(fileUrl)) {
                //默认模板
                bytes = downloadDefaultExportTemplate("classpath:template/flowCodeRecordDefaultTemplate.xlsx");
            } else {
                //用户模板
                bytes = fastDfsClientService.getFileStream(fileUrl);
            }
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            Files.write(Paths.get(temFilePath), bytes);
            return new File(temFilePath);
        } catch (Exception e) {
            log.error("模板文件不存在", e);
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
    }

    @Override
    public File asposePrintDataToExcel(ExportBillBatchDTO batchDTO) {
        String excelDirectoryPath = null;
        try {
            //处理数据生成Excel
            excelDirectoryPath = dealDataConvertExcel(batchDTO);
            //多个excel文件合并成多个sheet的单个Excel文件
            String pdfDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + batchDTO.getFileName() + Constant.XLSX;
            File[] files = new File(excelDirectoryPath).listFiles();
            if (files.length > 0) {
                return ExcelManageUtils.mergerExcels(files, pdfDirectoryPath);
            }
        } catch (Exception e) {
            log.error("单据转换成Excel失败");
            throw new RuntimeException(e);
        } finally {
            //删除模板文件
            if (excelDirectoryPath != null) {
                FileUtils.deleteQuietly(new File(excelDirectoryPath));
            }
        }
        return null;
    }


    /**
     * 统计初次不良和待维修数量
     *
     * @param workOrderNumber
     * @return
     */
    @Override
    public UnqualifiedMaintainCountResultEntity selectFirstUnqualifiedAndMaintainCount(String workOrderNumber) {
        //获取维修工位机初次不良配置
        String value = businessConfigValueService.getValue(ConfigConstant.MAINTAIN_WORKSTATION_QUALITY_INSPECTION_ENABLE);
        Double firstUnqualifiedCount = null;
        if (Constant.TRUES.equals(value)) {
            firstUnqualifiedCount = this.getReportCount(workOrderNumber, Constant.FIRST_UNQUALIFIED);
        }else {
            String procedureIds = businessConfigValueService.getValue(ConfigConstant.MAINTAIN_WORKSTATION_QUALITY_INSPECTION_PROCEDURE_NAME);
            //通过工单号及工序查询出工单对应生产订单下所有含有一下工序的工单
            List<String> workOrderNumbers = workOrderService.getWorkerNumbersByProcedureName(workOrderNumber, procedureIds);
            firstUnqualifiedCount = this.getReportCounts(workOrderNumbers, Constant.FIRST_UNQUALIFIED);
        }
        //已经质检不良，但是未维修的就是待维修数量
        LambdaQueryWrapper<ProductFlowCodeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ProductFlowCodeEntity::getRelationNumber, workOrderNumber).eq(ProductFlowCodeEntity::getQualityState, ProductFlowCodeQualityStateEnum.FALSE.getCode())
                .isNull(ProductFlowCodeEntity::getMaintainState);
        Long toMaintainCount = productFlowCodeService.count(lambdaQueryWrapper);
        // 待解决不良项
        LambdaQueryWrapper<RecordWorkOrderUnqualifiedEntity> unqualifiedEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        unqualifiedEntityLambdaQueryWrapper.eq(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, workOrderNumber)
                .ne(RecordWorkOrderUnqualifiedEntity::getDefectType,Constant.QUALIFIED_CODE)
                .eq(RecordWorkOrderUnqualifiedEntity::getState, DealEnum.UN_DEAL.getCode());
        Long unDealDefectCount =  recordWorkOrderUnqualifiedMapper.selectCount(unqualifiedEntityLambdaQueryWrapper);
        return UnqualifiedMaintainCountResultEntity.builder()
                .firstUnqualifiedCount(firstUnqualifiedCount)
                .toMaintainCount(Double.valueOf(toMaintainCount))
                .toMaintainDefectCount(Double.valueOf(unDealDefectCount<=0?"0":unDealDefectCount+""))
                .build();
    }

    @Override
    public IPage<ProductFlowCodeRecordEntity> pageList(Integer currentMinId, Integer limit, CodeRecordSelectDTO codeRecordSelectDTO) {
        log.info("MIN_ID:{}", currentMinId);
        IPage<ProductFlowCodeRecordEntity> page = new Page<>();
        List<ProductFlowCodeRecordEntity> list = this.baseMapper.pageList(currentMinId, limit, codeRecordSelectDTO);
        showStateAndNameBatch(list);
        page.setRecords(list);
        codeRecordSelectDTO.setCurrentMinId(list.stream()
                .mapToInt(ProductFlowCodeRecordEntity::getId)
                .min()
                .orElse(0));
        LambdaQueryChainWrapper<ProductFlowCodeRecordEntity> lambdaQueryChainWrapper = this.lambdaQuery()
                .eq(StringUtils.isNotBlank(codeRecordSelectDTO.getRelationNumber()), ProductFlowCodeRecordEntity::getRelationNumber, codeRecordSelectDTO.getRelationNumber())
                .eq(StringUtils.isNotBlank(codeRecordSelectDTO.getProductOrderNumber()), ProductFlowCodeRecordEntity::getProductOrderNumber, codeRecordSelectDTO.getProductOrderNumber())
                .eq(StringUtils.isNotBlank(codeRecordSelectDTO.getProductFlowCode()), ProductFlowCodeRecordEntity::getProductFlowCode, codeRecordSelectDTO.getProductFlowCode())
                .eq(StringUtils.isNotBlank(codeRecordSelectDTO.getRelationNumber()), ProductFlowCodeRecordEntity::getRelationNumber, codeRecordSelectDTO.getRelationNumber())
                .eq(StringUtils.isNotBlank(codeRecordSelectDTO.getMaterialCode()), ProductFlowCodeRecordEntity::getMaterialCode, codeRecordSelectDTO.getMaterialCode())
                .eq(StringUtils.isNotBlank(codeRecordSelectDTO.getMaterialName()), ProductFlowCodeRecordEntity::getMaterialName, codeRecordSelectDTO.getMaterialName())
                .between(StringUtils.isNotBlank(codeRecordSelectDTO.getStartTime()) && StringUtils.isNotBlank(codeRecordSelectDTO.getEndTime())
                        , ProductFlowCodeRecordEntity::getReportTime, codeRecordSelectDTO.getStartTime(), codeRecordSelectDTO.getEndTime())
                .in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getType()), ProductFlowCodeRecordEntity::getType, codeRecordSelectDTO.getType())
                .in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getFacId()), ProductFlowCodeRecordEntity::getFacId, codeRecordSelectDTO.getFacId())
                .in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getIds()), ProductFlowCodeRecordEntity::getId, codeRecordSelectDTO.getIds())
                .in(!CollectionUtils.isEmpty(codeRecordSelectDTO.getLineId()), ProductFlowCodeRecordEntity::getLineId, codeRecordSelectDTO.getLineId());
        if (StringUtils.isNotBlank(codeRecordSelectDTO.getProdureName())) {
            LambdaQueryWrapper<CraftProcedureEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(CraftProcedureEntity::getProcedureName, codeRecordSelectDTO.getProdureName());
            List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.list(lambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(craftProcedureEntityList)) {
                lambdaQueryChainWrapper.in(ProductFlowCodeRecordEntity::getProdureId, craftProcedureEntityList.stream().map(CraftProcedureEntity::getId).collect(Collectors.toList()));
            }
        }
        page.setTotal(lambdaQueryChainWrapper.count());
        return page;
    }

    @Override
    public List<ProductFlowCodeRecordImportDTO> convertToExportDTO(List<ProductFlowCodeRecordEntity> list) {
        List<ProductFlowCodeRecordImportDTO> result = list.stream().map((ProductFlowCodeRecordEntity productFlowCodeRecordEntity) -> {
            ProductFlowCodeRecordImportDTO importDTO = ProductFlowCodeRecordImportDTO.builder().build();
            BeanUtils.copyProperties(productFlowCodeRecordEntity,importDTO);
            String supplementaryReportName = "否";
            if (importDTO.getCodeRecordExtendEntity() != null && Boolean.TRUE.equals(importDTO.getCodeRecordExtendEntity().getSupplementaryReport())) {
                supplementaryReportName = "是";
            }
            importDTO.setSupplementaryReportName(supplementaryReportName);
            return importDTO;
        }).collect(Collectors.toList());
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateEntityById(ProductFlowCodeRecordEntity entity) {
        ProductFlowCodeRecordEntity oldEntity = this.getById(entity.getId());
        if (oldEntity == null) {
            return;
        }
        entity.setReportTime(new Date());
        if (ScannerQualityStateEnum.QUALIFIED.getCode().equals(entity.getQualityState())) {
            entity.setIsReport(true);
            entity.setIsQuality(false);
            entity.setIsUnqualified(false);
            entity.setFirstUnqualified(false);
            //刷掉不良数
            this.lambdaUpdate()
                    .eq(ProductFlowCodeRecordEntity::getProductFlowCode, entity.getProductFlowCode())
                    .eq(ProductFlowCodeRecordEntity::getIsUnqualified, true)
                    .set(ProductFlowCodeRecordEntity::getIsUnqualified, false)
                    .update();
            //刷掉条码检查状态
            productFlowCodeService.lambdaUpdate()
                    .eq(ProductFlowCodeEntity::getProductFlowCode, entity.getProductFlowCode())
                    .set(ProductFlowCodeEntity::getQualityState, ProductFlowCodeQualityStateEnum.TRUE.getCode())
                    .set(ProductFlowCodeEntity::getMaintainState, null).update();
        } else {
            entity.setIsReport(false);
            entity.setIsQuality(true);
            entity.setIsUnqualified(true);
            entity.setFirstUnqualified(true);
            //刷掉产出数
            LambdaUpdateWrapper<ProductFlowCodeRecordEntity> lambdaUpdateWrapper1 = new LambdaUpdateWrapper<>();
            lambdaUpdateWrapper1.eq(ProductFlowCodeRecordEntity::getProductFlowCode, entity.getProductFlowCode())
                    .eq(ProductFlowCodeRecordEntity::getIsReport, true).set(ProductFlowCodeRecordEntity::getIsReport, false);
            productFlowCodeRecordMapper.update(null, lambdaUpdateWrapper1);
            //刷掉条码检查状态
            productFlowCodeService.lambdaUpdate()
                    .eq(ProductFlowCodeEntity::getProductFlowCode, entity.getProductFlowCode())
                    .set(ProductFlowCodeEntity::getQualityState, ProductFlowCodeQualityStateEnum.FALSE.getCode())
                    .set(ProductFlowCodeEntity::getMaintainState, null).update();
        }
        this.updateById(entity);
        // 刷新工单报工
        this.reportLineMca(entity.getRelationNumber(), entity.getReportTime());
        // 刷新工单不良数
        this.unqualifiedLine(entity.getRelationNumber(), entity.getReportTime());
    }

    @Override
    public void updateRecordState(Integer codeRecordId, Integer state) {
        ProductFlowCodeRecordEntity entity = ProductFlowCodeRecordEntity.builder().id(codeRecordId).state(state).build();
        this.updateById(entity);
        ProductFlowCodeRecordEntity recordEntity = this.getById(codeRecordId);
        if (recordEntity.getIsReport()) {
            // 刷新工单报工
            this.reportLineMca(recordEntity.getRelationNumber(), entity.getReportTime());
        }
        //刷新投入数
        if (recordEntity.getIsInput()) {
            this.inputLine(recordEntity.getRelationNumber(), entity.getReportTime());
        }
    }



    @Override
    public ProductFlowCodeRecordEntity getBy(String workOrderNumber, String macStar, Integer fid, ProductFlowCodeRecordStateEnum productFlowCodeRecordStateEnum) {
        return this.lambdaQuery()
                .eq(ProductFlowCodeRecordEntity::getRelationNumber,workOrderNumber)
                .eq(ProductFlowCodeRecordEntity::getProductFlowCode,macStar)
                .eq(ProductFlowCodeRecordEntity::getFacId,fid)
                .eq(ProductFlowCodeRecordEntity::getState,productFlowCodeRecordStateEnum.getCode())
                .one();
    }

    @Override
    public WorkOrderProcedureProcessDTO procedureProcess(String workOrderNumber) {
        List<CraftProcedureEntity> craftProcedureEntities = productFlowCodeService.getUsedCraftProcedureListByWorkOrder(workOrderNumber);
        if (CollectionUtils.isEmpty(craftProcedureEntities)) {
            return null;
        }
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        Map<Integer, Double> procedureCountMap = this.baseMapper.procedureProcess(workOrderNumber).stream().filter(o -> o.getCraftProcedureId() != null)
                .collect(Collectors.toMap(ProcedureProcessVO::getCraftProcedureId, ProcedureProcessVO::getFinishSum));
        List<ProcedureProcessVO> processVOS = new ArrayList<>();
        for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
            Double finishSum;
            // 手动报工时，所有工序都增加对应数量，为工单完成数
            if (CollectionUtils.isEmpty(procedureCountMap)) {
                finishSum = workOrderEntity.getFinishCount();
            } else {
                finishSum = procedureCountMap.getOrDefault(craftProcedureEntity.getId(), 0.0);
            }
            processVOS.add(ProcedureProcessVO.builder().craftProcedureId(craftProcedureEntity.getId())
                    .procedureName(craftProcedureEntity.getProcedureName())
                    .finishSum(finishSum)
                    .build());
        }
        String procedureProcessDetail = processVOS.stream()
                .map(o -> o.getProcedureName() + "(" + o.getFinishSum() + ")")
                .collect(Collectors.joining(Constants.CROSSBAR));
        return WorkOrderProcedureProcessDTO.builder().procedureProcessDetail(procedureProcessDetail).processVOS(processVOS).build();
    }

    @Override
    public List<WorkOrderProcedureProcessDTO> batchProcedureProcess(String productFlowCode) {
        ProductFlowCodeEntity codeEntity = productFlowCodeService.getByProductFlowCode(productFlowCode);
        if (codeEntity == null) {
            throw new ResponseException("找不到条码" + productFlowCode + "对应信息");
        }
        String relationNumber = codeEntity.getRelationNumber();
        List<WorkOrderProcedureProcessDTO> list = new ArrayList<>();
        // 生产批次
        if (ProductFlowCodeTypeEnum.FINISHED.getCode() == codeEntity.getType()) {
            List<CraftProcedureEntity> craftProcedureEntities = productFlowCodeService.getCraftProcedureListByWorkOrder(relationNumber);
            if (CollectionUtils.isEmpty(craftProcedureEntities)) {
                return list;
            }
            Long passCount = reportLineService.lambdaQuery().eq(ReportLineEntity::getBatch, productFlowCode).count();
            List<ProcedureProcessVO> processVOS = new ArrayList<>();
            for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
                processVOS.add(ProcedureProcessVO.builder().craftProcedureId(craftProcedureEntity.getId())
                        .procedureName(craftProcedureEntity.getProcedureName())
                        .procedureId(craftProcedureEntity.getProcedureId())
                        .procedureAlias(craftProcedureEntity.getAlias())
                        .passCount(passCount)
                        .build());
            }
            list.add(WorkOrderProcedureProcessDTO.builder().processVOS(processVOS).build());
            return list;
        } else if (ProductFlowCodeTypeEnum.PRODUCT_BAR_CODE.getCode() == codeEntity.getType()) {
            // 订单批次
            List<WorkOrderEntity> workOrderEntities = orderWorkOrderService.listWorkOrderByOrderNumber(relationNumber);
            Set<Integer> craftIds = workOrderEntities.stream().filter(o -> o.getCraftId() != null).map(WorkOrderEntity::getCraftId).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(craftIds)) {
                return list;
            }
            // 统计批次的工艺工序报工次数
            Map<Integer, Long> procedurePassCountMap = reportLineService.batchProcedureCount(productFlowCode).stream()
                    .collect(Collectors.toMap(ProcedureProcessVO::getCraftProcedureId, ProcedureProcessVO::getPassCount));
            for (Integer craftId : craftIds) {
                List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.getProcedureList(craftId);
                List<ProcedureProcessVO> processVOS = new ArrayList<>();
                for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
                    processVOS.add(ProcedureProcessVO.builder().craftProcedureId(craftProcedureEntity.getId())
                            .procedureName(craftProcedureEntity.getProcedureName())
                            .procedureId(craftProcedureEntity.getProcedureId())
                            .procedureAlias(craftProcedureEntity.getAlias())
                            .passCount(procedurePassCountMap.getOrDefault(craftProcedureEntity.getId(), 0L))
                            .build());
                }
                list.add(WorkOrderProcedureProcessDTO.builder().processVOS(processVOS).build());
            }
            return list;
        } else {
            return list;
        }
    }

    @Override
    public List<ProductFlowCodeRecordEntity> getRecordDetails(Integer minId) {
        FeedRecordService feedRecordService = SpringUtil.getBean(FeedRecordService.class);
        List<ProductFlowCodeRecordEntity> list = this.lambdaQuery().gt(ProductFlowCodeRecordEntity::getId, minId).list();
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        List<Integer> ids = list.stream().map(ProductFlowCodeRecordEntity::getId).collect(Collectors.toList());
        Map<Integer, List<CodeTargetRecordEntity>> targetMap = codeTargetRecordService.lambdaQuery().in(CodeTargetRecordEntity::getCodeRecordId, ids).list()
                .stream().collect(Collectors.groupingBy(CodeTargetRecordEntity::getCodeRecordId));
        Map<Integer, List<FeedRecordEntity>> feedMap = feedRecordService.lambdaQuery().in(FeedRecordEntity::getCodeRecordId, ids).list()
                .stream().collect(Collectors.groupingBy(FeedRecordEntity::getCodeRecordId));
        for (ProductFlowCodeRecordEntity entity : list) {
            entity.setCodeTargetRecordList(targetMap.getOrDefault(entity.getId(), Collections.emptyList()));
            entity.setFeedRecordEntityList(feedMap.getOrDefault(entity.getId(), Collections.emptyList()));
        }
        return list;
    }

    @Override
    public Page<ProductFlowCodeRecordVO> getList(ProductFlowCodeRecordQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<ProductFlowCodeRecordVO> page = this.baseMapper.getList(sql, dto.getPage());
        setAdditionInfo(page.getRecords(), dto.getQueryAddition());
        return page;
    }

    private void setAdditionInfo(List<ProductFlowCodeRecordVO> list, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //工艺工序
        Map<Integer,CraftProcedureEntity> craftProcedureEntityMap = new HashMap<>();
        if (queryAddition.contains("craftProcedureVO")) {
            List<Integer> craftProcedureIds = list.stream().map(ProductFlowCodeRecordVO::getProdureId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            craftProcedureEntityMap = craftProcedureService.getCraftProcedureIdMap(craftProcedureIds);
        }
        for(ProductFlowCodeRecordVO recordVO : list){
            recordVO.setCraftProcedureVO(JacksonUtil.convertObject(craftProcedureEntityMap.get(recordVO.getProdureId()), CraftProcedureVO.class));
        }
    }

    @Override
    public List<List<ProcedureProcessVO>> productOrderProcedureProcess(String productOrderNumber) {
        // 查询订单下所有工单
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery().eq(WorkOrderEntity::getProductOrderNumber, productOrderNumber).list();
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return new ArrayList<>();
        }
        Set<Integer> craftIdSet = workOrderEntities.stream().map(WorkOrderEntity::getCraftId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(craftIdSet)) {
            return new ArrayList<>();
        }
        // 统计订单工序过站数量
        Map<Integer, Double> procedureCountMap = this.baseMapper.productOrderProcedureProcess(productOrderNumber).stream().filter(o -> o.getCraftProcedureId() != null)
                .collect(Collectors.toMap(ProcedureProcessVO::getCraftProcedureId, ProcedureProcessVO::getFinishSum));
        List<List<ProcedureProcessVO>> list = new ArrayList<>();
        for (Integer craftId : craftIdSet) {
            List<ProcedureProcessVO> processVOS = new ArrayList<>();
            //  工艺工序
            List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.getProcedureList(craftId);
            for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
                Double finishSum = procedureCountMap.getOrDefault(craftProcedureEntity.getId(), 0.0);
                processVOS.add(ProcedureProcessVO.builder().craftProcedureId(craftProcedureEntity.getId())
                        .procedureName(craftProcedureEntity.getProcedureName())
                        .finishSum(finishSum)
                        .build());
            }
            list.add(processVOS);
        }
        return list;
    }

}
