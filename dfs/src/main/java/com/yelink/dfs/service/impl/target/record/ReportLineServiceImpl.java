package com.yelink.dfs.service.impl.target.record;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.constant.reportline.OrderReportTypeEnum;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderOperatorEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderWrapperDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordExportReq;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordPrintSelectDTO;
import com.yelink.dfs.entity.reporter.excel.ReporterRecordExcelVO;
import com.yelink.dfs.entity.statement.dto.MaterialTypeConfigFieldExportDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.target.record.ReportLineProcessAssemblyEntity;
import com.yelink.dfs.entity.target.record.dto.ReportBatchRecordSelectDTO;
import com.yelink.dfs.entity.target.record.dto.ReportCompletePushDownSelectDTO;
import com.yelink.dfs.entity.target.record.vo.ReportCompleteBatchRecordVO;
import com.yelink.dfs.entity.target.record.vo.ReportCompletePushDownRecordVO;
import com.yelink.dfs.entity.target.record.vo.ReportCompleteSummary2VO;
import com.yelink.dfs.entity.target.record.vo.ReportCompleteSummaryVO;
import com.yelink.dfs.filter.search.impl.ReportRecordSearchHandler;
import com.yelink.dfs.mapper.target.UnqualifiedImgMapper;
import com.yelink.dfs.mapper.target.record.ReportLineMapper;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.open.v2.order.dto.ReportQueryDTO;
import com.yelink.dfs.open.v2.order.vo.ReportLineVO;
import com.yelink.dfs.service.barcode.BarCodeAnalysisService;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.barcode.LabelService;
import com.yelink.dfs.service.barcode.LabelTypeConfigService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderOperatorService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.service.receipt.ReceiptProjectContractService;
import com.yelink.dfs.service.target.record.ReportLineProcessAssemblyService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.barcode.LabelInfoEnum;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderOperatorTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.constant.pms.ReceiptTypePMSEnum;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.dto.dfs.CodeInfoSelectDTO;
import com.yelink.dfscommon.dto.dfs.PrintInfoDTO;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelect2DTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.dfscommon.utils.Rational;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.filter.domain.WebPageResult;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@Service
public class ReportLineServiceImpl extends ServiceImpl<ReportLineMapper, ReportLineEntity> implements ReportLineService {

    /**
     * 打印时需要替换的占位符 ${ }
     */
    private static final Pattern PATTERN = Pattern.compile("\\$\\{(.*?)\\}");

    @Resource
    private ReportLineMapper reportLineMapper;
    @Resource
    private DictService dictService;
    @Resource
    private UnqualifiedImgMapper unqualifiedImgMapper;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;
    @Resource
    private MaterialService materialService;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Resource
    private ModelService modelService;
    @Resource
    @Lazy
    private ProductionLineService lineService;
    @Resource
    private LabelService labelService;
    @Resource
    private ReportLineProcessAssemblyService reportLineProcessAssemblyService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @Resource
    private LabelTypeConfigService labelTypeConfigService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    protected WorkOrderOperatorService workOrderOperatorService;
    @Resource
    protected SkuService skuService;
    @Resource
    protected OrderPushDownRecordService orderPushDownRecordService;
    @Lazy
    @Resource
    protected BarCodeService barCodeService;
    @Resource
    private ReceiptProjectContractService receiptProjectContractService;
    @Lazy
    @Resource
    private ReportRecordSearchHandler reportRecordSearchHandler;


    @Override
    public List<ReportLineEntity> getByWorkOrder(String workOrderNumber, List<String> collect) {
        return this.lambdaQuery()
                .eq(ReportLineEntity::getWorkOrder, workOrderNumber)
                .in(!CollectionUtils.isEmpty(collect), ReportLineEntity::getBatch, collect)
                .list();
    }

    @Override
    public ReportLineEntity addAutoReportLine(WorkOrderEntity entity, Double count, Double unqualified, Date now, Integer deviceId, Integer relevanceDeviceId, String relevanceDeviceCode) {
        //查询投产人
        List<String> operators = workOrderOperatorService.lambdaQuery()
                .select(WorkOrderOperatorEntity::getOperator)
                .eq(WorkOrderOperatorEntity::getOperatorType, WorkOrderOperatorTypeEnum.INPUT.getCode())
                .eq(WorkOrderOperatorEntity::getWorkOrderNumber, entity.getWorkOrderNumber())
                .list().stream().map(WorkOrderOperatorEntity::getOperator).collect(toList());
        String operatorsStr = operators.stream().collect(Collectors.joining(Constants.SEP));

        String operatorNames = null;
        if (!CollectionUtils.isEmpty(operators)) {
            Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(operators);
            List<String> operatorNameList = new ArrayList<>();
            for (String userName : operators) {
                operatorNameList.add(userNameNickMap.get(userName));
            }
            operatorNames = String.join(Constant.SEP, operatorNameList);
        }
        ReportLineEntity build = ReportLineEntity.builder()
                .type(ReportType.AUTO.getType())
                .lineId(entity.getLineId())
                .lineName(entity.getLineName())
                .workOrder(entity.getWorkOrderNumber())
                .finishCount(count)
                .unqualified(unqualified)
                .autoCount(count)
                .autoUnqualified(unqualified)
                .reportDate(dictService.getRecordDate(now))
                .orderReportType(OrderReportTypeEnum.COMMON.getCode())
                .workCenterId(entity.getWorkCenterId())
                .workCenterName(entity.getWorkCenterName())
                .workCenterType(entity.getWorkCenterType())
                .workCenterTypeName(WorkCenterTypeEnum.getNameByCode(entity.getWorkCenterType()))
                .resourceTypeName(WorkCenterTypeEnum.DEVICE.getName())
                .resourceDeviceId(relevanceDeviceId)
                .resourceDeviceCode(relevanceDeviceCode)
                .resourceDeviceName(relevanceDeviceId == null ? null : deviceService.getDeviceByRedis(relevanceDeviceId).getDeviceName())
                .operator(operatorsStr)
                .operatorName(operatorNames)
                .reportTime(now)
                .createTime(now)
                .updateTime(now)
                .build();

        if (WorkCenterTypeEnum.DEVICE.getCode().equals(entity.getWorkCenterType())) {
            build.setDeviceId(deviceId);
            DeviceEntity device = deviceService.getDeviceByRedis(deviceId);
            if (device != null) {
                build.setDeviceName(device.getDeviceName());
            }
        }
        if (WorkCenterTypeEnum.TEAM.getCode().equals(entity.getWorkCenterType())) {
            List<WorkOrderBasicUnitRelationEntity> list = workOrderBasicUnitRelationService.lambdaQuery()
                    .select(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName)
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, entity.getWorkOrderNumber()).list();
            if (CollectionUtils.isEmpty(list)) {
                return null;
            }
            build.setTeamId(list.get(0).getProductionBasicUnitId());
            build.setTeamName(list.get(0).getProductionBasicUnitName());
        }

        this.save(build);
        return build;
    }

    @Override
    public int updateReportLineByProgress(ReportLineEntity entity, Double finishCount, Date now) {
        return reportLineMapper.updateReportLineByProgress(entity, finishCount, now);
    }

    @Override
    public int updateUnqualifiedLineByProgress(ReportLineEntity entity, Double Unqualified, Date now) {
        return reportLineMapper.updateUnqualifiedLineByProgress(entity, Unqualified, now);
    }

    @Override
    public ReportLineEntity getReportLineDetail(String id) {
        ReportLineEntity reportLineEntity = this.getById(id);
        if (reportLineEntity != null) {
            List<String> urlList = unqualifiedImgMapper.selectUrlList(reportLineEntity.getId());
            reportLineEntity.setPicUrls(urlList.toArray(new String[urlList.size()]));
            //工装
            List<ReportLineProcessAssemblyEntity> reportLineProcessAssemblyEntities = reportLineProcessAssemblyService.lambdaQuery()
                    .eq(ReportLineProcessAssemblyEntity::getReportLineId, reportLineEntity.getId())
                    .list();
            reportLineEntity.setProcessAssemblyList(reportLineProcessAssemblyEntities.stream().map(ReportLineProcessAssemblyEntity::getCode).collect(Collectors.toList()));

        }
        return reportLineEntity;
    }

    @Override
    public void saveOrUpdateReportLine(WorkOrderEntity entity, double count, Date reportDate, Date now) {
        ReportLineEntity build = ReportLineEntity.builder()
                .type(ReportType.AUTO.getType())
                .lineId(entity.getLineId())
                .workOrder(entity.getWorkOrderNumber())
                .finishCount(count)
                .reportDate(reportDate)
                .reportTime(now)
                .createTime(now)
                .updateTime(now)
                .build();
        LambdaUpdateWrapper<ReportLineEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ReportLineEntity::getType, ReportType.AUTO.getType())
                .eq(ReportLineEntity::getReportDate, reportDate)
                .eq(ReportLineEntity::getWorkOrder, entity.getWorkOrderNumber());

        ReportLineEntity one = this.getOne(wrapper);
        if (one == null) {
            this.save(build);
        } else {
            build.setId(one.getId());
            this.updateById(build);
        }
    }

    @Override
    public ReportLineEntity getLastByWorkOrderAndType(String workOrderNumber, String type) {
        return this.lambdaQuery()
                .eq(ReportLineEntity::getWorkOrder, workOrderNumber)
                .eq(ReportLineEntity::getType, type)
                .orderByDesc(ReportLineEntity::getReportDate)
                .orderByDesc(ReportLineEntity::getCreateTime)
                .orderByDesc(ReportLineEntity::getId)
                .last("limit 1").one();
    }


    /**
     * 获取产线某天的全部包工记录
     *
     * @param date
     */
    @Override
    public List<ReportLineEntity> listByDate(Date date, Integer lineId) {
        LambdaQueryWrapper<ReportLineEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ReportLineEntity::getReportDate, DateUtil.formatToDate(date, DateUtil.DATE_FORMAT));
        WrapperUtil.eq(lambdaQueryWrapper, ReportLineEntity::getLineId, lineId);
        return this.list(lambdaQueryWrapper);
    }

    /**
     * 按人员统计产出
     *
     * @param lineModelId
     * @param recordDate
     * @return
     */
    @Override
    public List<ReportLineEntity> getFinishCountGroupByUser(Integer lineModelId, Date recordDate) {
        return this.baseMapper.getFinishCountGroupByUser(lineModelId, recordDate);
    }

    @Override
    public PrintDTO print(ReporterRecordPrintSelectDTO selectDTO) {
        ReportLineEntity reportLineEntity = this.getById(selectDTO.getReportLineId());

        // 新版本通过前端选择的标签规则进行打印
        LabelEntity labelEntity = labelService.lambdaQuery().eq(LabelEntity::getRuleId, selectDTO.getRuleId()).one();
        if (labelEntity == null) {
            throw new ResponseException(RespCodeEnum.NOT_FIND_BAR_CODE_RULE);
        }
        LabelTypeConfigEntity labelTypeConfigEntity = labelTypeConfigService.detail(labelEntity.getCodeType());
        BarCodeAnalysisService barCodeAnalysisService = SpringUtil.getBean(BarCodeAnalysisService.class);
        List<ReporterRecordVO> reporterRecord = null;
        Map<String, PrintInfoDTO> printInfoMap = new HashMap<>();
        if (CodeRelationTypeEnum.REPORTER_RECORDVO.getCodeStr().equals(labelTypeConfigEntity.getRelateType())) {
            reporterRecord = this.getReporterRecord(ReporterRecordDTO.builder().workOrderNumber(reportLineEntity.getWorkOrder()).reportLineIds(Collections.singletonList(reportLineEntity.getId())).build()).getRecords();
            printInfoMap.put(reportLineEntity.getWorkOrder(), PrintInfoDTO.builder().reporterRecordVO(CollectionUtils.isEmpty(reporterRecord) ? new ReporterRecordVO() : reporterRecord.get(0)).build());
        } else {
            List<String> relateNumbers = Stream.of(reportLineEntity.getWorkOrder()).collect(Collectors.toList());
            // 查询标签单据打印信息
            printInfoMap = barCodeAnalysisService.getPrintInfoMap(labelTypeConfigEntity.getRelateType(), relateNumbers);
        }
        // 每次打印，序号初始化为1
        int i = 1;
        // 获取打印模板, 替换打印模板里${ }的数据
        PrintDTO printDTO = JSON.parseObject(labelEntity.getContent(), PrintDTO.class);
        List<PrintDTO.ParamDto.Content> printElements = printDTO.getPanels().get(0).getPrintElements();
        for (PrintDTO.ParamDto.Content content : printElements) {
            String data = content.getOptions().getTitle();
            if (StringUtils.isBlank(data)) {
                continue;
            }
            // 替换占位符, 替换值为查询对象的某个属性值
            Matcher matcher = PATTERN.matcher(data);
            while (matcher.find()) {
                String placeholder = matcher.group();
                // 序号加1
                if (placeholder.equals(LabelInfoEnum.SERIAL_NO.getPlaceholder())) {
                    data = String.valueOf(i);
                    i++;
                    continue;
                }
                CodeInfoSelectDTO build = CodeInfoSelectDTO.builder()
                        .ruleType(labelEntity.getCodeType())
                        .relateType(labelTypeConfigEntity.getRelateType())
                        .relateNumber(reportLineEntity.getWorkOrder())
                        .workOrderReportId(reportLineEntity.getId())
                        .batch(reportLineEntity.getBatch())
                        .placeholder(placeholder)
                        .sliceDigits(content.getOptions().getSliceDigits())
                        .printInfoDto(printInfoMap.getOrDefault(reportLineEntity.getWorkOrder(), new PrintInfoDTO()))
                        .build();
                // 判断该标签是否存在公式，如果存在运算公式，将对数据进行四则运算
                // 如果公式为空，则直接进行真实值替换占位符的逻辑
                String placeholderValue = barCodeAnalysisService.replacePlaceholder(content, build);
                data = data.replace(placeholder, placeholderValue);
            }
            content.getOptions().setTitle(data);
            // 字体大小如果为空,则设置默认值
            if (content.getOptions().getFontSize() == null) {
                content.getOptions().setFontSize(9.0);
            }
        }
        PrintDTO dto = labelService.getPrintDtoByOpenApi(PrintDTO.builder()
                .ruleType(labelEntity.getCodeType())
                .ruleCode(labelEntity.getRuleCode())
                .panels(printDTO.getPanels())
                .build());
        if (Objects.nonNull(selectDTO.getIsPreview()) && selectDTO.getIsPreview()) {
            return dto;
        }
        // 标记为已打印
        this.lambdaUpdate().eq(ReportLineEntity::getId, reportLineEntity.getId()).set(ReportLineEntity::getIsPrint, true).update();
        // 记录打印的编号
        dto.setPrintCodes(StringUtils.join(reportLineEntity.getWorkOrder(), Constant.SEP));
        return dto;
    }

    @Override
    public ReportLineEntity getFirstByWorkOrder(List<String> workOrderNumbers, String productBatchCode) {
        if (CollectionUtils.isEmpty(workOrderNumbers) || StringUtils.isEmpty(productBatchCode)) {
            return null;
        }
        return this.lambdaQuery().in(ReportLineEntity::getWorkOrder, workOrderNumbers)
                .eq(ReportLineEntity::getBatch, productBatchCode)
                .orderByDesc(ReportLineEntity::getReportTime)
                .orderByDesc(ReportLineEntity::getId)
                .last("limit 1")
                .one();
    }

    @Override
    public Page<ReporterRecordVO> getReporterRecord(ReporterRecordDTO dto) {
        // 返回结果
        List<ReporterRecordVO> resultList = new LinkedList<>();
        // 2、工单表
        LambdaQueryWrapper<WorkOrderEntity> woeWrapper = workOrderConditionQuery(dto);
        List<WorkOrderEntity> orderEntityList = workOrderService.list(woeWrapper);
        if (CollectionUtils.isEmpty(orderEntityList)) {
            return new Page<>();
        }
        Map<String, WorkOrderEntity> workOrderMap = orderEntityList.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        // 3、报工表
        QueryWrapper<ReportLineEntity> queryWrapper = new QueryWrapper<>();
        // 生产工单报工记录查询条件
        LambdaQueryWrapper<ReportLineEntity> rleWrapper = reportLineConditionQuery(dto, workOrderMap, queryWrapper);
        // 3.2 分页
        Page<ReportLineEntity> page = new Page<>();
        if (null == dto.getCurrent() || null == dto.getSize()) {
            List<ReportLineEntity> list = this.list(rleWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = dto.limitPage(ReportLineEntity.class);
            this.page(page, rleWrapper);
        }
        Map<String, MaterialEntity> materialMap = new HashMap<>();
        List<String> materialCodes = orderEntityList.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(materialCodes)) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
            materialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        }
        // 根据生产工单列表，从工单工序关联表获取Map<生产工单id,工序实体>
        List<Integer> wordIds = orderEntityList.stream().map(WorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
        List<WorkOrderProcedureRelationEntity> relationEntities = workOrderProcedureRelationService.lambdaQuery()
                .in(WorkOrderProcedureRelationEntity::getWorkOrderId, wordIds)
                .list();
        Map<Integer, String> relationEntityMap = relationEntities.stream().collect(Collectors
                .toMap(WorkOrderProcedureRelationEntity::getWorkOrderId, WorkOrderProcedureRelationEntity::getCraftProcedureName, (e1, e2) -> e1 + Constant.SEP + e2));
        // 客户物料
//        List<String> customerCodes = orderEntityList.stream().map(WorkOrderEntity::getCustomerCode).distinct().collect(Collectors.toList());
//        List<CustomerMaterialListEntity> allCustomerMaterials = CollectionUtils.isEmpty(customerCodes)? Collections.emptyList() :
//                customerMaterialListService.lambdaQuery().eq(CustomerMaterialListEntity::getCustomerCode, customerCodes).list();
//        // 按客户编码分组
//        Map<String, List<CustomerMaterialListEntity>> customerCodeMaterialsGroup = allCustomerMaterials.stream().collect(Collectors.groupingBy(CustomerMaterialListEntity::getCustomerCode));
//        // 客户物料编码
//        List<String> customerMaterialCodes = allCustomerMaterials.stream().map(CustomerMaterialListEntity::getMaterialCode).distinct().collect(Collectors.toList());


        // 4、组装数据
        List<ReportLineEntity> records = page.getRecords();
        // 4.1 获取到必要的工单信息
        Set<String> finalWorkOrderSet = records.stream().map(ReportLineEntity::getWorkOrder).collect(Collectors.toSet());
        List<WorkOrderEntity> finalWorkOrders = orderEntityList.stream().filter(e -> finalWorkOrderSet.contains(e.getWorkOrderNumber())).collect(Collectors.toList());
        workOrderService.showWorkOrdersExtraName(finalWorkOrders, ShowExtraNameDTO.builder().procedure(true).workCenterType(true).build());
        // 设置工单项目合同
        workOrderService.setProjectContract(finalWorkOrders);
        Map<String, WorkOrderEntity> finalWorkOrderMaps = finalWorkOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        workOrderService.showWorkOrdersExtraName(finalWorkOrders, ShowExtraNameDTO.builder().team(true).line(true).device(true).build());
        for (ReportLineEntity record : records) {
            List<String> urlList = unqualifiedImgMapper.selectUrlList(record.getId());
            record.setPicUrls(urlList.toArray(new String[urlList.size()]));
            String workOrderNumber = record.getWorkOrder();
            WorkOrderEntity workOrderEntity = finalWorkOrderMaps.get(workOrderNumber);
            if (workOrderEntity == null) {
                continue;
            }
            ProductionLineEntity productionLineEntity = lineService.getById(record.getLineId());
            ModelEntity lineModelEntity = productionLineEntity != null ? modelService.getById(productionLineEntity.getModelId()) : null;
            String materialCode = workOrderEntity.getMaterialCode();
            MaterialEntity materialEntity = materialMap.get(materialCode);
            //工装
            List<ReportLineProcessAssemblyEntity> reportLineProcessAssemblyEntities = reportLineProcessAssemblyService.lambdaQuery()
                    .eq(ReportLineProcessAssemblyEntity::getReportLineId, record.getId())
                    .list();
            // 设置表单拓展字段名称
            Map<String, String> fieldRuleConfMap = formFieldRuleConfigService.getExtendFieldNameMap("workOrderReport.list");
            record.setProcessAssemblyList(reportLineProcessAssemblyEntities.stream().map(ReportLineProcessAssemblyEntity::getCode).collect(Collectors.toList()));
            OrderReportTypeEnum orderReportTypeEnum = Optional.ofNullable(OrderReportTypeEnum.getByCode(record.getOrderReportType())).orElse(OrderReportTypeEnum.COMMON);
//            List<CustomerMaterialListEntity> customerMaterials = customerCodeMaterialsGroup.getOrDefault(workOrderEntity.getCustomerCode(), Collections.emptyList());
            // 计量系数
            Double scaleFactor = null;
            if (materialEntity != null) {
                Rational rational = new Rational(materialEntity.getUnitNumerator(), materialEntity.getUnitDenominator());
                scaleFactor = rational.doubleValue();
            }
            // 设置拓展字段中文名
            setExtendFieldName(fieldRuleConfMap, record);

            ReporterRecordVO vo = ReporterRecordVO.builder()
                    .workOrderId(workOrderEntity.getWorkOrderId())
                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                    .state(workOrderEntity.getState() == null ? null : WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()))
                    .materialCode(materialCode)
                    .materialFields(JacksonUtil.convertObject(materialEntity, com.yelink.dfscommon.entity.dfs.material.MaterialEntity.class))
                    .materialName(materialEntity == null ? null : materialEntity.getName())
                    .planQuantity(workOrderEntity.getPlanQuantity())
                    .craftName(relationEntityMap.get(workOrderEntity.getWorkOrderId()))
                    .lineModelName(Objects.nonNull(lineModelEntity) ? lineModelEntity.getName() : null)
                    .lineName(record.getLineName())
                    .deviceName(record.getDeviceName())
                    .teamName(record.getTeamName())
                    .startDate(workOrderEntity.getStartDate())
                    .endDate(workOrderEntity.getEndDate())
                    .actualStartDate(workOrderEntity.getActualStartDate())
                    .actualEndDate(workOrderEntity.getActualEndDate())
                    .inputTotal(workOrderEntity.getInputTotal())
                    .finishCount(workOrderEntity.getFinishCount())
                    .unqualified(workOrderEntity.getUnqualified())
                    .plannedWorkingHours(workOrderEntity.getPlannedWorkingHours())
                    .actualWorkingHours(workOrderEntity.getActualWorkingHours())
                    .circulationDuration(workOrderEntity.getCirculationDuration())
                    .orderNumber(workOrderEntity.getProductOrderNumber())
                    .saleOrderNumber(workOrderEntity.getSaleOrderNumber())
                    .procedureIds(workOrderEntity.getProcedureIds())
                    .procedureName(workOrderEntity.getProcedureName())
                    .procedureAlias(workOrderEntity.getProcedureAlias())
                    .projectDefineName(workOrderEntity.getProjectDefineName())
                    .type(record.getType() == null ? null : ReportLineTypeEnum.getNameByType(record.getType()))
                    .batch(record.getBatch())

                    .batchRemark(record.getBatchRemark())
                    .vehicleCode(record.getVehicleCode())
                    .shiftType(record.getShiftType())
                    .finishCountTwo(record.getFinishCount())
                    .unqualifiedTwo(record.getUnqualified())
                    .defectDesc(record.getDefectDesc())
                    .reportLineId(record.getId())
                    .reportDate(record.getReportDate())
                    .reportTime(record.getReportTime())
                    .reportEndTime(record.getReportEndTime())
                    .operator(record.getOperatorName())
                    .counterPerReported(record.getFinishCount())
                    .counterReported(workOrderEntity.getAutoCount())
                    .userNickname(record.getUserNickname())
                    .createTime(record.getCreateTime())
                    .effectiveHours(record.getEffectiveHours() == null ? 0.0 : record.getEffectiveHours())
                    .productStandard(materialEntity == null ? null : materialEntity.getStandard())
                    .workCenterName(workOrderEntity.getWorkCenterName())
                    .workCenterTypeName(workOrderEntity.getWorkCenterTypeName())
                    .resourceTypeName(record.getResourceTypeName())
                    .resourceLineName(record.getResourceLineName())
                    .resourceTeamName(record.getResourceTeamName())
                    .resourceDeviceName(record.getResourceDeviceName())
                    .lossQuantity(record.getLossQuantity())
                    .crewSize(record.getCrewSize())
                    .customerName(record.getCustomerName())
                    .picUrls(record.getPicUrls())
                    // 物料相关字段
                    .qualityLevel(record.getQualityLevel())
                    .code(materialEntity == null ? null : materialEntity.getCode())
                    .unit(materialEntity == null ? null : materialEntity.getComp())
                    .drawingNumber(materialEntity == null ? null : materialEntity.getDrawingNumber())
                    .standard(materialEntity == null ? null : materialEntity.getStandard())
                    .rawMaterial(materialEntity == null ? null : materialEntity.getRawMaterial())
                    // 单重相关
                    .scaleFactor(record.getScaleFactor())
                    .totalScale(record.getTotalScale())
                    .standardScaleFactor(materialEntity == null ? null : scaleFactor)
                    .processAssemblyList(record.getProcessAssemblyList())
                    .orderReportType(orderReportTypeEnum.getCode())
                    .orderReportName(orderReportTypeEnum.getName())
                    .reportFieldOne(record.getReportFieldOne())
                    .reportFieldTwo(record.getReportFieldTwo())
                    .reportFieldThree(record.getReportFieldThree())
                    .reportFieldFour(record.getReportFieldFour())
                    .reportFieldFive(record.getReportFieldFive())
                    .reportFieldOneName(record.getReportFieldOneName())
                    .reportFieldTwoName(record.getReportFieldTwoName())
                    .reportFieldThreeName(record.getReportFieldThreeName())
                    .reportFieldFourName(record.getReportFieldFourName())
                    .reportFieldFiveName(record.getReportFieldFiveName())
                    .userName(record.getUserName())
                    .skuId(record.getSkuId())
                    .humanHour(record.getHumanHour())
                    .reportCount(record.getReportCount())
                    .reportUnqualified(record.getReportUnqualified())
                    .reportHumanHour(record.getReportHumanHour())
                    .auditCount(record.getAuditCount())
                    .auditUnqualified(record.getAuditUnqualified())
                    .auditHumanHour(record.getAuditHumanHour())
                    .auditor(record.getAuditor())
                    .auditTime(record.getAuditTime())
                    .build();
            resultList.add(vo);
        }
        // 单件理论工时
        List<String> workOrderNumbers = resultList.stream().map(ReporterRecordVO::getWorkOrderNumber).filter(Objects::nonNull).collect(Collectors.toList());
        Map<String, Double> workOrderNumberTheoryHourMap = workOrderService.workOrderNumberTheoryHourMap(workOrderNumbers);
        // 审核人
        List<String> auditors = resultList.stream().map(ReporterRecordVO::getAuditor).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> auditorNickMap = sysUserService.getUserNameNickMap2(auditors);
        // sku
        List<Integer> skuIds = resultList.stream().map(ReporterRecordVO::getSkuId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, SkuEntity> skuIdMap = skuService.getIdMap(skuIds);
        resultList.forEach(e -> {
            Double theoryHour = workOrderNumberTheoryHourMap.get(e.getWorkOrderNumber());
            e.setTheoryHour(theoryHour);
            e.setProduceTheoryHour(NullableDouble.of(theoryHour).mul(e.getFinishCount()).scale(2).cal());
            e.setSkuEntity(skuIdMap.get(e.getSkuId()));
            e.setAuditorName(auditorNickMap.get(e.getAuditor()));
        });


        //统计列
        ReporterRecordVO sumForReportLines = getSumForReportLines(queryWrapper);
        // 5、返回结果
        MyPage<ReporterRecordVO> result = new MyPage<>(page.getCurrent(), page.getSize());
        result.setRecords(resultList);
        result.setDto(sumForReportLines);
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        return result;
    }

    /**
     * 设置拓展字段中文名
     *
     * @param fieldRuleConfMap
     * @param vo
     */
    private void setExtendFieldName(Map<String, String> fieldRuleConfMap, ReportLineEntity vo) {
        vo.setReportFieldOneName(fieldRuleConfMap.getOrDefault("reportFieldOneName" + vo.getReportFieldOne(), vo.getReportFieldOne()));
        vo.setReportFieldTwoName(fieldRuleConfMap.getOrDefault("reportFieldTwoName" + vo.getReportFieldTwo(), vo.getReportFieldTwo()));
        vo.setReportFieldThreeName(fieldRuleConfMap.getOrDefault("reportFieldThreeName" + vo.getReportFieldThree(), vo.getReportFieldThree()));
        vo.setReportFieldFourName(fieldRuleConfMap.getOrDefault("reportFieldFourName" + vo.getReportFieldFour(), vo.getReportFieldFour()));
        vo.setReportFieldFiveName(fieldRuleConfMap.getOrDefault("reportFieldFiveName" + vo.getReportFieldFive(), vo.getReportFieldFive()));
    }

    /**
     * 生产工单查询条件
     */
    private LambdaQueryWrapper<WorkOrderEntity> workOrderConditionQuery(ReporterRecordDTO dto) {
        LambdaQueryWrapper<WorkOrderEntity> woeWrapper = new LambdaQueryWrapper<>();
        // 1、物料表 - 模糊查询物料名称
        if (StringUtils.isNotBlank(dto.getMaterialName())) {
            dto.getMaterialFields().setName(dto.getMaterialName());
        }
        // 1、物料表 - 模糊查询物料规格
        if (StringUtils.isNotBlank(dto.getProductStandard())) {
            dto.getMaterialFields().setStandard(dto.getProductStandard());
        }
        // 物料字段过滤
        if (!FieldUtil.objectIsNull(dto.getMaterialFields())) {
            List<String> materialCodes = materialService.materialCodesByMaterialFields(dto.getMaterialFields());
            if (CollectionUtils.isEmpty(materialCodes)) {
                woeWrapper.isNull(WorkOrderEntity::getWorkOrderNumber);
                return woeWrapper;
            } else {
                woeWrapper.in(WorkOrderEntity::getMaterialCode, materialCodes);
            }
        }
        if (StringUtils.isNotBlank(dto.getCraftName())) {
            List<Integer> workOrderIds = workOrderProcedureRelationService.getWorkOrderListByProcedureName(dto.getCraftName());
            if (CollectionUtils.isEmpty(workOrderIds)) {
                woeWrapper.isNull(WorkOrderEntity::getWorkOrderNumber);
                return woeWrapper;
            }
            woeWrapper.in(WorkOrderEntity::getWorkOrderId, workOrderIds);
        }
        if (StringUtils.isNotBlank(dto.getState())) {
            List<String> states = Arrays.stream(dto.getState().split(Constant.SEP)).collect(Collectors.toList());
            woeWrapper.in(WorkOrderEntity::getState, states);
        }
        //支持多个工作中心id查询
        //支持多个工序id查询
        workOrderService.buildWrapper(woeWrapper, WorkOrderWrapperDTO.builder()
                .workCenterIds(dto.getWorkCenterId())
                .procedureIds(dto.getFinalProcedureIds())
                .build()
        );

        WrapperUtil.like(woeWrapper, WorkOrderEntity::getWorkOrderNumber, dto.getWorkOrderNumber());
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getMaterialCode, dto.getMaterialCode());
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getProductOrderNumber, dto.getOrderNumber());
        WrapperUtil.eq(woeWrapper, WorkOrderEntity::getProductOrderNumber, dto.getFullOrderNumber());
        WrapperUtil.eq(woeWrapper, WorkOrderEntity::getProductOrderNumber, dto.getProductOrderNumber());
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getSaleOrderNumber, dto.getSaleOrderNumber());
        WrapperUtil.between(woeWrapper, WorkOrderEntity::getStartDate, dto.getStartDateStart(), dto.getStartDateEnd());
        WrapperUtil.between(woeWrapper, WorkOrderEntity::getEndDate, dto.getEndDateStart(), dto.getEndDateEnd());
        WrapperUtil.between(woeWrapper, WorkOrderEntity::getActualStartDate, dto.getActualStartDateStart(), dto.getActualStartDateEnd());
        WrapperUtil.between(woeWrapper, WorkOrderEntity::getActualEndDate, dto.getActualEndDateStart(), dto.getActualEndDateEnd());

        // 制造单元类型
        if (StringUtils.isNotBlank(dto.getLineModelNames())) {
            List<String> lineModelNames = Arrays.asList(dto.getLineModelNames().split(Constants.SEP));
            List<Integer> lineModelIds = modelService.lambdaQuery().in(ModelEntity::getName, lineModelNames)
                    .list().stream().map(ModelEntity::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(lineModelIds)) {
                woeWrapper.isNull(WorkOrderEntity::getWorkOrderNumber);
                return woeWrapper;
            } else {
                List<Integer> productionLineIds = lineService.lambdaQuery().in(ProductionLineEntity::getModelId, lineModelIds)
                        .list().stream()
                        .map(ProductionLineEntity::getProductionLineId)
                        .collect(Collectors.toList());
                woeWrapper.in(WorkOrderEntity::getLineId, productionLineIds);
            }
        }
        if (StringUtils.isNotBlank(dto.getLineModelName())) {
            List<Integer> lineModelIds = modelService.lambdaQuery().like(ModelEntity::getName, dto.getLineModelName())
                    .list().stream().map(ModelEntity::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(lineModelIds)) {
                woeWrapper.isNull(WorkOrderEntity::getWorkOrderNumber);
                return woeWrapper;
            } else {
                List<Integer> productionLineIds = lineService.lambdaQuery().in(ProductionLineEntity::getModelId, lineModelIds)
                        .list().stream()
                        .map(ProductionLineEntity::getProductionLineId)
                        .collect(Collectors.toList());
                woeWrapper.in(WorkOrderEntity::getLineId, productionLineIds);
            }
        }
        if (StringUtils.isNotBlank(dto.getProjectDefineName())) {
            ProjectOrderSelect2DTO projectOrderSelect2DTO = ProjectOrderSelect2DTO.builder()
                    .relationType(ReceiptTypePMSEnum.PRUDUCT_WORK_ORDER.getCode())
                    .projectDefineName(dto.getProjectDefineName()).build();
            List<String> relationNumbers = receiptProjectContractService.getListByProject(projectOrderSelect2DTO);
            if (CollectionUtils.isEmpty(relationNumbers)) {
                woeWrapper.isNull(WorkOrderEntity::getWorkOrderNumber);
                return woeWrapper;
            }
            woeWrapper.in(WorkOrderEntity::getWorkOrderNumber, relationNumbers);
        }
        woeWrapper.orderByDesc(WorkOrderEntity::getCreateDate)
                .orderByDesc(WorkOrderEntity::getWorkOrderId);
        return woeWrapper;
    }

    /**
     * 生产工单报工记录查询条件
     */
    private LambdaQueryWrapper<ReportLineEntity> reportLineConditionQuery(ReporterRecordDTO dto, Map<String, WorkOrderEntity> workOrderMap, QueryWrapper<ReportLineEntity> queryWrapper) {
        LambdaQueryWrapper<ReportLineEntity> rleWrapper = queryWrapper.lambda();
        if (StringUtils.isNotBlank(dto.getType())) {
            List<String> type = Arrays.stream(dto.getType().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getType, type);
        }
        // 基本生产单元类型
        if (StringUtils.isNotBlank(dto.getWorkCenterTypeNames())) {
            List<String> typeNames = Arrays.stream(dto.getWorkCenterTypeNames().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getWorkCenterTypeName, typeNames);
        }
        // 关联资源类型
        if (StringUtils.isNotBlank(dto.getResourceTypeNames())) {
            List<String> typeNames = Arrays.stream(dto.getResourceTypeNames().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getResourceTypeName, typeNames);
        }
        // 关联设备
        if (StringUtils.isNotBlank(dto.getResourceDeviceNames())) {
            List<String> names = Arrays.stream(dto.getResourceDeviceNames().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getResourceDeviceName, names);
        }
        // 关联班组
        if (StringUtils.isNotBlank(dto.getResourceTeamNames())) {
            List<String> names = Arrays.stream(dto.getResourceTeamNames().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getResourceTeamName, names);
        }
        // 班次ids
        if (StringUtils.isNotBlank(dto.getShiftIds())) {
            List<Integer> shiftIds = Arrays.stream(dto.getShiftIds().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getShiftId, shiftIds);
        }
        // 报工的 - 设备
        if (StringUtils.isNotBlank(dto.getDeviceIds())) {
            List<String> deviceIds = Arrays.stream(dto.getDeviceIds().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getDeviceId, deviceIds);
        }
        if (StringUtils.isNotBlank(dto.getDeviceName())) {
            rleWrapper.like(ReportLineEntity::getDeviceName, dto.getDeviceName());
        }
        // 报工的 - 班组
        if (StringUtils.isNotBlank(dto.getTeamIds())) {
            List<String> teamIds = Arrays.stream(dto.getTeamIds().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(ReportLineEntity::getTeamId, teamIds);
        }
        if (StringUtils.isNotBlank(dto.getTeamName())) {
            rleWrapper.like(ReportLineEntity::getTeamName, dto.getTeamName());
        }
        // 制造单元
        if (StringUtils.isNotBlank(dto.getLineNames())) {
            List<String> lineNames = Arrays.asList(dto.getLineNames().split(Constants.SEP));
            rleWrapper.in(ReportLineEntity::getLineName, lineNames);
        }
        if (StringUtils.isNotBlank(dto.getLineName())) {
            rleWrapper.like(ReportLineEntity::getLineName, dto.getLineName());
        }

        if (StringUtils.isNotBlank(dto.getFullBatch())) {
            List<ReportLineProcessAssemblyEntity> processAssemblyEntities = reportLineProcessAssemblyService.lambdaQuery().eq(ReportLineProcessAssemblyEntity::getCode, dto.getFullBatch()).list();
            if (CollectionUtils.isEmpty(processAssemblyEntities)) {
                rleWrapper.eq(StringUtils.isNotBlank(dto.getFullBatch()), ReportLineEntity::getBatch, dto.getFullBatch());
            } else {
                rleWrapper.eq(StringUtils.isNotBlank(dto.getFullBatch()), ReportLineEntity::getBatch, dto.getFullBatch()).or(o -> o.in(ReportLineEntity::getId, processAssemblyEntities.stream().map(ReportLineProcessAssemblyEntity::getReportLineId).collect(Collectors.toList())));
            }
        }
        WrapperUtil.like(rleWrapper, ReportLineEntity::getBatch, dto.getBatch());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getVehicleCode, dto.getVehicleCode());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getShiftType, dto.getShiftType());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getDefectDesc, dto.getDefectDesc());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getOperatorName, dto.getOperator());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getResourceLineName, dto.getResourceLineName());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getResourceDeviceName, dto.getResourceDeviceName());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getResourceTeamName, dto.getResourceTeamName());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getWorkCenterName, dto.getWorkCenterName());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getWorkCenterTypeName, dto.getWorkCenterTypeName());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getResourceTypeName, dto.getResourceTypeName());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getUserNickname, dto.getUserNickname());
        WrapperUtil.like(rleWrapper, ReportLineEntity::getCustomerName, dto.getCustomerName());
        WrapperUtil.between(rleWrapper, ReportLineEntity::getReportDate, dto.getReportDateStartDate(), dto.getReportDateEndDate());
        WrapperUtil.between(rleWrapper, ReportLineEntity::getReportEndTime, dto.getReportEndTimeStart(), dto.getReportEndTimeEnd());
        WrapperUtil.between(rleWrapper, ReportLineEntity::getCreateTime, dto.getCreateTimeStartDate(), dto.getCreateTimeEndDate());
        rleWrapper.in(!CollectionUtils.isEmpty(dto.getReportLineIds()), ReportLineEntity::getId, dto.getReportLineIds());
        // 生产工单报工记录隐藏自动报工记录（完成数量为0，不合格数量为0或空）
        rleWrapper.apply("id not in (SELECT id FROM `dfs_report_line` WHERE `type` = 'auto' \n" +
                "AND `finish_count` = 0 and id in (SELECT id FROM `dfs_report_line` \n" +
                "WHERE `unqualified` IS NULL or `unqualified` = 0))");
        rleWrapper.orderByDesc(ReportLineEntity::getCreateTime)
                .orderByDesc(ReportLineEntity::getId);
        // 3.1 根据工单表去筛查
        rleWrapper.in(ReportLineEntity::getWorkOrder, workOrderMap.keySet());
        // 工单的上报类型
        if (StringUtils.isNotBlank(dto.getOrderReportType())) {
            List<String> typeNames = Arrays.stream(dto.getOrderReportType().split(Constant.SEP)).collect(Collectors.toList());
            rleWrapper.in(StringUtils.isNotEmpty(dto.getOrderReportType()), ReportLineEntity::getOrderReportType, typeNames);
        }
        // 是否隐藏数量为0的记录
/*        ReportHideZeroDTO configDTO = businessConfigService.getValueDto(
                FullPathCodeDTO.builder().fullPathCode(ConfigConstant.WORK_ORDER_REPORT_HIDE_AUTO_ZERO_CONFIG).build(),
                ReportHideZeroDTO.class
        );
        if(Boolean.TRUE.equals(configDTO.getEnable())) {
            List<Integer> filterIds = lambdaQuery().select(ReportLineEntity::getId).eq(ReportLineEntity::getType, ReportType.AUTO.getType()).eq(ReportLineEntity::getFinishCount, 0)
                    .list().stream().map(ReportLineEntity::getId).collect(Collectors.toList());
            rleWrapper.notIn(ReportLineEntity::getId, filterIds);
        }*/
        rleWrapper.like(StringUtils.isNotEmpty(dto.getReportFieldOneName()), ReportLineEntity::getReportFieldOne, dto.getReportFieldOneName())
                .like(StringUtils.isNotEmpty(dto.getReportFieldTwoName()), ReportLineEntity::getReportFieldTwo, dto.getReportFieldTwoName())
                .like(StringUtils.isNotEmpty(dto.getReportFieldThreeName()), ReportLineEntity::getReportFieldThree, dto.getReportFieldThreeName())
                .like(StringUtils.isNotEmpty(dto.getReportFieldFourName()), ReportLineEntity::getReportFieldFour, dto.getReportFieldFourName())
                .like(StringUtils.isNotEmpty(dto.getReportFieldFiveName()), ReportLineEntity::getReportFieldFive, dto.getReportFieldFiveName())
        ;
        return rleWrapper;
    }

    @Override
    public ReporterRecordVO getSumForReportLines(QueryWrapper<ReportLineEntity> queryWrapper) {
        queryWrapper.select("work_order",
                "IFNULL(sum(finish_count),0) AS finish_count",
                "IFNULL(sum(unqualified),0) AS unqualified",
                "IFNULL(sum(effective_hours),0) AS effective_hours");
        queryWrapper.lambda().groupBy(ReportLineEntity::getWorkOrder);
        List<ReportLineEntity> list = this.list(queryWrapper);
        //获取工单
        ReporterRecordVO build = ReporterRecordVO.builder().build();
        if (!CollectionUtils.isEmpty(list)) {
            double finishCount = list.stream().filter(o -> o.getFinishCount() != null).mapToDouble(ReportLineEntity::getFinishCount).sum();
            double unqualified = list.stream().filter(o -> o.getUnqualified() != null).mapToDouble(ReportLineEntity::getUnqualified).sum();
            double effectiveHours = list.stream().filter(o -> o.getEffectiveHours() != null).mapToDouble(ReportLineEntity::getEffectiveHours).sum();
            build.setFinishCountTwo(finishCount);
            build.setUnqualifiedTwo(unqualified);
            build.setEffectiveHours(effectiveHours);
            List<String> workOrderNumbers = list.stream().map(ReportLineEntity::getWorkOrder).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
            QueryWrapper<WorkOrderEntity> workOrderWrapper = new QueryWrapper<>();
            workOrderWrapper.lambda().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers);
            workOrderWrapper.select(
                    "IFNULL(sum(plan_quantity),0) AS plan_quantity",
                    "IFNULL(sum(input_total),0) AS input_total",
                    "IFNULL(sum(finish_count),0) AS finish_count",
                    "IFNULL(sum(unqualified),0) AS unqualified",
                    "IFNULL(sum(planned_working_hours),0) AS planned_working_hours",
                    "IFNULL(sum(actual_working_hours),0) AS actual_working_hours",
                    "IFNULL(sum(circulation_duration),0) AS circulation_duration");
            WorkOrderEntity workOrderEntity = workOrderService.getOne(workOrderWrapper);
            if (workOrderEntity != null) {
                build.setPlanQuantity(workOrderEntity.getPlanQuantity());
                build.setInputTotal(workOrderEntity.getInputTotal());
                build.setFinishCount(workOrderEntity.getFinishCount());
                build.setUnqualified(workOrderEntity.getUnqualified());
                build.setPlannedWorkingHours(workOrderEntity.getPlannedWorkingHours());
                build.setActualWorkingHours(workOrderEntity.getActualWorkingHours());
                build.setCirculationDuration(workOrderEntity.getCirculationDuration());
            }
        }
        return build;
    }

    @Override
    public List<CommonType> getAllReportType() {
        ReportLineTypeEnum[] values = ReportLineTypeEnum.values();
        List<CommonType> types = new ArrayList<>();
        for (ReportLineTypeEnum en : values) {
            types.add(CommonType.builder().type(en.getCode()).name(en.getName()).build());
        }
        return types;
    }

    @Override
    public void exportData(List<ReporterRecordVO> voList, HttpServletResponse response) {
        // 需要导出的数据
        List<ReporterRecordExcelVO> dataList = new ArrayList<>();
        for (ReporterRecordVO vo : voList) {
            dataList.add(ReporterRecordExcelVO.convertToReporterRecordExportDTO(vo));
        }
        // 将dataList转为传输流
        try {
            if (!CollectionUtils.isEmpty(dataList)) {
                EasyExcelUtil.export(response, "生产工单-报工记录", "报工记录-原始数据", dataList, ReporterRecordExcelVO.class);
            } else {
                EasyExcelUtil.export(response, "生产工单-报工记录", "报工记录-原始数据", null, ReporterRecordExcelVO.class);
            }
        } catch (IOException e) {
            log.error("", e);
        }
    }


    ///**
    // * 获取报工照片
    // *
    // * @param workOrderNumber
    // * @return
    // */
    //@Override
    //public ReportLineEntity getReportDefectAndPicsByWorkOrder(String workOrderNumber) {
    //    ReportLineEntity entity = ReportLineEntity.builder().build();
    //    if (StringUtils.isBlank(workOrderNumber)) {
    //        return entity;
    //    }
    //    List<ReportLineEntity> list = this.lambdaQuery().eq(ReportLineEntity::getWorkOrder, workOrderNumber).list();
    //    String collect = list.stream().filter(o -> StringUtils.isNotBlank(o.getDefectDesc()))
    //            .map(ReportLineEntity::getDefectDesc).collect(Collectors.joining(Constant.SEP));
    //    entity.setDefectDesc(collect);
    //    if (!CollectionUtils.isEmpty(list)) {
    //        List<Integer> ids = list.stream().map(ReportLineEntity::getId).collect(Collectors.toList());
    //        LambdaQueryWrapper<UnqualifiedImgEntity> wrapper = new LambdaQueryWrapper<>();
    //        wrapper.in(UnqualifiedImgEntity::getReportId, ids);
    //        List<UnqualifiedImgEntity> imgEntities = unqualifiedImgMapper.selectList(wrapper);
    //        String[] collect1 = imgEntities.stream().map(UnqualifiedImgEntity::getUrl).toArray(String[]::new);
    //        entity.setPicUrls(collect1);
    //    }
    //    return entity;
    //}

    @Override
    public List<ProcedureProcessVO> batchProcedureCount(String productFlowCode) {
        return this.baseMapper.batchProcedureCount(productFlowCode);
    }

    @Override
    public Page<ReportLineEntity> getList(ReportQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<ReportLineEntity> page = this.baseMapper.getList(sql, dto.getPage());
        page.getRecords().forEach(o -> {
            List<String> urlList = unqualifiedImgMapper.selectUrlList(o.getId());
            o.setPicUrls(urlList.toArray(new String[0]));
        });
        return page;
    }

    @Override
    public List<ReportCompleteSummaryVO> completeSummary(List<String> workOrderNumbers) {
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return Collections.emptyList();
        }
        // 工单
        List<WorkOrderEntity> workOrders = workOrderService.simpleList(workOrderNumbers);
        Map<String, String> workOrderMaterialMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        // 物料
        List<String> materialCodes = workOrders.stream().map(WorkOrderEntity::getMaterialCode).collect(Collectors.toList());
        List<MaterialEntity> materials = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> materialCodeMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
        // 报工记录
        List<ReportLineEntity> allReportLines = this.lambdaQuery().in(ReportLineEntity::getWorkOrder, workOrderNumbers).list();
        Map<String, List<ReportLineEntity>> group = allReportLines.stream().collect(Collectors.groupingBy(ReportLineEntity::buildSkuSummary));
        // sku
        List<Integer> skuIds = allReportLines.stream().map(ReportLineEntity::getSkuId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, SkuEntity> skuIdMap = skuService.getIdMap(skuIds);
        // 下推信息
        // 下推数
        List<OrderPushDownRecordEntity> allPushDownRecords = orderPushDownRecordService.lambdaQuery()
                .eq(OrderPushDownRecordEntity::getSourceOrderType, OrderNumTypeEnum.WORK_ORDER.getTypeCode())
                .in(OrderPushDownRecordEntity::getSourceOrderNumber, workOrderNumbers)
                .isNotNull(OrderPushDownRecordEntity::getPushDownQuantity)
                .list();
        Map<String, List<OrderPushDownRecordEntity>> pushDownGroup = allPushDownRecords.stream().collect(Collectors.groupingBy(OrderPushDownRecordEntity::buildSourceNumberSkuCode));
        // 批次
        List<String> batchNumbers = allReportLines.stream().map(ReportLineEntity::getBatch).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<BarCodeEntity> allBarCodes = CollectionUtils.isEmpty(batchNumbers)? Collections.emptyList() : barCodeService.lambdaQuery().in(BarCodeEntity::getBarCode, batchNumbers).list();
        Map<String, BarCodeEntity> barCodeMap = allBarCodes.stream().collect(Collectors.toMap(BarCodeEntity::getBarCode, Function.identity(), (v1, v2) -> v1));

        return group.entrySet().stream().map(entry -> {
            List<ReportLineEntity> reportLines = entry.getValue();
            // 基础信息
            ReportLineEntity base = reportLines.get(0);
            Integer skuId = base.getSkuId();
            SkuEntity sku = skuIdMap.get(skuId);
            String workOrderNumber = base.getWorkOrder();
            String materialCode = workOrderMaterialMap.get(workOrderNumber);
            MaterialEntity material = materialCodeMap.get(materialCode);
            List<OrderPushDownRecordEntity> pushDownRecords = pushDownGroup.getOrDefault(entry.getKey(), Collections.emptyList());
            List<BarCodeEntity> barCodes = reportLines.stream()
                    .map(ReportLineEntity::getBatch)
                    .distinct()
                    .map(barCodeMap::get)
                    .filter(Objects::nonNull)
                    .collect(toList());
            if(material == null || sku == null) {
                return null;
            }
            // 聚合
            Double produceQuantity = reportLines.stream().map(ReportLineEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            Double unqualifiedQuantity = reportLines.stream().map(ReportLineEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);

            return ReportCompleteSummaryVO.builder()
                    .workOrderNumber(workOrderNumber)
                    .materialId(material.getId())
                    .materialCode(materialCode)
                    .materialName(material.getName())
                    .skuId(skuId)
                    .sku(sku)
                    .produceQuantity(produceQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .pushDownedCount(pushDownRecords.size())
                    .pushDownedQuantity(pushDownRecords.stream().mapToDouble(OrderPushDownRecordEntity::getPushDownQuantity).sum())
                    .batchInfos(
                            barCodes.stream().map(barCode -> ReportCompleteSummaryVO.BatchInfo.builder()
                                    .barCode(barCode.getBarCode())
                                    .quantity(barCode.getCount())
                                    .finishQuantity(barCode.getFinishCount())
                                    .unqualifiedQuantity(barCode.getUnqualified())
                                    .inventoryQuantity(barCode.getInventoryQuantity())
                                    .build()
                            ).collect(Collectors.toList())
                    )
                    .build();
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public List<ReportCompleteSummary2VO> completeSummary2(List<String> workOrderNumbers) {
        if(CollectionUtils.isEmpty(workOrderNumbers)) {
            return Collections.emptyList();
        }
        // 工单
        List<WorkOrderEntity> workOrders = workOrderService.simpleList(workOrderNumbers);
        Map<String, String> workOrderMaterialMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
         // 物料
        List<String> materialCodes = workOrders.stream().map(WorkOrderEntity::getMaterialCode).collect(Collectors.toList());
        List<MaterialEntity> materials = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> materialCodeMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
        // 报工记录
        List<ReportLineEntity> allReportLines = this.lambdaQuery().in(ReportLineEntity::getWorkOrder, workOrderNumbers).list();
        Map<String, List<ReportLineEntity>> group = allReportLines.stream().collect(Collectors.groupingBy(ReportLineEntity::buildBarCodeSkuSummary));
        // sku
        List<Integer> skuIds = allReportLines.stream().map(ReportLineEntity::getSkuId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, SkuEntity> skuIdMap = skuService.getIdMap(skuIds);

        // 下推信息
        // 下推数
        List<OrderPushDownRecordEntity> allPushDownRecords = orderPushDownRecordService.lambdaQuery()
                .eq(OrderPushDownRecordEntity::getSourceOrderType, OrderNumTypeEnum.WORK_ORDER.getTypeCode())
                .in(OrderPushDownRecordEntity::getSourceOrderNumber, workOrderNumbers)
                .isNotNull(OrderPushDownRecordEntity::getPushDownQuantity)
                .list();
        Map<String, List<OrderPushDownRecordEntity>> pushDownGroup = allPushDownRecords.stream().collect(Collectors.groupingBy(OrderPushDownRecordEntity::buildSourceNumberBarCodeSkuCode));

        return group.entrySet().stream().map(entry -> {
            List<ReportLineEntity> reportLines = entry.getValue();
            // 基础信息
            ReportLineEntity base = reportLines.get(0);
            Integer skuId = base.getSkuId();
            String batch = base.getBatch();
            SkuEntity sku = skuIdMap.get(skuId);
            String workOrderNumber = base.getWorkOrder();
            String materialCode = workOrderMaterialMap.get(workOrderNumber);
            MaterialEntity material = materialCodeMap.get(materialCode);
            WorkOrderEntity workOrder = workOrderNumberMap.get(workOrderNumber);
            if(workOrder == null || material == null || sku == null) {
                return null;
            }

            List<OrderPushDownRecordEntity> pushDownRecords = pushDownGroup.getOrDefault(entry.getKey(), Collections.emptyList());
            // 聚合
            Double produceQuantity = reportLines.stream().map(ReportLineEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            Double unqualifiedQuantity = reportLines.stream().map(ReportLineEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            String productionBasicUnitName = reportLines.stream().map(ReportLineEntity::getProductionBasicUnitName).filter(Objects::nonNull).distinct().collect(Collectors.joining(Constants.SEP));
            return ReportCompleteSummary2VO.builder()
                    .workOrderNumber(workOrderNumber)
                    .workCenterName(workOrder.getWorkCenterName())
                    .productionBasicUnitName(productionBasicUnitName)
                    .material(material)
                    .skuId(skuId)
                    .sku(sku)
                    .batch(batch)
                    .produceQuantity(produceQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .pushDownedCount(pushDownRecords.size())
                    .pushDownedQuantity(pushDownRecords.stream().mapToDouble(OrderPushDownRecordEntity::getPushDownQuantity).sum())
                    .build();
        }).filter(Objects::nonNull).collect(toList());
    }

    @Override
    public List<ReportCompletePushDownRecordVO> completePushDownRecord(ReportCompletePushDownSelectDTO dto) {
        List<OrderPushDownRecordEntity> records = orderPushDownRecordService.lambdaQuery()
                .eq(OrderPushDownRecordEntity::getSourceOrderType, OrderNumTypeEnum.WORK_ORDER.getTypeCode())
                .eq(OrderPushDownRecordEntity::getSourceOrderNumber, dto.getWorkOrderNumber())
                .eq(dto.getSkuId() != null, OrderPushDownRecordEntity::getSourceSkuId, dto.getSkuId())
                .and(w -> {
                    if (dto.getSkuId() == null) {
                        w.isNull(OrderPushDownRecordEntity::getSourceSkuId)
                                .or().eq(OrderPushDownRecordEntity::getSourceSkuId, "");
                    }else {
                        w.isNotNull(OrderPushDownRecordEntity::getSourceSkuId);
                    }
                })
                // 空批次
                .eq(StringUtils.isNotBlank(dto.getBarCode()), OrderPushDownRecordEntity::getSourceOrderBatch, dto.getBarCode())
                .and(w -> {
                    if (StringUtils.isBlank(dto.getBarCode())) {
                        w.isNull(OrderPushDownRecordEntity::getSourceOrderBatch)
                                .or().eq(OrderPushDownRecordEntity::getSourceOrderBatch, "");
                    }else {
                        w.isNotNull(OrderPushDownRecordEntity::getSourceOrderBatch);
                    }
                })
                .isNotNull(OrderPushDownRecordEntity::getPushDownQuantity)
                .list();
        if(records.isEmpty()) {
            return Collections.emptyList();
        }
        orderPushDownRecordService.showName(records);
        // 物料
        List<String> materialCodes = records.stream().map(OrderPushDownRecordEntity::getMaterialCode).distinct().collect(toList());
        List<MaterialEntity> materials = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> materialCodeMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
        // 特征参数
        List<Integer> skuIds = records.stream().map(OrderPushDownRecordEntity::getSourceSkuId).distinct().collect(toList());
        Map<Integer, SkuEntity> skuIdMap = skuService.getIdMap(skuIds);
        return records.stream().map(e -> ReportCompletePushDownRecordVO.builder()
                .sourceOrderType(e.getSourceOrderType())
                .sourceOrderNumber(e.getSourceOrderNumber())
                .sourceOrderBatch(e.getSourceOrderBatch())
                .sourceSkuId(e.getSourceSkuId())
                .sourceSku(skuIdMap.get(e.getSourceSkuId()))
                .materialCode(e.getMaterialCode())
                .material(materialCodeMap.get(e.getMaterialCode()))
                .targetOrderType(e.getTargetOrderType())
                .targetOrderTypeName(e.getTargetOrderTypeName())
                .targetOrderNumber(e.getTargetOrderNumber())
                .pushDownQuantity(e.getPushDownQuantity())
                .createByName(e.getCreateByName())
                .build()
        ).collect(toList());
    }

    @Override
    public List<ReportCompleteBatchRecordVO> completeBatchRecord(ReportBatchRecordSelectDTO dto) {
        String workOrderNumber = dto.getWorkOrderNumber();
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if(workOrder == null) {
            return Collections.emptyList();
        }
        MaterialEntity material = materialService.getSimpleMaterialByCode(workOrder.getMaterialCode());
        List<ReportLineEntity> allReportLines = this.lambdaQuery().in(ReportLineEntity::getWorkOrder, workOrderNumber).list();
        if(CollectionUtils.isEmpty(allReportLines)) {
            return Collections.emptyList();
        }
        // 查批次
        List<String> batchNumbers = allReportLines.stream().map(ReportLineEntity::getBatch).distinct().filter(Objects::nonNull).collect(toList());
        List<BarCodeEntity> allBarCodes = CollectionUtils.isEmpty(batchNumbers)? Collections.emptyList() : barCodeService.lambdaQuery().in(BarCodeEntity::getBarCode, batchNumbers).list();
        Map<String, BarCodeEntity> barCodeMap = allBarCodes.stream().collect(Collectors.toMap(BarCodeEntity::getBarCode, Function.identity()));
        // 批次所有入库数求和
        double allBatchInventoryQuantity = allBarCodes.stream().map(BarCodeEntity::getInventoryQuantity).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
        // sku
        List<Integer> skuIds = allReportLines.stream().map(ReportLineEntity::getSkuId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, SkuEntity> skuIdMap = skuService.getIdMap(skuIds);

        // 聚合
        Map<String, List<ReportLineEntity>> barCodeReportLineGroup = allReportLines.stream().collect(groupingBy(ReportLineEntity::buildBarCode));
        return barCodeReportLineGroup.entrySet().stream().map(entry -> {
            String batch = entry.getKey();
            List<ReportLineEntity> reportLines = entry.getValue();
            // sku名称

            ReportCompleteBatchRecordVO r = ReportCompleteBatchRecordVO.builder()
                    .materialCode(workOrder.getMaterialCode())
                    .materialName(Optional.ofNullable(material).map(MaterialEntity::getName).orElse(null))
                    .finishQuantity(reportLines.stream().map(ReportLineEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d))
                    .build();
            // 空批次处理
            if(Constants.NULL_STR.equals(batch)) {
                r.setBatch(null);
                // 工单入库数 - 所有带批次的入库数
                r.setInventoryQuantity(NullableDouble.of(workOrder.getInventoryQuantity()).sub(allBatchInventoryQuantity).lower(0).cal(0));
                String skuName = reportLines.stream()
                        .map(ReportLineEntity::getSkuId)
                        .distinct()
                        .map(e -> {
                            SkuEntity sku = skuIdMap.get(e);
                            if (sku != null) {
                                return sku.getSkuName();
                            }
                            return null;
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(Constants.SEP));
                r.setSkuNames(skuName);
            }else {
                BarCodeEntity barCode = barCodeMap.get(batch);
                if(barCode == null) {
                    return null;
                }
                r.setBatch(batch);
                r.setCount(barCode.getCount());
                r.setInventoryQuantity(barCode.getInventoryQuantity());
                r.setSkuNames(Optional.ofNullable(skuIdMap.get(barCode.getSkuId())).map(SkuEntity::getSkuName).orElse(null));
            }
            return r;
        }).filter(Objects::nonNull).collect(toList());
    }

    @Override
    public void setAdditionInfo(List<ReportLineEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records) || CollectionUtils.isEmpty(queryAddition)) {
            return;
        }
        Map<String, WorkOrderEntity> workOrderMap = new HashMap<>();
        // 单件理论工时
        Map<String, Double> workOrderNumberTheoryHourMap = new HashMap<>();
        // 工单
        if (queryAddition.contains("workOrderEntity")) {
            Set<String> workOrderNumbers = records.stream().map(ReportLineEntity::getWorkOrder).collect(Collectors.toSet());
            List<WorkOrderEntity> workOrderEntities = workOrderService.simpleList(workOrderNumbers);
            workOrderService.showWorkOrdersExtraName(workOrderEntities, ShowExtraNameDTO.builder().procedure(true).workCenterType(true).team(true).line(true).device(true).material(true).build());
            // 设置工单项目合同
            workOrderService.setProjectContract(workOrderEntities);
            workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
            // 单件理论工时
            workOrderNumberTheoryHourMap = workOrderService.workOrderTheoryHourMap(workOrderEntities);
        }
        Map<Integer, String> lineModelNameMap = new HashMap<>();
        Set<Integer> lineIds = records.stream().map(ReportLineEntity::getLineId).filter(Objects::nonNull).collect(Collectors.toSet());
        // 制造单元模型名称
        if (queryAddition.contains("lineModelName") && !CollectionUtils.isEmpty(lineIds)) {
            List<ProductionLineEntity> productionLineEntities = lineService.listByIds(lineIds);
            Set<Integer> modelIds = productionLineEntities.stream().map(ProductionLineEntity::getModelId).filter(Objects::nonNull).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(modelIds)) {
                Map<Integer, ModelEntity> modelMap = modelService.listByIds(modelIds).stream().collect(Collectors.toMap(ModelEntity::getId, o -> o));
                for (ProductionLineEntity productionLineEntity : productionLineEntities) {
                    ModelEntity modelEntity = modelMap.get(productionLineEntity.getModelId());
                    if (modelEntity == null) {
                        continue;
                    }
                    lineModelNameMap.put(productionLineEntity.getProductionLineId(), modelEntity.getName());
                }
            }
        }
        // 工装
        Map<Integer, List<ReportLineProcessAssemblyEntity>> processAssemblyListMap = new HashMap<>();
        if (queryAddition.contains("processAssemblyList")) {
            processAssemblyListMap = reportLineProcessAssemblyService.lambdaQuery()
                    .in(ReportLineProcessAssemblyEntity::getReportLineId, records.stream().map(ReportLineEntity::getId).collect(toList()))
                    .list().stream().collect(groupingBy(ReportLineProcessAssemblyEntity::getReportLineId));
        }

        // 审核人
        List<String> auditors = records.stream().map(ReportLineEntity::getAuditor).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> auditorNickMap = sysUserService.getUserNameNickMap2(auditors);
        // sku
        List<Integer> skuIds = records.stream().map(ReportLineEntity::getSkuId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, SkuEntity> skuIdMap = skuService.getIdMap(skuIds);
        // 设置表单拓展字段名称
        Map<String, String> fieldRuleConfMap = formFieldRuleConfigService.getExtendFieldNameMap("workOrderReport.list");
        for (ReportLineEntity record : records) {
            Double theoryHour = workOrderNumberTheoryHourMap.get(record.getWorkOrder());
            record.setTheoryHour(theoryHour);
            record.setProduceTheoryHour(NullableDouble.of(theoryHour).mul(record.getFinishCount()).scale(2).cal());
            record.setSkuEntity(skuIdMap.get(record.getSkuId()));
            record.setAuditorName(auditorNickMap.get(record.getAuditor()));
            // 图片
            if (queryAddition.contains("picUrls")) {
                List<String> urlList = unqualifiedImgMapper.selectUrlList(record.getId());
                record.setPicUrls(urlList.toArray(new String[0]));
            }
            String workOrderNumber = record.getWorkOrder();
            WorkOrderEntity workOrderEntity = workOrderMap.get(workOrderNumber);
            if (workOrderEntity == null) {
                continue;
            }
            record.setWorkOrderEntity(workOrderEntity);
            MaterialEntity materialEntity = workOrderEntity.getMaterialFields();
            // 标准单重
            Double standardScaleFactor = null;
            if (materialEntity != null) {
                Rational rational = new Rational(materialEntity.getUnitNumerator(), materialEntity.getUnitDenominator());
                standardScaleFactor = rational.doubleValue();
            }
            record.setStandardScaleFactor(standardScaleFactor);
            // 制造单元模型名称
            record.setLineModelName(lineModelNameMap.get(record.getLineId()));
            // 设置拓展字段中文名
            setExtendFieldName(fieldRuleConfMap, record);
            // 上报方式名称
            record.setTypeName(ReportLineTypeEnum.getNameByType(record.getType()));
            // 上报类型
            record.setOrderReportName(OrderReportTypeEnum.getNameByCode(record.getOrderReportType()));
            // 工装
            List<ReportLineProcessAssemblyEntity> processAssemblyEntities = processAssemblyListMap.get(record.getId());
            if (!CollectionUtils.isEmpty(processAssemblyEntities)) {
                record.setProcessAssemblyList(processAssemblyEntities.stream().map(ReportLineProcessAssemblyEntity::getCode).collect(Collectors.toList()));
            }
        }
    }

    @Override
    public List<ReporterRecordExcelVO> getReporterRecordV2(ReporterRecordExportReq dto) {
        dto.setCurrent(1);
        dto.setSize(Integer.MAX_VALUE);
        List<ReporterRecordExcelVO> list = new ArrayList<>();
        WebPageResult<ReportLineVO> page = reportRecordSearchHandler.webSearchRead(dto);
        // 补充和修正字段映射
        for (ReportLineVO record : page.getRecords()) {
            ReporterRecordExcelVO excelVO = JacksonUtil.convertObject(record, ReporterRecordExcelVO.class);
            list.add(excelVO);
            excelVO.setType(record.getTypeName());
            excelVO.setFinishCountTwo(record.getFinishCount());
            excelVO.setUnqualifiedTwo(record.getUnqualified());
            excelVO.setOperator(record.getOperatorName());
            ReportLineVO.WorkOrderVO workOrderEntity = record.getWorkOrderEntity();
            // 从workOrderEntity中获取数据并赋值给excelVO
            if (workOrderEntity == null) {
                continue;
            }
            excelVO.setWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
            excelVO.setState(workOrderEntity.getStateName());
            excelVO.setMaterialCode(workOrderEntity.getMaterialCode());
            excelVO.setPlanQuantity(workOrderEntity.getPlanQuantity());
            excelVO.setStartDate(workOrderEntity.getStartDate());
            excelVO.setEndDate(workOrderEntity.getEndDate());
            excelVO.setActualStartDate(workOrderEntity.getActualStartDate());
            excelVO.setActualEndDate(workOrderEntity.getActualEndDate());
            excelVO.setInputTotal(workOrderEntity.getInputTotal());
            //excelVO.setFinishCount(workOrderEntity.getFinishCount());
            //excelVO.setUnqualified(workOrderEntity.getUnqualified());
            excelVO.setPlannedWorkingHours(workOrderEntity.getPlannedWorkingHours());
            excelVO.setActualWorkingHours(workOrderEntity.getActualWorkingHours());
            excelVO.setCirculationDuration(workOrderEntity.getCirculationDuration());
            excelVO.setOrderNumber(workOrderEntity.getProductOrderNumber());
            excelVO.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
            //excelVO.setProcedureIds(workOrderEntity.getProcedureIds());
            excelVO.setProcedureName(workOrderEntity.getProcedureName());
            excelVO.setProcedureAlias(workOrderEntity.getProcedureAlias());
            excelVO.setProjectDefineName(workOrderEntity.getProjectDefineName());
            //excelVO.setWorkCenterName(workOrderEntity.getWorkCenterName());
            //excelVO.setWorkCenterTypeName(workOrderEntity.getWorkCenterTypeName());
            //excelVO.setCounterReported(workOrderEntity.getAutoCount());

            // 从workOrderEntity.materialFields字段中取值
            if (workOrderEntity.getMaterialFields() != null) {
                MaterialFieldVO materialFields = workOrderEntity.getMaterialFields();
                excelVO.setMaterialName(materialFields.getName());
                excelVO.setCode(materialFields.getCode());
                excelVO.setUnit(materialFields.getComp());
                excelVO.setDrawingNumber(materialFields.getDrawingNumber());
                excelVO.setStandard(materialFields.getStandard());
                excelVO.setRawMaterial(materialFields.getRawMaterial());
                MaterialTypeConfigFieldExportDTO.setMaterialFieldVale(excelVO, JacksonUtil.convertObject(materialFields, com.yelink.dfscommon.entity.dfs.MaterialEntity.class));
            }

        }
        return list;
    }
}
