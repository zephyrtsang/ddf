package com.yelink.dfs.service.impl.product;

import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.common.CommonDeleteHandler;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.constant.open.SortFieldsEnum;
import com.yelink.dfs.constant.order.OrderTypeEnum;
import com.yelink.dfs.constant.product.CraftProcedureConfEnum;
import com.yelink.dfs.constant.product.CraftProcedureMaterialDataSourceEnum;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.constant.product.CraftTypeEnum;
import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfs.constant.rule.AutoIncrementConfigureTypeEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.controller.product.CraftSimpleListExportHandler;
import com.yelink.dfs.controller.product.CraftSimpleListExportV2Handler;
import com.yelink.dfs.controller.product.CraftTempSimpleListExportHandler;
import com.yelink.dfs.controller.product.CraftTemplateSimpleListExportV2Handler;
import com.yelink.dfs.entity.common.DataDelVO;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.common.VersionChangeRecordSelectDTO;
import com.yelink.dfs.entity.common.config.dto.CraftCopyConfDTO;
import com.yelink.dfs.entity.common.config.dto.CraftDefaultConfigDTO;
import com.yelink.dfs.entity.common.config.dto.CraftVersionConfDTO;
import com.yelink.dfs.entity.common.config.dto.DefaultProcedureConfigDTO;
import com.yelink.dfs.entity.model.CapacityLabelBasicUnitRelationEntity;
import com.yelink.dfs.entity.model.CapacityLabelEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftMaterialRelationEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.CraftProcedureInspectControllerEntity;
import com.yelink.dfs.entity.product.FacTypeProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.entity.product.ProcedureDefCapacityLabelRelationEntity;
import com.yelink.dfs.entity.product.ProcedureDefControllerConfigEntity;
import com.yelink.dfs.entity.product.ProcedureDefDefectSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureDefDeviceTypeEntity;
import com.yelink.dfs.entity.product.ProcedureDefFileEntity;
import com.yelink.dfs.entity.product.ProcedureDefInspectControllerEntity;
import com.yelink.dfs.entity.product.ProcedureDefMaintainSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureDefMaterialUsedEntity;
import com.yelink.dfs.entity.product.ProcedureDefPostEntity;
import com.yelink.dfs.entity.product.ProcedureDefProcessAssemblyEntity;
import com.yelink.dfs.entity.product.ProcedureDefRelationWorkHoursEntity;
import com.yelink.dfs.entity.product.ProcedureDefectSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureDeviceTargetReferenceEntity;
import com.yelink.dfs.entity.product.ProcedureDeviceTypeEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureFileEntity;
import com.yelink.dfs.entity.product.ProcedureMaintainSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.entity.product.ProcedurePostEntity;
import com.yelink.dfs.entity.product.ProcedureProcessAssemblyEntity;
import com.yelink.dfs.entity.product.ProcedureProcessParameterEntity;
import com.yelink.dfs.entity.product.ProcedureRelationWorkHoursEntity;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;
import com.yelink.dfs.entity.product.dto.CraftBindMaterialDTO;
import com.yelink.dfs.entity.product.dto.CraftCopyDTO;
import com.yelink.dfs.entity.product.dto.CraftInsertAllDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureByWorkCenterDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureDefaultConfigDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureInsertDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureUpdateDTO;
import com.yelink.dfs.entity.product.dto.CraftSelectDTO;
import com.yelink.dfs.entity.product.dto.CraftUpdateAllDTO;
import com.yelink.dfs.entity.product.dto.ImpactAnalysisDTO;
import com.yelink.dfs.entity.product.dto.ImpactAnalysisSelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.ProcedureOneKeyDefaultDTO;
import com.yelink.dfs.entity.product.dto.SimpleCraftExportDTO;
import com.yelink.dfs.entity.product.dto.SimpleCraftExportV2DTO;
import com.yelink.dfs.entity.product.vo.CraftInformationVO;
import com.yelink.dfs.entity.product.vo.ProcedureCapacityLabelVO;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.event.MaterialHaveReleasedStateCraftEvent;
import com.yelink.dfs.mapper.product.CraftMapper;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.craft.dto.CraftCopyOpenDTO;
import com.yelink.dfs.open.v1.craft.dto.DefaultCraftMaterialDTO;
import com.yelink.dfs.open.v1.craft.vo.DefaultCraftVO;
import com.yelink.dfs.open.v1.production.dto.BomMaterialSelectDTO;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftBatchDeleteDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftDetailQueryDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureControllerConfigBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureControllerConfigUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDefectSchemeBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDefectSchemeUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDeviceTypeBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDeviceTypeDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaintainSchemeBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaintainSchemeUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaterialUsedDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedurePostBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedurePostDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessAssemblyBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessAssemblyDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessParameterConfigBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessParameterConfigDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureWorkHourBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureWorkHourUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftQueryDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftQueryExportDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftUnitDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.NewestCraftDTO;
import com.yelink.dfs.open.v2.craft.vo.CraftCompleteVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureAssemblyVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureControllerVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureDefectVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureDeviceTypeVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureHourVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureMaintainVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureMaterialUsedVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureMaterialVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureParameterVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedurePostVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureSimpleVO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureVO;
import com.yelink.dfs.open.v2.craft.vo.CraftSimpleVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.DeleteRecordService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.model.CapacityLabelBasicUnitRelationService;
import com.yelink.dfs.service.model.CapacityLabelService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.CraftMaterialRelationService;
import com.yelink.dfs.service.product.CraftProcedureInspectControllerService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.FacTypeProcedureService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfs.service.product.ProcedureDefCapacityLabelRelationService;
import com.yelink.dfs.service.product.ProcedureDefControllerConfigService;
import com.yelink.dfs.service.product.ProcedureDefDefectSchemeService;
import com.yelink.dfs.service.product.ProcedureDefDeviceTypeService;
import com.yelink.dfs.service.product.ProcedureDefFileService;
import com.yelink.dfs.service.product.ProcedureDefInspectControllerService;
import com.yelink.dfs.service.product.ProcedureDefMaintainSchemeService;
import com.yelink.dfs.service.product.ProcedureDefMaterialUsedService;
import com.yelink.dfs.service.product.ProcedureDefPostService;
import com.yelink.dfs.service.product.ProcedureDefProcessAssemblyService;
import com.yelink.dfs.service.product.ProcedureDefRelationWorkHoursService;
import com.yelink.dfs.service.product.ProcedureDefectSchemeService;
import com.yelink.dfs.service.product.ProcedureDeviceTargetReferenceService;
import com.yelink.dfs.service.product.ProcedureDeviceTypeService;
import com.yelink.dfs.service.product.ProcedureFileService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.product.ProcedureMaintainSchemeService;
import com.yelink.dfs.service.product.ProcedureMaterialService;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import com.yelink.dfs.service.product.ProcedurePostService;
import com.yelink.dfs.service.product.ProcedureProcessAssemblyService;
import com.yelink.dfs.service.product.ProcedureProcessParameterService;
import com.yelink.dfs.service.product.ProcedureRelationWorkHoursService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.product.ProcessParameterConfigService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.ModuleEnum;
import com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderTypeEnum;
import com.yelink.dfscommon.constant.dfs.product.CraftVersionLimitRangeEnum;
import com.yelink.dfscommon.constant.dfs.product.CraftVersionReleaseEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.DataDelSchema;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.BomRawMaterialReturnDTO;
import com.yelink.dfscommon.dto.dfs.GenerateCodeDTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.PageUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.filter.domain.QueryDTO;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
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
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:30
 */
@Slf4j
@Service
public class CraftServiceImpl extends ServiceImpl<CraftMapper, CraftEntity> implements CraftService {

    private static final String LINE_MODEL_EXCEL_NAME = "工艺路线导入模板";
    private static final String SHEET_1 = "sheet1";

    private static final String TABLE_NAME = "ImpactAnalysisFile";
    private static final String SHEET_NAME = "ImpactAnalysisSheet";
    @Autowired
    private ProcedureService procedureService;
    @Lazy
    @Resource
    private MaterialService materialService;
    @Autowired
    private ApproveConfigService approveConfigService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private CraftProcedureMapper craftProcedureMapper;
    @Autowired
    @Lazy
    private CraftProcedureService craftProcedureService;
    @Resource
    private ApplicationContext applicationContext;
    @Autowired
    private ProcedureMaterialUsedService procedureMaterialUsedService;
    @Resource
    private ProcedureMaterialService procedureMaterialService;
    @Autowired
    private ProcedureDeviceTypeService procedureDeviceTypeService;
    @Autowired
    private ProcedureFileService procedureFileService;
    @Autowired
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Autowired
    private ProcedureProcessAssemblyService processAssemblyService;
    @Autowired
    private ProcedureMaintainSchemeService procedureMaintainSchemeService;
    @Autowired
    private ProcedurePostService procedurePostService;
    @Autowired
    private ProcedureDefectSchemeService procedureDefectSchemeService;
    @Autowired
    private ProcedureControllerConfigService procedureControllerConfigService;
    @Autowired
    private ProcedureDeviceTargetReferenceService procedureDeviceTargetReferenceService;
    @Autowired
    private ProcedureRelationWorkHoursService procedureRelationWorkHoursService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Lazy
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Autowired
    @Lazy
    private OrderWorkOrderService orderWorkOrderService;
//    @Autowired
//    private AssignmentInterface assignmentInterface;
    @Autowired
    private ExtProductOrderInterface extProductOrderInterface;
    @Autowired
    private DictService dictService;
    @Autowired
    private BusinessConfigService businessConfigService;
    @Autowired
    private ModelUploadFileService modelUploadFileService;
    @Resource
    private ExcelService excelService;
    @Resource
    private RedisTemplate redisTemplate;
    @Autowired
    private ProcessParameterConfigService processParameterConfigService;
    @Autowired
    private CraftProcedureInspectControllerService procedureInspectControllerService;
    @Resource
    private CommonDeleteHandler commonDeleteHandler;
    @Resource
    @Lazy
    private BomService bomService;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private ProcedureProcessParameterService procedureProcessParameterService;
    @Resource
    private ProcedureProcessAssemblyService procedureProcessAssemblyService;
    @Resource
    private ProcedureDefMaterialUsedService procedureDefMaterialUsedService;
    @Resource
    private ProcedureDefDeviceTypeService procedureDefDeviceTypeService;
    @Resource
    private ProcedureDefRelationWorkHoursService procedureDefRelationWorkHoursService;
    @Resource
    private ProcedureDefFileService procedureDefFileService;
    @Resource
    private ProcedureDefInspectControllerService procedureDefInspectControllerService;
    @Resource
    private ProcedureDefControllerConfigService procedureDefControllerConfigService;
    @Resource
    private ProcedureDefProcessAssemblyService procedureDefProcessAssemblyService;
    @Resource
    private ProcedureDefDefectSchemeService procedureDefDefectSchemeService;
    @Resource
    private ProcedureDefMaintainSchemeService procedureDefMaintainSchemeService;
    @Resource
    private ProcedureDefPostService procedureDefPostService;
    @Resource
    @Lazy
    private DeleteRecordService deleteRecordService;
    @Resource
    private VersionChangeRecordService versionChangeRecordService;
    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private ProcedureDefCapacityLabelRelationService labelRelationService;
    @Resource
    private CapacityLabelService capacityLabelService;
    @Resource
    private CapacityLabelBasicUnitRelationService capacityLabelBasicUnitRelationService;
    @Resource
    private CraftMaterialRelationService craftMaterialRelationService;
    @Resource
    private FacTypeProcedureService facTypeProcedureService;
    @Resource
    private ModelService modelService;
    @Resource
    private SupplierService supplierService;
    @Resource
    private WorkCenterService workCenterService;
    @Autowired
    private UploadService uploadService;
    @Resource
    private CodeFactory codeFactory;

    @Override
    public Page<CraftEntity> getList(CraftSelectDTO selectDTO) {
        Integer current = selectDTO.getCurrent();
        Integer size = selectDTO.getSize();
        LambdaQueryWrapper<CraftEntity> wrapper = new LambdaQueryWrapper<>();
        // 3.20.3版本，可通过物料编码查询工艺/工艺模板
//        Boolean isTemplate = selectDTO.getIsTemplate();
        // 兼容旧功能，默认查非模板数据
//        if (isTemplate == null) {
//            isTemplate = Constants.FALSE;
//        }
        wrapper.eq(Objects.nonNull(selectDTO.getIsTemplate()), CraftEntity::getIsTemplate, selectDTO.getIsTemplate());
        WrapperUtil.eq(wrapper, CraftEntity::getMaterialId, selectDTO.getMaterialId());
        WrapperUtil.eq(wrapper, CraftEntity::getApprover, selectDTO.getApprover());
        WrapperUtil.eq(wrapper, CraftEntity::getCraftVersion, selectDTO.getVersion());
        WrapperUtil.like(wrapper, CraftEntity::getCraftCode, selectDTO.getCode());
        WrapperUtil.like(wrapper, CraftEntity::getOriginCode, selectDTO.getOriginCode());
        if (StringUtils.isNotBlank(selectDTO.getOriginCodes())) {
            List<String> originCodes = Arrays.stream(selectDTO.getOriginCodes().split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(originCodes)) {
                wrapper.in(CraftEntity::getOriginCode, originCodes);
            }
        }
        WrapperUtil.like(wrapper, CraftEntity::getName, selectDTO.getName());
        WrapperUtil.like(wrapper, CraftEntity::getOriginName, selectDTO.getOriginName());
        wrapper.in(!CollectionUtils.isEmpty(selectDTO.getCraftIds()), CraftEntity::getCraftId, selectDTO.getCraftIds());
        wrapper.between(StringUtils.isNoneEmpty(selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime()),
                CraftEntity::getCreateTime, selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime());
        wrapper.between(StringUtils.isNoneEmpty(selectDTO.getUpdateStartTime(), selectDTO.getUpdateEndTime()),
                CraftEntity::getUpdateTime, selectDTO.getUpdateStartTime(), selectDTO.getUpdateEndTime());
        if (StringUtils.isNotBlank(selectDTO.getProductionState())) {
            List<String> productionStates = Arrays.stream(selectDTO.getProductionState().split(Constant.SEP))
                    .collect(Collectors.toList());
            wrapper.in(CraftEntity::getProductionState, productionStates);
        }
        //状态
        if (StringUtils.isNotBlank(selectDTO.getState())) {
            List<Integer> states = Arrays.stream(selectDTO.getState().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(CraftEntity::getState, states);
        }
        if (Objects.nonNull(selectDTO.getHaveProcessParameter())) {
            List<Integer> craftIds = processParameterConfigService.lambdaQuery()
                    .select(ProcessParameterConfigEntity::getCraftId)
                    .list().stream()
                    .map(ProcessParameterConfigEntity::getCraftId).distinct()
                    .collect(Collectors.toList());
            if (selectDTO.getHaveProcessParameter()) {
                wrapper.in(CraftEntity::getCraftId, craftIds);
            } else {
                wrapper.notIn(CraftEntity::getCraftId, craftIds);
            }
        }
        if (selectDTO.getSortField() == null) {
            wrapper.orderByDesc(CraftEntity::getCreateTime);
        } else {
            boolean isAsc = selectDTO.getIsAsc() != null ? selectDTO.getIsAsc() : true;
            if (SortFieldsEnum.CREATE_TIME.getName().equals(selectDTO.getSortField())) {
                wrapper.orderBy(true, isAsc, CraftEntity::getCreateTime);
            }
            if (SortFieldsEnum.UPDATE_TIME.getName().equals(selectDTO.getSortField())) {
                wrapper.orderBy(true, isAsc, CraftEntity::getUpdateTime);
            }
        }

        //使用物料条件查询
        if (!FieldUtil.objectIsNull(selectDTO.getMaterialFields())) {
            List<String> materialCodes = materialService.materialCodesByMaterialFields(selectDTO.getMaterialFields());
            if (CollectionUtils.isEmpty(materialCodes)) {
                return current == null || size == null ? new Page<>() : new Page<>(current, size);
            }
            // 3.20.3版本，可通过物料编码查询工艺/工艺模板
            List<String> craftTempCodes = craftMaterialRelationService.lambdaQuery().in(CraftMaterialRelationEntity::getMaterialCode, materialCodes)
                    .list().stream()
                    .map(CraftMaterialRelationEntity::getCraftCode)
                    .collect(Collectors.toList());
            wrapper.and(o -> o.in(CraftEntity::getMaterialCode, materialCodes).or()
                    .in(CollectionUtils.isNotEmpty(craftTempCodes), CraftEntity::getCraftCode, craftTempCodes));
        }
        wrapper.orderByDesc(CraftEntity::getCraftId);
        Page<CraftEntity> page;
        if (current == null || size == null) {
            // 查询全部
            List<CraftEntity> list = this.list(wrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            // 分页查询
            page = page(new Page<>(current, size), wrapper);
        }

        // 如果查询结果是工艺模板，则忽略type过滤条件
        List<CraftEntity> originalRecords = page.getRecords();
        long count = originalRecords.stream().filter(CraftEntity::getIsTemplate).count();
        if (StringUtils.isNotBlank(selectDTO.getType()) && count == 0) {
            List<String> types = Arrays.stream(selectDTO.getType().split(Constant.SEP)).toList();
            List<CraftEntity> filteredRecords = originalRecords.stream()
                    .filter(craft -> types.contains(craft.getType()))
                    .collect(Collectors.toList());
            // 计算过滤掉的数量
            int filteredOutCount = originalRecords.size() - filteredRecords.size();
            page.setRecords(filteredRecords);
            // 更新分页信息：过滤后数据可能减少，需要重新设置总数
            page.setTotal(page.getTotal() - filteredOutCount);
        }

        // 填充物料信息
        setMaterialInfo(page.getRecords());
        // 获取中文名称
        showName(page.getRecords());
        return page;
    }


    @Override
    public CraftEntity getCraftByCode(String craftCode) {
        LambdaQueryWrapper<CraftEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CraftEntity::getCraftCode, craftCode)
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .orderByDesc(CraftEntity::getCreateTime)
                .orderByDesc(CraftEntity::getCraftId)
                .last("limit 1");
        return this.getOne(wrapper);
    }

    @Override
    public void export(HttpServletResponse response) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        String fileName = URLEncoder.encode(LINE_MODEL_EXCEL_NAME, StandardCharsets.UTF_8.name());
        response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + ExcelUtil.XLSX +
                "\"; filename*=utf-8'zh_cn'" + fileName + ExcelUtil.XLSX);
        response.setContentType("application/octet-stream;charset=UTF-8");

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet(SHEET_1);
        XSSFRow row = sheet.createRow(0);

        String[] titles = {"模板", "工艺编号", "工艺名称", "工艺版本号",
                "有效期", "成品编号", "成品名称", "成品版本号",
                "发布状态", "工序编号", "工序名称", "工序路径编号",
                "工位类型编号", "是否并行工位", "标准工时",
                "理论工作效率", "是否为最后一道工序", "生产描述"};
        // 创建一个单元格样式
        XSSFCellStyle style = workbook.createCellStyle();

        // 填充色
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFillForegroundColor(new XSSFColor(new java.awt.Color(226, 239, 218), new DefaultIndexedColorMap()));
        //表格
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        setValue(row, titles, style);

        //第二行举例说明
        XSSFRow row2 = sheet.createRow(1);
        String[] examples = {"填写注意事项", "数字和字母和特殊字符", "支持中英文", "数字和字母和特殊字符",
                "如2020/1/8-2021/1/8", "数字和字母和特殊字符", "支持中英文", "数字和字母和特殊字符", "填写 未发布、 已发布", "数字和字母和特殊字符",
                "中英文", "数字和.", "1> a/b/c(a:产线类型，b:产线分支，c:工位类型)\n" + "2> 必须和产品模板中产线类型编号，产线分支，工位类型顺序编号保持一致",
                "填 是、否", "如8", "如80%", "填 是、否", "生产描述"};
        XSSFCellStyle exampleStyle = workbook.createCellStyle();
        //表格
        exampleStyle.setBorderBottom(BorderStyle.THIN);
        exampleStyle.setBorderLeft(BorderStyle.THIN);
        exampleStyle.setBorderRight(BorderStyle.THIN);
        exampleStyle.setBorderTop(BorderStyle.THIN);
        exampleStyle.setAlignment(HorizontalAlignment.CENTER);
        XSSFFont font = workbook.createFont();
        font.setColor(new XSSFColor(new java.awt.Color(91, 155, 213), new DefaultIndexedColorMap()));
        font.setItalic(true);
        exampleStyle.setFont(font);
        setValue(row2, examples, exampleStyle);

        //设置列宽
        sheet.setColumnWidth(0, 3 * 2 * 256);
        sheet.setColumnWidth(1, 7 * 2 * 256);
        sheet.setColumnWidth(2, 8 * 2 * 256);
        sheet.setColumnWidth(3, 6 * 2 * 256);
        sheet.setColumnWidth(4, 9 * 2 * 256);
        sheet.setColumnWidth(5, 9 * 2 * 256);
        sheet.setColumnWidth(6, 6 * 2 * 256);
        sheet.setColumnWidth(7, 6 * 2 * 256);
        sheet.setColumnWidth(8, 5 * 2 * 256);
        sheet.setColumnWidth(9, 5 * 2 * 256);
        sheet.setColumnWidth(10, 5 * 2 * 256);
        sheet.setColumnWidth(11, 7 * 2 * 256);
        sheet.setColumnWidth(12, 7 * 2 * 256);
        sheet.setColumnWidth(13, 7 * 2 * 256);
        sheet.setColumnWidth(14, 10 * 2 * 256);
        sheet.setColumnWidth(15, 6 * 2 * 256);

        // 第七步，将文件输出到客户端浏览器
        try {
            workbook.write(out);
            out.flush();
            out.close();
        } catch (Exception e) {
            log.error("excel导出异常", e);
        }
    }

    private void setValue(XSSFRow row, String[] titles, XSSFCellStyle style) {
        int i = 0;
        for (String title : titles) {
            XSSFCell cell = row.createCell(i);
            cell.setCellValue(title);
            if (i != 0) {
                cell.setCellStyle(style);
            }
            i++;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchImport(MultipartFile file, String username) throws IOException {
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT_SLASH);
        Date now = new Date();
        if (!file.isEmpty()) {
            XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
            CraftEntity craft = null;
            ProcedureEntity procedure;
            XSSFSheet modelSheet = workbook.getSheet(SHEET_1);
            short lastCellNum = modelSheet.getRow(0).getLastCellNum();
            for (int i = 2; i < modelSheet.getPhysicalNumberOfRows(); i++) {
                XSSFRow row = modelSheet.getRow(i);
                if (row == null) {
                    continue;
                }
                List<String> strings = new ArrayList<>();
                for (int j = 1; j < lastCellNum; j++) {
                    if (row.getCell(j) == null) {
                        strings.add("");
                    } else {
                        row.getCell(j).setCellType(CellType.STRING);
                        strings.add(row.getCell(j).getStringCellValue().trim());
                    }
                }
                //工艺编号
                String rawValue1 = strings.get(0);
                //工艺名称
                String rawValue2 = strings.get(1);
                //工艺版本号
                String rawValue3 = strings.get(2);
                //有效期
                String rawValue4 = strings.get(3);
                //成品编号
                String rawValue5 = strings.get(4);
                //成品名称
                String rawValue6 = strings.get(5);
                //成品版本号
                String rawValue7 = strings.get(6);
                //发布状态
                String rawValue8 = strings.get(7);
                if (StringUtils.isNotBlank(rawValue1)
                        && StringUtils.isNotBlank(rawValue2)
                        && StringUtils.isNotBlank(rawValue3)
                        && StringUtils.isNotBlank(rawValue4)
                        && StringUtils.isNotBlank(rawValue5)
                        && StringUtils.isNotBlank(rawValue6)
                        && StringUtils.isNotBlank(rawValue7)
                        && StringUtils.isNotBlank(rawValue8)) {
                    String[] rawValue4s = rawValue4.trim().split("-");
                    Date from, to;
                    try {
                        from = format.parse(rawValue4s[0]);
                        to = format.parse(rawValue4s[1]);
                    } catch (ParseException e) {
                        from = new Date();
                        to = from;
                        log.error("日期格式错误", e);
                    }
                    MaterialEntity material = getMaterial(rawValue5, rawValue6, rawValue7);
                    craft = CraftEntity.builder()
                            .craftCode(rawValue1)
                            .name(rawValue2)
                            .craftVersion(rawValue3)
                            .validityFrom(from)
                            .validityTo(to)
                            .materialCode(material.getCode())
                            .materialId(material.getId())
                            .createBy(username)
                            .createTime(now)
                            .build();
                    QueryWrapper<CraftEntity> wrapper = new QueryWrapper<>();
                    wrapper.lambda().eq(CraftEntity::getCraftCode, craft.getCraftCode())
                            .eq(CraftEntity::getIsTemplate, Constants.FALSE);
                    List<CraftEntity> list = this.list(wrapper);
                    if (list.size() > 0) {
                        throw new ResponseException(RespCodeEnum.CRAFT_REPEAT_IMPORT_FAIL);
                    }
                    this.save(craft);
                    this.initOriginInfo(craft);
                    //发送kafka消息
                    messagePushToKafkaService.pushNewMessage(craft, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_ADD_MESSAGE);
                    log.info("##############工艺插入:{}", craft);
                }
                if (craft == null) {
                    //工艺编号
                    if (StringUtils.isBlank(rawValue1)) {
                        throw new ResponseException(RespCodeEnum.CRAFT_CODE_IS_EMPTY);
                    }
                    //工艺名称
                    if (StringUtils.isBlank(rawValue2)) {
                        throw new ResponseException(RespCodeEnum.CRAFT_NAME_IS_EMPTY);
                    }
                    //工艺版本号
                    if (StringUtils.isBlank(rawValue3)) {
                        throw new ResponseException(RespCodeEnum.CRAFT_VERSION_IS_EMPTY);
                    }
                    //有效期
                    if (StringUtils.isBlank(rawValue4)) {
                        throw new ResponseException(RespCodeEnum.CRAFT_PERIOD_IS_BLANK);
                    }
                    //成品编号
                    if (StringUtils.isBlank(rawValue5)) {
                        throw new ResponseException(RespCodeEnum.MATERIAL_CODE_IS_EMPTY);
                    }
                    //成品名称
                    if (StringUtils.isBlank(rawValue6)) {
                        throw new ResponseException(RespCodeEnum.MATERIAL_NAME_IS_EMPTY);
                    }
                    //成品版本号
                    if (StringUtils.isBlank(rawValue7)) {
                        throw new ResponseException(RespCodeEnum.MATERIAL_VERSION_IS_EMPTY);
                    }
                    //发布状态
                    if (StringUtils.isBlank(rawValue8)) {
                        throw new ResponseException(RespCodeEnum.PUBLISH_STATE_IS_BLANK);
                    }
                }
                //工序编号
                String rawValue9 = strings.get(8);
                if (StringUtils.isBlank(rawValue9)) {
                    throw new ResponseException(RespCodeEnum.PROCEDURE_CODE_IS_BLANK);
                }
                //工序名称
                String rawValue10 = strings.get(9);
                if (StringUtils.isBlank(rawValue10)) {
                    throw new ResponseException(RespCodeEnum.PROCEDURE_NAME_IS_BLANK);
                }
                //工位类型编号
                String rawValue12 = strings.get(11);
                if (StringUtils.isBlank(rawValue12)) {
                    throw new ResponseException(RespCodeEnum.FAC_TYPE_CODE_IS_BLANK);
                }
                procedure = ProcedureEntity.builder()
                        .procedureCode(rawValue9)
                        .name(rawValue10)
                        .createBy(username)
                        .createTime(now)
                        .build();
                procedureService.save(procedure);
                //发送kafka消息
                messagePushToKafkaService.pushNewMessage(procedure, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_PROCEDURE_ADD_MESSAGE);
            }
        }
    }


    private MaterialEntity getMaterial(String materialCode, String materialName, String materialVersion) {
        QueryWrapper<MaterialEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(MaterialEntity::getCode, materialCode)
                .eq(MaterialEntity::getName, materialName)
                .eq(MaterialEntity::getVersion, materialVersion);
        List<MaterialEntity> list = materialService.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            return list.get(0);
        }
        throw new ResponseException(RespCodeEnum.PRODUCTION_FAIL2SEL);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CraftEntity removeEntityById(Integer id) {
        CraftEntity entity = getById(id);
        if (entity == null) {
            return null;
        }
        // 删除相关表
        List<DataDelSchema> deleteSchemas = getDeleteSchemas();
        preHandleData(entity, deleteSchemas);
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(Collections.singleton(entity.getMaterialCode()));
        // 保存相关数据
        DataDelVO dataDelVO = commonDeleteHandler.buildDeleteRecord(deleteSchemas);
        dataDelVO.getDeleteRecords().forEach(e -> {
            e.setOrderNumber(entity.getCraftCode());
            e.setMaterialCode(entity.getMaterialCode());
            e.setMaterialName(materialCodeNameMap.get(entity.getMaterialCode()));
            e.setOrderType(ModuleEnum.CRAFT.getCode());
        });
        deleteRecordService.saveBatch(dataDelVO.getDeleteRecords());
        // 执行删除
        commonDeleteHandler.doDelete(dataDelVO.getLastDeletes());
        if (!entity.getIsTemplate()) {
            // 物料有无生效状态的工艺 事件
            applicationContext.publishEvent(new MaterialHaveReleasedStateCraftEvent(this, entity));
            // 推送消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_DELETE_MESSAGE);
        } else {
            // 推送消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_TEMPLATE_DELETE_MESSAGE);
        }
        return entity;
    }

    @Override
    public CraftEntity getCraftByMaterialCode(String materialCode) {
        QueryWrapper<CraftEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(CraftEntity::getMaterialCode, materialCode)
                .eq(CraftEntity::getIsTemplate, Constants.FALSE)
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .orderByDesc(CraftEntity::getCreateTime)
                .orderByDesc(CraftEntity::getCraftId)
                .last("limit 1");
        CraftEntity craftEntity = this.getOne(queryWrapper);
        if (craftEntity != null) {
            return craftEntity;
        }
        List<CraftEntity> defaultCraftList = this.getDefaultCraftListByMaterialCode(materialCode);
//        if (defaultCraftList.size() > 1) {
//            throw new ResponseException(RespCodeEnum.IS_EXIST_MANY_DEFAULT_CRAFT);
//        }
        // 工艺模板默认取第一个，防止其他业务调用此方法报错  --  绕燕生 20230705 版本2.17.2
        return CollectionUtils.isEmpty(defaultCraftList) ? null : defaultCraftList.get(0);
    }

    /**
     * 当物料无生效的工艺，又启用且有默认工艺时，取默认工艺
     * 新版本允许有多个默认工艺 -- 2.17.2 绕燕生
     *
     * @param materialCode
     * @return
     */
    @Override
    public List<CraftEntity> getDefaultCraftListByMaterialCode(String materialCode) {
        List<CraftEntity> craftEntities = new ArrayList<>();
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(materialCode);
        if (Objects.nonNull(materialEntity)) {
            // 获取物料类型配置
            DictEntity dictEntity = dictService.getById(materialEntity.getType());
            if (Objects.nonNull(dictEntity) && Constants.TRUE_STR.equals(dictEntity.getUnit()) && StringUtils.isNotBlank(dictEntity.getValue())) {
                List<String> defaultCraftIds = Arrays.stream(dictEntity.getValue().split(Constant.SEP)).collect(Collectors.toList());
                craftEntities = this.listByIds(defaultCraftIds);
            }
        }
        return craftEntities;
    }

    @Override
    public List<DefaultCraftVO> getDefaultCraftList(DefaultCraftMaterialDTO materialDTO) {
        List<DefaultCraftVO> defaultCraftVOS = new ArrayList<>();
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialDTO.getMaterialCodes()).list();
        if (CollectionUtils.isEmpty(materialEntities)) {
            return defaultCraftVOS;
        }
        List<Integer> materialTypes = materialEntities.stream().map(MaterialEntity::getType).collect(Collectors.toList());
        // 获取物料类型配置
        List<DictEntity> dictEntities = dictService.lambdaQuery()
                .in(DictEntity::getId, materialTypes)
                .eq(DictEntity::getUnit, Constants.TRUE_STR)
                .isNotNull(DictEntity::getValue)
                .list();
        if (CollectionUtils.isEmpty(dictEntities)) {
            return defaultCraftVOS;
        }
        for (DictEntity dictEntity : dictEntities) {
            List<String> defaultCraftIds = Arrays.stream(dictEntity.getValue().split(Constant.SEP)).collect(Collectors.toList());
            List<CraftEntity> defaultCraftEntities = this
                    .lambdaQuery().in(CraftEntity::getCraftId, defaultCraftIds)
                    .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                    .orderByDesc(CraftEntity::getCreateTime).list();
            defaultCraftVOS.add(DefaultCraftVO.builder()
                    .materialType(dictEntity.getId())
                    .craftEntities(defaultCraftEntities)
                    .build());
        }
        return defaultCraftVOS;
    }

    @Override
    public CraftEntity saveEntity(CraftEntity entity) {
        // 工艺编码生成逻辑调整
        Map<String, String> numberMap = new HashMap<>();
        Map<String, String> relatedMap = new HashMap<>();
        numberMap.put("6", entity.getMaterialCode());
        relatedMap.put("materialCode", entity.getMaterialCode());

        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder()
                    .id(entity.getNumberRuleId())
                    .numberMap(numberMap)
                    .relatedMap(relatedMap);

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getOriginCode())) {
                Map<String, String> artificialMap = new HashMap<>(numberMap);
                artificialMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getOriginCode());
                ruleSeqBuilder.numberMap(artificialMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, CraftEntity::getOriginCode);
            entity.setOriginCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getOriginCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            }
            // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
            // 重复检查逻辑在后面处理
        }
        boolean innerOperate = entity.getInnerOperate();
        entity.setCraftId(null);
        Boolean isTemplate = entity.getIsTemplate();
        // 默认非模板
        if (isTemplate == null) {
            isTemplate = Constants.FALSE;
            entity.setIsTemplate(isTemplate);
        }
        // 设置工艺为创建状态
        if (!innerOperate && entity.getState() == null) {
            entity.setState(CraftStateEnum.CREATE.getCode());
        }
        // 如果没有使用编码规则且有编码值，需要检查重复
        if (Objects.isNull(entity.getNumberRuleId()) && StringUtils.isNotBlank(entity.getOriginCode())) {
            LambdaUpdateWrapper<CraftEntity> wrapper = new LambdaUpdateWrapper<>();
            entity.setCraftCode(entity.getOriginCode() + Constant.LEFT_BRACKET + entity.getCraftVersion() + Constant.RIGHT_BRACKET);
            wrapper.eq(CraftEntity::getCraftCode, entity.getCraftCode());
            wrapper.eq(CraftEntity::getIsTemplate, entity.getIsTemplate());
            long count = this.count(wrapper);
            if (count > 0) {
                if (!isTemplate) {
                    throw new ResponseException(RespCodeEnum.CRAFT_FAIL2SAME_CODE);
                } else {
                    // 工艺模板
                    throw new ResponseException(RespCodeEnum.TEMPLATE_CODE_DUPLICATE);
                }
            }
        }
        // 如果需要审批，则缺省为待审核状态
        if (!isTemplate && approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        if (isTemplate && approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT_TEMPLATE.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        if (StringUtils.isBlank(entity.getCraftVersion())) {
            entity.setCraftVersion(generateVersion(entity.getCraftCode()));
        }
        entity.setCraftCode(entity.getOriginCode() + Constant.LEFT_BRACKET + entity.getCraftVersion() + Constant.RIGHT_BRACKET);
        entity.setCreateTime(Optional.ofNullable(entity.getCreateTime()).orElse(new Date()));
        entity.setCreateBy(Optional.ofNullable(entity.getCreateBy()).orElse(userAuthenService.getUsername()));
        this.save(entity);
        initOriginInfo(entity);
        //发送kafka消息
        if (!isTemplate) {
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_ADD_MESSAGE);
        } else {
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_TEMPLATE_ADD_MESSAGE);
        }
        if (!innerOperate) {
            versionChangeRecordService.changeVersion(VersionChangeDTO.builder()
                    .relateType(VersionModelIdEnum.CRAFT)
                    .description("工艺 - 新增")
                    .relateId(entity.getCraftId())
                    .versionCurrent(entity.getCraftVersion())
                    .build()
            );
        }
        refreshReleasedCraft(Collections.singletonList(entity.getCraftId()));
        return entity;
    }

    @Override
    public void initOriginInfo(CraftEntity entity) {
        entity.setOriginId(Optional.ofNullable(entity.getOriginId()).orElse(entity.getCraftId()));
        entity.setOriginCode(Optional.ofNullable(entity.getOriginCode()).orElse(entity.getCraftCode()));
        entity.setOriginName(Optional.ofNullable(entity.getOriginName()).orElse(entity.getName()));
        this.updateById(entity);
    }

    private void checkCraft(CraftEntity entity) {
        LambdaQueryWrapper<CraftEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CraftEntity::getMaterialCode, entity.getMaterialCode());
        wrapper.select(CraftEntity::getCraftCode);
        List<CraftEntity> lists = this.list(wrapper);
        for (CraftEntity list : lists) {
            if (!entity.getCraftCode().equals(list.getCraftCode())) {
                throw new ResponseException(RespCodeEnum.CRAFT_MATERIAL_CODE_IS_USED);
            }
        }
    }

    /**
     * 新增生效工艺
     *
     * @param entity
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveReleasedEntity(CraftEntity entity) {
        Boolean isTemplate = entity.getIsTemplate();
        // 默认非模板
        if (isTemplate == null) {
            isTemplate = Constants.FALSE;
            entity.setIsTemplate(isTemplate);
        }
        if (!isTemplate && approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        if (isTemplate && approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT_TEMPLATE.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        saveEntity(entity);
        entity.setState(CraftStateEnum.RELEASED.getCode());
        updateEntityById(entity);
        // 物料有无生效状态的工艺 事件
        if (!isTemplate) {
            applicationContext.publishEvent(new MaterialHaveReleasedStateCraftEvent(this, entity));
        }
    }

    @Override
    public CraftEntity getEntityById(Integer id) {
        CraftEntity craftEntity = this.getById(id);
        craftEntity.setMaterialFields(materialService.getMaterialEntityByCode(craftEntity.getMaterialCode()));
        // 获取中文名称
        showName(Stream.of(craftEntity).collect(Collectors.toList()));
        buildLastVersion(craftEntity);
        return craftEntity;
    }

    private void buildLastVersion(CraftEntity craft) {
        // 获取最大修订次数
        Integer latestVersionRevision = versionChangeRecordService.getLatestVersionRevision(VersionChangeRecordSelectDTO
                .builder()
                .relateType(VersionModelIdEnum.CRAFT)
                .relateId(craft.getCraftId()).build());
        craft.setVersionRevision(latestVersionRevision);
    }

    @Override
    public List<CraftEntity> getEntitiesByCraftId(Integer craftId) {
        CraftEntity craftEntity = this.getById(craftId);
        if (craftEntity == null) {
            return new ArrayList<>();
        }
        List<CraftEntity> craftEntityList = Stream.of(craftEntity).collect(Collectors.toList());
        showName(craftEntityList);
        List<String> materialCodes = craftEntityList.stream().map(CraftEntity::getMaterialCode).collect(Collectors.toList());
        List<MaterialEntity> materialsByCodes = materialService.getMaterialsByCodes(materialCodes);
        Map<String, MaterialEntity> collect = materialsByCodes.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        for (CraftEntity entity : craftEntityList) {
            entity.setMaterialFields(collect.get(entity.getMaterialCode()));
        }
        return craftEntityList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateEntityById(CraftEntity entity) {
        CraftEntity oldCraft = getById(entity.getCraftId());
        if (oldCraft == null) {
            throw new ResponseException(String.format("id=%s的工艺不存在", entity.getCraftId()));
        }
        // 如果是生效状态，则量产态不能改为试产状态
        boolean changeProductionState = !Objects.equals(oldCraft.getProductionState(), entity.getProductionState())
                && ProductionStateEnum.TEST_PRODUCTION.getCode().equals(entity.getProductionState());
        if (oldCraft.getState() == CraftStateEnum.RELEASED.getCode() && changeProductionState) {
            throw new ResponseException(RespCodeEnum.DFS_CRAFT_STATE_NOT_CROSS_LEVEL);
        }
        // 工艺编码不能更新，直接设置为老的
        entity.setCraftCode(oldCraft.getCraftCode());
        // 原始的信息
        entity.setOriginId(Optional.ofNullable(oldCraft.getOriginId()).orElse(oldCraft.getCraftId()));
        entity.setOriginCode(Optional.ofNullable(oldCraft.getOriginCode()).orElse(oldCraft.getCraftCode()));
        entity.setOriginName(Optional.ofNullable(oldCraft.getOriginName()).orElse(oldCraft.getName()));
        // 名称改变, originName一起变
        if (!Objects.equals(entity.getName(), oldCraft.getName())) {
            entity.setOriginName(entity.getName());
        }
        // 默认非模板
        boolean isTemplate = Optional.ofNullable(entity.getIsTemplate()).orElse(false);
        // 版本有变更
        boolean changeVersion = !Objects.equals(oldCraft.getCraftVersion(), entity.getCraftVersion());
        // 保存为新版本（全新的实例）
        boolean saveToCopy = entity.getSaveToCopy();

        // 如果是驳回状态,修改数据后变更为待审核状态。此处只要是创建状态,状态改为待审批可覆盖这个需求
        if (!isTemplate && entity.getState() == CraftStateEnum.CREATE.getCode()
                && approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        // 如果是驳回状态,修改数据后变更为待审核状态。此处只要是创建状态,状态改为待审批可覆盖这个需求
        if (isTemplate && entity.getState() == CraftStateEnum.CREATE.getCode()
                && approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT_TEMPLATE.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        if (entity.getState().equals(CraftStateEnum.RELEASED.getCode())) {
            // 判断设置的工艺路线是否正确
            List<CraftProcedureEntity> craftRouteTree = craftProcedureService.getCraftTree(entity.getCraftId());
            if (CollectionUtils.isEmpty(craftRouteTree)) {
                throw new ResponseException(RespCodeEnum.RELEASE_CRAFT_NEED_PROCEDURE);
            }
            craftRouteJudge(craftRouteTree);
            // 工艺路线里绑定的工序需要绑定工序组
            bindCraftProcedureGroup(entity.getCraftId());
            // 生效的工艺，关联的物料需要取消关联工艺模板
            if (StringUtils.isNotBlank(entity.getMaterialCode())) {
                craftMaterialRelationService.lambdaUpdate().eq(CraftMaterialRelationEntity::getMaterialCode, entity.getMaterialCode()).remove();
            }
            // 状态变更
            if (!Objects.equals(oldCraft.getState(), entity.getState())) {
                entity.setReleaseTime(new Date());
            }
        }
        boolean ret = true;
        if (saveToCopy) {
            // 获取版本号
            String newVersion;
            String originCode = oldCraft.getOriginCode();
            if (changeVersion) {
                String curVersion = entity.getCraftVersion();
                String uniCode = buildVersionInfo(originCode, curVersion);
                boolean exists = lambdaQuery()
                        .eq(CraftEntity::getCraftCode, uniCode)
                        .or(o -> o
                                .eq(CraftEntity::getOriginCode, originCode)
                                .eq(CraftEntity::getCraftVersion, curVersion)
                        )
                        .exists();
                if (exists) {
                    throw new ResponseException(String.format("工艺:[%s]已存在", uniCode));
                }
                newVersion = curVersion;
            } else {
                // 引用编码规则
                newVersion = generateVersion(originCode);
            }
            // 工艺工序相关所有都要
            Integer newCraftId = copyCraft(CraftCopyDTO.builder()
                            .id(oldCraft.getCraftId())
                            .craftCode(buildVersionInfo(originCode, newVersion))
                            .craftName(buildVersionInfo(oldCraft.getOriginName(), newVersion))
                            .craftVersion(newVersion)
                            .innerCopy(true)
                            .build(),
                    userAuthenService.getUsername()
            );
            versionChangeRecordService.changeVersion(VersionChangeDTO.builder()
                    .relateType(VersionModelIdEnum.CRAFT)
                    .description("工艺 - 版本变更")
                    .relateId(newCraftId)
                    .firstId(oldCraft.getOriginId())
                    .versionCurrent(newVersion)
                    .change(VersionChangeDTO.ChangeDTO.builder()
                            .lastId(oldCraft.getCraftId())
                            .lastVersion(oldCraft.getCraftVersion())
                            .build()
                    )
                    .build()
            );

        } else {
            ret = this.updateById(entity);
            versionChangeRecordService.changeVersion(VersionChangeDTO.builder()
                    .relateType(VersionModelIdEnum.CRAFT)
                    .description("工艺 - 更新")
                    .relateId(entity.getCraftId())
                    .versionCurrent(entity.getCraftVersion())
                    .build()
            );
        }
        this.refreshReleasedCraft(Collections.singletonList(entity.getCraftId()));
        //删除缓存
        redisTemplate.delete(RedisKeyPrefix.SCANNER_LAST_PROCEDURES);
        LambdaQueryWrapper<CraftProcedureEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(CraftProcedureEntity::getCraftId, entity.getCraftId());
        List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.list(qw);
        for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntityList) {
            redisTemplate.delete(RedisKeyPrefix.SCANNER_PROCEDURE_CONTROLLER_CONFIG + craftProcedureEntity.getId());
        }
        if (!isTemplate) {
            //发送kafka消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_UPDATE_MESSAGE);
            // 物料有无生效状态的工艺 事件
            applicationContext.publishEvent(new MaterialHaveReleasedStateCraftEvent(this, entity));
        } else {
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_TEMPLATE_UPDATE_MESSAGE);
        }
        return ret;
    }

    private String generateVersion(String originCode) {
        String newVersion = null;
        int createVersionCount = 0;
//                MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(oldCraft.getMaterialCode());
        while (createVersionCount++ < 10) {
            // 需要按工艺编码归一，且获取的数据中需要剔除工艺编码信息，保留版本号
            Map<String, String> numberMap = new HashMap<>(8);
            numberMap.put(RulePrefixEnum.CRAFT_CODE.getCode(), originCode);
//                    numberMap.put(RulePrefixEnum.MATERIAL_CODE_TYPE.getCode(), oldCraft.getMaterialCode());
//                    numberMap.put(RulePrefixEnum.MATERIAL_TYPE_CODE.getCode(), dictService.getById(materialEntity.getType()).getCode());
            Map<String, String> relatedMap = new HashMap<>(8);
            relatedMap.put(AutoIncrementConfigureTypeEnum.CRAFT_CODE.getCode(), originCode);
            GenerateCodeDTO build = GenerateCodeDTO.builder()
                    .type("106")
                    .numberMap(numberMap)
                    .relatedMap(relatedMap)
                    .build();
            String curVersion = numberRuleService.generateCodeByTypeWithNewTra(build);
            if (curVersion == null) {
                throw new ResponseException("默认的工艺版本的编码规则没有'自动生成序号'");
            }
            // 将originCode替换为空字符串
            curVersion = curVersion.replace(originCode, "");
            String finalCurVersion = curVersion;
            boolean exists = lambdaQuery()
                    .eq(CraftEntity::getCraftCode, buildVersionInfo(originCode, curVersion))
                    .or(o -> o
                            .eq(CraftEntity::getOriginCode, originCode)
                            .eq(CraftEntity::getCraftVersion, finalCurVersion)
                    )
                    .exists();
            if (!exists) {
                newVersion = curVersion;
                break;
            }
        }
        if (newVersion == null) {
            throw new ResponseException("尝试按照编码规则生成新版本失败，请重试或创建新的版本编码规则（需带有自动生成项）");
        }
        return newVersion;
    }

    private String buildVersionInfo(String info, String version) {
        return info + "(" + version + ")";
    }

    /**
     * 工艺路线里绑定的工序需要绑定工序组
     */
    @Override
    public void bindCraftProcedureGroup(Integer craftId) {
        // 获取无上级工序的工艺工序
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.listByCraftId(craftId);
        if (CollectionUtils.isEmpty(craftProcedureEntities)) {
            return;
        }
        List<CraftProcedureEntity> noSupProcedureEntities = craftProcedureEntities.stream()
                .filter(o -> StringUtils.isBlank(o.getSupProcedureId())).collect(Collectors.toList());
        Map<String, List<CraftProcedureEntity>> map = craftProcedureEntities.stream()
                .filter(o -> StringUtils.isNotBlank(o.getSupProcedureId()))
                .collect(Collectors.groupingBy(CraftProcedureEntity::getSupProcedureId));
        for (CraftProcedureEntity noSupProcedureEntity : noSupProcedureEntities) {
            noSupProcedureEntity.setCraftProcedureGroup(UUID.randomUUID().toString());
            craftProcedureMapper.updateById(noSupProcedureEntity);
            // 获取上级工序为该工序的工艺工序，设置工序组
            setCraftProcedureGroup(map, noSupProcedureEntity);
        }
    }

    /**
     * 获取上级工序为该工序的工艺工序，设置工序组
     */
    private void setCraftProcedureGroup(Map<String, List<CraftProcedureEntity>> map, CraftProcedureEntity noSupProcedureEntity) {
        List<CraftProcedureEntity> subProcedureEntities = map.get(noSupProcedureEntity.getId().toString());
        if (!CollectionUtils.isEmpty(subProcedureEntities)) {
            // 如果不为空，则判断两个工序是否属于同一工作中心，如果相同，则为同一个工序组，否则新增工序组
            // subProcedureEntity--下级工序
            for (CraftProcedureEntity subProcedureEntity : subProcedureEntities) {
                // 工艺工序中工作中心存在可能为空的情况
                if (StringUtils.isNotEmpty(subProcedureEntity.getWorkCenterIds())) {
                    String uuid = subProcedureEntity.getWorkCenterIds().equals(noSupProcedureEntity.getWorkCenterIds()) ?
                            noSupProcedureEntity.getCraftProcedureGroup() : UUID.randomUUID().toString();
                    subProcedureEntity.setCraftProcedureGroup(uuid);
                    craftProcedureMapper.updateById(subProcedureEntity);
                }
                setCraftProcedureGroup(map, subProcedureEntity);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        CraftEntity entity = this.getById(id);
        if (entity == null || entity.getState() == null) {
            return;
        }
        // 判断设置的工艺路线是否正确
        List<CraftProcedureEntity> craftRouteTree = craftProcedureService.getCraftTree(id);
        craftRouteJudge(craftRouteTree);

        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(CraftStateEnum.CREATE.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(approvalSuggestion);
            entity.setActualApprover(username);
            entity.setApprovalTime(new Date());
            if (toApproved) {
                entity.setState(CraftStateEnum.RELEASED.getCode());
            }
            this.updateById(entity);
            // 工艺路线里绑定的工序需要绑定工序组
            bindCraftProcedureGroup(entity.getCraftId());
            if (!entity.getIsTemplate()) {
                // 物料有无生效状态的工艺 事件
                applicationContext.publishEvent(new MaterialHaveReleasedStateCraftEvent(this, entity));
                // 推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_APPROVAL_STATUS_CHANGE_MESSAGE);
            } else {
                // 推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_TEMPLATE_APPROVAL_STATUS_CHANGE_MESSAGE);
            }
            this.setCraftMaterialName(Collections.singletonList(entity));
            sendApproveMsg(entity);
        }
    }

    /**
     * 如果最后一道工序的`是否为最后一道工序`字段为否，则认为路线配置错误
     */
    private void craftRouteJudge(List<CraftProcedureEntity> craftRouteTree) {
        for (CraftProcedureEntity craftProcedureEntity : craftRouteTree) {
            if (CollectionUtils.isEmpty(craftProcedureEntity.getChildren()) && craftProcedureEntity.getIsLastProcedure().equals(Constant.NO)) {
                throw new ResponseException("工艺路线配置存在逻辑问题，请重新配置");
            }
            if (!CollectionUtils.isEmpty(craftProcedureEntity.getChildren()) && craftProcedureEntity.getIsLastProcedure().equals(Constant.YES)) {
                throw new ResponseException("工艺路线配置存在逻辑问题，请重新配置");
            }
            craftRouteJudge(CollectionUtils.isEmpty(craftProcedureEntity.getChildren()) ? new ArrayList<>() : craftProcedureEntity.getChildren());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void approveBatch(ApproveBatchDTO dto) {
        List<Integer> ids = dto.getIds();
        Integer approvalStatus = dto.getApprovalStatus();
        if (CollectionUtils.isEmpty(ids) || approvalStatus == null) {
            return;
        }
        List<CraftEntity> entities = this.listByIds(ids);
        // 判断设置的工艺路线是否正确
        for (CraftEntity entity : entities) {
            List<CraftProcedureEntity> craftRouteTree = craftProcedureService.getCraftTree(entity.getCraftId());
            craftRouteJudge(craftRouteTree);
        }
//        List<String> approvers = entities.stream().map(CraftEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<CraftEntity> list = entities.stream().filter(o -> CraftStateEnum.CREATE.getCode() == o.getState())
                .peek(o -> {
                    if (o.getApprovalStatus() == null) {
                        o.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                    }
                })
                .filter(o -> o.getApprovalStatus().equals(ApprovalStatusEnum.TO_BE_APPROVAL.getCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date date = new Date();
        for (CraftEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setState(CraftStateEnum.RELEASED.getCode());
            }
            // 工艺路线里绑定的工序需要绑定工序组
            bindCraftProcedureGroup(entity.getCraftId());
        }
        this.updateBatchById(list);
        this.setCraftMaterialName(list);
        list.forEach(entity -> {
            if (!entity.getIsTemplate()) {
                // 物料有无生效状态的工艺 事件
                applicationContext.publishEvent(new MaterialHaveReleasedStateCraftEvent(this, entity));
                // 推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_APPROVAL_STATUS_CHANGE_MESSAGE);
            } else {
                // 推送消息
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_TEMPLATE_APPROVAL_STATUS_CHANGE_MESSAGE);
            }
            sendApproveMsg(entity);
        });
    }

    private void setCraftMaterialName(Collection<CraftEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> materialCodes = list.stream().map(CraftEntity::getMaterialCode).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(materialCodes)) {
            return;
        }
        Map<String, String> map = materialService.getMaterialCodeNameMap(materialCodes);
        list.forEach(entity -> entity.setMaterialName(map.get(entity.getMaterialCode())));
    }

    private void sendApproveMsg(CraftEntity entity) {
        NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                .sendUsername(entity.getActualApprover())
                .craftCode(entity.getCraftCode())
                .craftName(entity.getName())
                .materialCode(entity.getMaterialCode())
                .materialName(entity.getMaterialName())
                .approvalTime(DateUtil.format(new Date(), DateUtil.DATETIME_FORMAT))
                .approvalStateName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()))
                .noticeType(NoticeTypeEnum.APPROVE_CRAFT_NOTICE.getCode())
                .redisKey(NoticeTypeEnum.APPROVE_CRAFT_NOTICE.getCode() + entity.getCraftCode() + DateUtil.format(new Date(), DateUtil.DATETIME_FORMAT))
                .build();
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
    }

    @Override
    public CraftEntity getCraftEntityByCraftCode(String craftCode) {
        LambdaQueryWrapper<CraftEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CraftEntity::getCraftCode, craftCode).eq(CraftEntity::getIsTemplate, Constants.FALSE);
        return this.getOne(wrapper);
    }

    @Override
    public List<CraftEntity> getListByMaterialCode(String materialCode, String businessType) {
        String typeCode = null;
        if (Objects.nonNull(businessType)) {
            //正常工单获取正常的工艺，返工工单既可以获取正常又可以获取返工工艺
            typeCode = Objects.equals(WorkOrderTypeEnum.STANDARD_WORK_ORDER.getCode(), businessType) ? CraftTypeEnum.NORMAL.getCode() : CraftTypeEnum.REWORK.getCode();
        }
//        LambdaQueryWrapper<CraftEntity> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(CraftEntity::getMaterialCode, materialCode)
//                .eq(CraftEntity::getIsTemplate, Constants.FALSE)
//                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
//                .eq(StringUtils.isNotBlank(typeCode), CraftEntity::getType, typeCode);
//        List<CraftEntity> list = this.list(queryWrapper);
        MaterialEntitySelectDTO materialSelectDTO = new MaterialEntitySelectDTO();
        materialSelectDTO.setCodeList(Collections.singletonList(materialCode));
        Page<CraftEntity> page = this.getList(CraftSelectDTO.builder()
                .state(String.valueOf(CraftStateEnum.RELEASED.getCode()))
                .type(typeCode)
                .materialFields(materialSelectDTO)
                .build());
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            return page.getRecords();
        }
        return getDefaultCraftListByMaterialCode(materialCode);
    }

    @Override
    public List<CraftEntity> listByCode(String materialCode, String businessType) {
        if (!StringUtils.isEmpty(materialCode)) {
            return getListByMaterialCode(materialCode, businessType);
        }
        return lambdaQuery().eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode()).list();
    }

    @Override
    public List<CraftEntity> listByCode2(String materialCode, Boolean isTemplate) {
        return lambdaQuery()
                .eq(StringUtils.isNotEmpty(materialCode), CraftEntity::getMaterialCode, materialCode)
                .eq(isTemplate != null, CraftEntity::getIsTemplate, isTemplate)
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .list();
    }

    /**
     * 只有物料code, 填充物料信息
     */
    @Override
    public void setMaterialInfo(List<CraftEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        Map<String, MaterialEntity> codeMaterialMap = new HashMap<>();
        Map<String, List<String>> craftTempMap = new HashMap<>();
        // 查询物料信息
        Set<String> craftMaterialCodes = records.stream().map(CraftEntity::getMaterialCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(craftMaterialCodes)) {
            List<MaterialEntity> materials = materialService.getMaterialsByCodes(craftMaterialCodes);
            codeMaterialMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        }
        // 查询工艺模板关联的物料列表
        Set<String> craftTempCodes = records.stream().map(CraftEntity::getCraftCode).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(craftTempCodes)) {
            craftTempMap = craftMaterialRelationService.lambdaQuery().in(CraftMaterialRelationEntity::getCraftCode, craftTempCodes)
                    .list().stream().collect(Collectors.toMap(CraftMaterialRelationEntity::getCraftCode,
                            o -> new ArrayList<>(Collections.singletonList(o.getMaterialCode())), (v1, v2) -> {
                                v1.addAll(v2);
                                return v1;
                            }));
        }
        for (CraftEntity record : records) {
            MaterialEntity tempMaterial = codeMaterialMap.getOrDefault(record.getMaterialCode(), new MaterialEntity());
            record.setMaterialId(tempMaterial.getId());
            record.setMaterialCode(tempMaterial.getCode());
            record.setMaterialFields(tempMaterial);
            record.setCraftTempMaterialCodes(craftTempMap.getOrDefault(record.getCraftCode(), Collections.emptyList()));
        }
    }

    /**
     * 获取中文名称
     */
    @Override
    public void showName(List<CraftEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = sysUserService.getSignatureUrlMap(null);
        for (CraftEntity entity : list) {
            // 获取状态名称
            entity.setStateName(CraftStateEnum.getNameByCode(entity.getState()));
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            // 获取人名
            entity.setApproverName(nickNames.getOrDefault(entity.getApprover(), entity.getApprover()));
            entity.setActualApproverName(nickNames.getOrDefault(entity.getActualApprover(), entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setCreateByNickname(nickNames.getOrDefault(entity.getCreateBy(), entity.getCreateBy()));
            entity.setUpdateByNickname(nickNames.getOrDefault(entity.getUpdateBy(), entity.getUpdateBy()));
            entity.setEditorName(nickNames.getOrDefault(entity.getEditor(), entity.getEditor()));
            entity.setTypeName(CraftTypeEnum.getNameByCode(entity.getType()));
            // 工艺参数
            Long count = processParameterConfigService.lambdaQuery().eq(ProcessParameterConfigEntity::getCraftId, entity.getCraftId()).count();
            entity.setHaveProcessParameter(count > 0);
            // 工序物料
            String procedureMaterialNames = procedureMaterialService.lambdaQuery().eq(ProcedureMaterialEntity::getCraftId, entity.getCraftId())
                    .list().stream()
                    .map(ProcedureMaterialEntity::getMaterialName)
                    .collect(Collectors.joining(Constants.SEP));
            entity.setProcedureMaterialNames(procedureMaterialNames);
            entity.setProductionStateName(ProductionStateEnum.getNameByCode(entity.getProductionState()));
        }
    }

    /**
     * 复制工艺配置
     *
     * @param craftCopyDTO
     * @param name
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer copyCraft(CraftCopyDTO craftCopyDTO, String name) {
        Integer oldCraftId = craftCopyDTO.getId();
        //获取原工艺所有数据
        CraftEntity entity = this.getById(oldCraftId);
        // 工艺复制编码生成逻辑调整
        Map<String, String> numberMap = new HashMap<>();
        Map<String, String> relatedMap = new HashMap<>();
        numberMap.put("6", entity.getMaterialCode());
        relatedMap.put("materialCode", entity.getMaterialCode());

        if (Objects.nonNull(craftCopyDTO.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder()
                    .id(craftCopyDTO.getNumberRuleId())
                    .numberMap(numberMap)
                    .relatedMap(relatedMap);

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(craftCopyDTO.getCraftCode())) {
                Map<String, String> artificialMap = new HashMap<>(numberMap);
                artificialMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), craftCopyDTO.getCraftCode());
                ruleSeqBuilder.numberMap(artificialMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, CraftEntity::getCraftCode);
            craftCopyDTO.setCraftCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(craftCopyDTO.getCraftCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            }
            // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
            // 重复检查可能需要根据业务需求添加
        }
        repeatJudge(craftCopyDTO, entity.getIsTemplate());
        //通话工艺id获取所有工序信息
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.getProcedureList(oldCraftId);
        List<CraftProcedureEntity> oldLists = new ArrayList<>();
        //通过工序id获取对应配置信息
        for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
            CraftProcedureEntity procedureConfig = craftProcedureService.getProcedureConfig(craftProcedureEntity.getId());
            if (procedureConfig != null) {
                oldLists.add(procedureConfig);
            }
        }
        //将原工艺表id设置为空，插入工艺表中
        if (StringUtils.isNotBlank(craftCopyDTO.getCraftName())) {
            entity.setName(craftCopyDTO.getCraftName());
        }
        entity.setCraftId(null);
        entity.setCraftCode(craftCopyDTO.getCraftCode());
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        entity.setCreateBy(name);
        entity.setUpdateBy(name);
        // 内部复制（会复制所有的）
        boolean innerCopy = craftCopyDTO.getInnerCopy();
        // 内部复制不记录
        entity.setInnerOperate(innerCopy);
        // 非内部全复制
        if (!innerCopy) {
            // 编码(名称)与原始值要一致
            entity.setOriginId(null);
            // 编码是传入的
            entity.setOriginCode(entity.getCraftCode());
            // 名称是选填的
            if (StringUtils.isNotBlank(craftCopyDTO.getCraftName())) {
                // 填了原始值用传入的
                entity.setOriginName(craftCopyDTO.getCraftName());
            } else {
                // 不填用原始的
                entity.setName(entity.getOriginName());
            }
            //复制默认复制为创建态
            entity.setState(CraftStateEnum.CREATE.getCode());
        }
        // 版本复制：有传用传的，没有用传编码规则生成，生成不了用复制来的
        if (StringUtils.isNotBlank(craftCopyDTO.getCraftVersion())) {
            entity.setCraftVersion(craftCopyDTO.getCraftVersion());
        } else {
            try {
                entity.setCraftVersion(generateVersion(entity.getOriginCode()));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        // 工艺 复制为 工艺模板
        if (Boolean.TRUE.equals(craftCopyDTO.getToTemplate())) {
            entity.setMaterialId(null);
            entity.setMaterialCode(null);
            entity.setIsTemplate(true);
        }
        // 工艺模板下推生成工艺
        if (craftCopyDTO.getIsPushDown() != null && craftCopyDTO.getIsPushDown()) {
            entity.setParentTemplateId(oldCraftId);
            entity.setIsTemplate(Constants.FALSE);
        }
        this.saveEntity(entity);
        this.initOriginInfo(entity);
        Integer newCraftId = entity.getCraftId();

        //处理工艺工序表信息,先将工序主信息存储再处理上下级节点
        Map<Integer, Integer> newIdMap = new HashMap<>(16);
        for (CraftProcedureEntity oldEntity : craftProcedureEntities) {
            CraftProcedureEntity newEntity = JacksonUtil.convertObject(oldEntity, CraftProcedureEntity.class);
            newEntity.setId(null);
            newEntity.setCraftId(newCraftId);
            newEntity.setCreateTime(new Date());
            newEntity.setSupProcedureId(null);
            newEntity.setNextProcedureId(null);
            newEntity.setNextProcedureName(null);
            newEntity.setInnerOperate(true);
            craftProcedureService.saveEntity(newEntity, false);
        }
        for (CraftProcedureEntity oldEntity : craftProcedureEntities) {
            CraftProcedureEntity newEntity = craftProcedureService.copyCraftProcedure(newCraftId, oldEntity);
            newIdMap.put(oldEntity.getId(), newEntity.getId());
        }
        // 获取工序配置业务配置，选择性复制数据
        FullPathCodeDTO dto = FullPathCodeDTO.builder().fullPathCode(ConfigConstant.CRAFT_COPY_CONF).build();
        CraftCopyConfDTO configDTO = businessConfigService.getValueDto(dto, CraftCopyConfDTO.class);
        if (!configDTO.getEnable() && !innerCopy) {
            return newCraftId;
        }
        List<String> needCopyModule = CollectionUtils.isEmpty(configDTO.getNeedCopyModule()) ? new ArrayList<>() : configDTO.getNeedCopyModule();
        //处理工序配置相关表
        for (CraftProcedureEntity craftProcedureEntity : oldLists) {
            Integer newCraftProcedureId = newIdMap.get(craftProcedureEntity.getId());
            // 工序物料
            List<ProcedureMaterialEntity> materialList = craftProcedureEntity.getProcedureMaterialList();
            if (!CollectionUtils.isEmpty(materialList) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_MATERIAL.getCode()))) {
                for (ProcedureMaterialEntity procedureMaterialEntity : materialList) {
                    procedureMaterialEntity.setProcedureId(newCraftProcedureId);
                    procedureMaterialEntity.setCraftId(newCraftId);
                    procedureMaterialEntity.setId(null);
                }
                procedureMaterialService.saveBatch(materialList);
            }
            // 工序用料
            List<ProcedureMaterialUsedEntity> materialUsedList = craftProcedureEntity.getProcedureMaterialUsedList();
            if (!CollectionUtils.isEmpty(materialUsedList) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_MATERIAL_USED.getCode()))) {
                for (ProcedureMaterialUsedEntity procedureMaterialUsedEntity : materialUsedList) {
                    procedureMaterialUsedEntity.setProcedureId(newCraftProcedureId);
                    procedureMaterialUsedEntity.setCraftId(newCraftId);
                    procedureMaterialUsedEntity.setId(null);
                }
                procedureMaterialUsedService.saveBatch(materialUsedList);
            }
            // 工序设备包含工序工时
            List<ProcedureDeviceTypeEntity> deviceTypeList = craftProcedureEntity.getDeviceTypeList();
            if (!CollectionUtils.isEmpty(deviceTypeList) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_DEVICE.getCode()))) {
                for (ProcedureDeviceTypeEntity procedureDeviceTypeEntity : deviceTypeList) {
                    procedureDeviceTypeEntity.setProcedureId(newCraftProcedureId);
                    procedureDeviceTypeEntity.setCraftId(newCraftId);
                    procedureDeviceTypeEntity.setId(null);
                }
                procedureDeviceTypeService.saveBatch(deviceTypeList);
            }
            // 工序工时
            List<ProcedureRelationWorkHoursEntity> procedureRelationWorkHoursEntities = craftProcedureEntity.getProcedureWorkHoursList();
            if (!CollectionUtils.isEmpty(procedureRelationWorkHoursEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_WORK_HOUR.getCode()))) {
                for (ProcedureRelationWorkHoursEntity procedureRelationWorkHoursEntity : procedureRelationWorkHoursEntities) {
                    procedureRelationWorkHoursEntity.setProcedureId(newCraftProcedureId);
                    procedureRelationWorkHoursEntity.setCraftId(newCraftId);
                    procedureRelationWorkHoursEntity.setId(null);
                }
                procedureRelationWorkHoursService.saveBatch(procedureRelationWorkHoursEntities);
            }
            // 工序设备指标参考表
            List<ProcedureDeviceTargetReferenceEntity> procedureDeviceTargetReferenceEntities = craftProcedureEntity.getProcedureDeviceTargetReferenceEntities();
            if (!CollectionUtils.isEmpty(procedureDeviceTargetReferenceEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_DEVICE.getCode()))) {
                for (ProcedureDeviceTargetReferenceEntity procedureDeviceTypeEntity : procedureDeviceTargetReferenceEntities) {
                    procedureDeviceTypeEntity.setProcedureId(newCraftProcedureId);
                    procedureDeviceTypeEntity.setCraftId(newCraftId);
                    procedureDeviceTypeEntity.setId(null);
                }
                procedureDeviceTargetReferenceService.saveBatch(procedureDeviceTargetReferenceEntities);
            }
            // 工序附件
            List<ProcedureFileEntity> fileList = craftProcedureEntity.getFileList();
            if (!CollectionUtils.isEmpty(fileList) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_FILE.getCode()))) {
                for (ProcedureFileEntity procedureFileEntity : fileList) {
                    procedureFileEntity.setProcedureId(newCraftProcedureId);
                    procedureFileEntity.setCraftId(newCraftId);
                    procedureFileEntity.setId(null);
                }
                procedureFileService.saveBatch(fileList);
            }
            // 工序检验项
            List<ProcedureInspectionConfigEntity> procedureInspectionConfigEntityList = craftProcedureEntity.getProcedureInspectionConfigEntityList();
            if (!CollectionUtils.isEmpty(procedureInspectionConfigEntityList) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_INSPECT.getCode()))) {
                for (ProcedureInspectionConfigEntity procedureInspectionConfigEntity : procedureInspectionConfigEntityList) {
                    procedureInspectionConfigEntity.setCraftProcedureId(newCraftProcedureId);
                    procedureInspectionConfigEntity.setCraftId(newCraftId);
                    procedureInspectionConfigEntity.setId(null);
                }
                procedureInspectionConfigService.saveBatch(procedureInspectionConfigEntityList);
            }
            // 工艺参数
            List<ProcessParameterConfigEntity> procedureParameterConfigEntities = craftProcedureEntity.getProcedureParameterConfigEntities();
            if (!CollectionUtils.isEmpty(procedureParameterConfigEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_PARAMETER.getCode()))) {
                for (ProcessParameterConfigEntity parameterConfigEntity : procedureParameterConfigEntities) {
                    parameterConfigEntity.setCraftProcedureId(newCraftProcedureId);
                    parameterConfigEntity.setCraftId(newCraftId);
                    parameterConfigEntity.setId(null);
                }
                processParameterConfigService.saveBatch(procedureParameterConfigEntities);
            }
            // 工序检验方案
            List<CraftProcedureInspectControllerEntity> procedureInspectControllerEntities = craftProcedureEntity.getProcedureInspectControllerEntities();
            if (!CollectionUtils.isEmpty(procedureInspectControllerEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_INSPECT_SCHEME.getCode()))) {
                // 保存工艺工序时，已经保存了默认的工序检验方案配置
                Map<Integer, CraftProcedureInspectControllerEntity> map = procedureInspectControllerService.lambdaQuery()
                        .eq(CraftProcedureInspectControllerEntity::getCraftProcedureId, newCraftProcedureId)
                        .list().stream()
                        .collect(Collectors.toMap(CraftProcedureInspectControllerEntity::getInspectTypeCode, o -> o));

                for (CraftProcedureInspectControllerEntity inspectControllerEntity : procedureInspectControllerEntities) {
                    inspectControllerEntity.setCraftProcedureId(newCraftProcedureId);
                    inspectControllerEntity.setCraftId(newCraftId);
                    inspectControllerEntity.setId(map.get(inspectControllerEntity.getInspectTypeCode()).getId());
                }
                procedureInspectControllerService.updateBatchById(procedureInspectControllerEntities);
            }

            // 工序工装
            List<ProcedureProcessAssemblyEntity> procedureProcessAssemblyEntities = craftProcedureEntity.getProcedureProcessAssemblyEntities();
            if (!CollectionUtils.isEmpty(procedureProcessAssemblyEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_ASSEMBLE.getCode()))) {
                for (ProcedureProcessAssemblyEntity procedureProcessAssemblyEntity : procedureProcessAssemblyEntities) {
                    procedureProcessAssemblyEntity.setProcedureId(newCraftProcedureId);
                    procedureProcessAssemblyEntity.setCraftId(newCraftId);
                    procedureProcessAssemblyEntity.setId(null);
                }
                processAssemblyService.saveBatch(procedureProcessAssemblyEntities);
            }
            // 工序人力
            List<ProcedurePostEntity> procedurePostEntities = craftProcedureEntity.getProcedurePostEntities();
            if (!CollectionUtils.isEmpty(procedurePostEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_POST.getCode()))) {
                for (ProcedurePostEntity procedureInspectionConfigEntity : procedurePostEntities) {
                    procedureInspectionConfigEntity.setProcedureId(newCraftProcedureId);
                    procedureInspectionConfigEntity.setCraftId(newCraftId);
                    procedureInspectionConfigEntity.setId(null);
                }
                procedurePostService.saveBatch(procedurePostEntities);
            }
            // 工序质检
            List<ProcedureDefectSchemeEntity> procedureDefectSchemeEntities = craftProcedureEntity.getProcedureDefectSchemeEntities();
            if (!CollectionUtils.isEmpty(procedureDefectSchemeEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_DEFECT.getCode()))) {
                for (ProcedureDefectSchemeEntity procedureInspectionConfigEntity : procedureDefectSchemeEntities) {
                    procedureInspectionConfigEntity.setProcedureId(newCraftProcedureId);
                    procedureInspectionConfigEntity.setCraftId(newCraftId);
                    procedureInspectionConfigEntity.setId(null);
                }
                procedureDefectSchemeService.saveBatch(procedureDefectSchemeEntities);
            }
            // 工序维修
            List<ProcedureMaintainSchemeEntity> procedureMaintainSchemeEntities = craftProcedureEntity.getProcedureMaintainSchemeEntity();
            if (!CollectionUtils.isEmpty(procedureMaintainSchemeEntities) && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_MAINTAIN.getCode()))) {
                for (ProcedureMaintainSchemeEntity procedureMaintainScheme : procedureMaintainSchemeEntities) {
                    procedureMaintainScheme.setProcedureId(newCraftProcedureId);
                    procedureMaintainScheme.setCraftId(newCraftId);
                    procedureMaintainScheme.setId(null);
                }
                procedureMaintainSchemeService.saveBatch(procedureMaintainSchemeEntities);
            }
            // 工序控制配置表
            ProcedureControllerConfigEntity configEntity = craftProcedureEntity.getProcedureControllerConfigEntity();
            if (configEntity != null && (innerCopy || needCopyModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_CONTROLLER.getCode()))) {
                // 保存工艺工序时，已经保存了默认的工序控制配置
                Integer configId = procedureControllerConfigService.lambdaQuery().select(ProcedureControllerConfigEntity::getId)
                        .eq(ProcedureControllerConfigEntity::getCraftProcedureId, newCraftProcedureId).one().getId();
                configEntity.setCraftProcedureId(newCraftProcedureId);
                configEntity.setId(configId);
                procedureControllerConfigService.updateById(configEntity);
            }
        }

        return newCraftId;
    }

    /**
     * 工艺编号重复校验
     */
    private void repeatJudge(CraftCopyDTO craftCopyDTO, Boolean isTemplate) {
        LambdaQueryWrapper<CraftEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CraftEntity::getCraftCode, craftCopyDTO.getCraftCode());
        queryWrapper.eq(CraftEntity::getIsTemplate, isTemplate);
        if (count(queryWrapper) > 0) {
            if (!isTemplate) {
                throw new ResponseException(RespCodeEnum.CRAFT_FAIL2SAME_CODE);
            } else {
                // 工艺模板
                throw new ResponseException(RespCodeEnum.TEMPLATE_CODE_DUPLICATE);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CraftEntity copyCraftForOpenApi(CraftCopyOpenDTO craftCopyOpenDTO) {
        CraftEntity one = this.lambdaQuery()
                .eq(CraftEntity::getCraftCode, craftCopyOpenDTO.getCode())
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .one();
        if (one == null) {
            throw new ResponseException(RespCodeEnum.CRAFT_CODE_NOT_FOUNT);
        }
        CraftCopyDTO build = CraftCopyDTO.builder().id(one.getCraftId()).
                craftCode(craftCopyOpenDTO.getNewCode()).build();
        Integer newCraftId = copyCraft(build, null);
        return this.getById(newCraftId);
    }

    /**
     * 当物料无生效的工艺，又启用且有默认工艺时，取默认工艺
     *
     * @param types
     * @return
     */
    @Override
    public Map<Integer, List<CraftEntity>> listDefaultCraftByType(Collection<Integer> types) {
        Map<Integer, List<CraftEntity>> map = new HashMap<>();
        // 获取全局配置
//        FullPathCodeDTO dto = FullPathCodeDTO.builder()
//                .fullPathCode(ConfigConstant.DEFAULT_CRAFT).build();
//        ShowConfigDTO showConfig = businessConfigService.getValueDto(dto, ShowConfigDTO.class);
//        if (!showConfig.getEnable()) {
//            return map;
//        }
        // 获取物料类型配置
        List<DictEntity> dictEntities = dictService.listByIds(types);
        for (DictEntity dictEntity : dictEntities) {
            // 有启用且有默认工艺时
            if (Constants.TRUE_STR.equals(dictEntity.getUnit()) && StringUtils.isNotBlank(dictEntity.getValue())) {
                CraftEntity craftEntity = this.getById(Integer.valueOf(dictEntity.getValue()));
                if (craftEntity != null) {
                    map.put(dictEntity.getId(), Stream.of(craftEntity).collect(Collectors.toList()));
                }
            }
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username) {
        List<CraftEntity> list = this.lambdaQuery().in(CraftEntity::getCraftId, batchApprovalDTO.getIds()).list();
        // 改状态时，要求状态都是一样的才能改
        long stateCount = list.stream().map(CraftEntity::getState).distinct().count();
        if (stateCount > 1) {
            throw new ResponseException(RespCodeEnum.MUST_BE_IN_THE_SAME_STATE_TO_MODIFY);
        }
        Integer integer = list.stream().map(CraftEntity::getState).distinct().collect(Collectors.toList()).get(0);
        if (Objects.equals(integer, batchApprovalDTO.getState())) {
            return true;
        }
        //开启审批后不可直接将创建状态改为生效
        Boolean responseObject = approveConfigService.getConfigByCode(ApproveModuleEnum.CRAFT.getCode());
        if (CraftStateEnum.CREATE.getCode() == integer && responseObject) {
            throw new ResponseException(RespCodeEnum.APPROVE_IS_USER_UPDATE_STATE_IS_EFFECT);
        }
        // 前端已做限制
//        if (integer > batchApprovalDTO.getState()) {
//            throw new ResponseException(RespCodeEnum.UPDATE_STATE_NOT_CROSS_LEVEL);
//        }
        // 生效的时候,要自动设置将最后一道工序
        if (CraftStateEnum.RELEASED.getCode() == batchApprovalDTO.getState()) {
            // 收集所有没有工序的工艺
            List<String> invalidCraftNames = new ArrayList<>();

            // 批量查询所有工艺信息，避免在循环中频繁查库
            Map<Integer, CraftEntity> craftMap = this.listByIds(batchApprovalDTO.getIds())
                    .stream()
                    .collect(Collectors.toMap(CraftEntity::getCraftId, Function.identity()));

            // 校验每个工艺是否都有工序
            for (Integer craftId : batchApprovalDTO.getIds()) {
                List<CraftProcedureEntity> craftRouteTree = craftProcedureService.getCraftTree(craftId);
                if (CollectionUtils.isEmpty(craftRouteTree)) {
                    // 获取工艺信息用于错误提示
                    CraftEntity craft = craftMap.get(craftId);
                    String craftName = craft != null ? craft.getName() : "ID:" + craftId;
                    invalidCraftNames.add(craftName);
                }
            }

            // 如果有无效工艺，统一抛出异常
            if (!invalidCraftNames.isEmpty()) {
                String invalidCraftsStr = String.join("、", invalidCraftNames);
                throw new ResponseException(RespCodeEnum.PROCEDURE_NOT_EXIST_IN_PROCEDURE_DEFINE.fmtDes(invalidCraftsStr));
            }

            craftProcedureService.lambdaUpdate().set(CraftProcedureEntity::getIsLastProcedure, Constant.YES)
                    .in(CraftProcedureEntity::getCraftId, batchApprovalDTO.getIds())
                    // 下级工序为空即认为是最后一道
                    .isNull(CraftProcedureEntity::getNextProcedureId)
                    .update();
        }
        List<CraftEntity> crafts = this.listByIds(batchApprovalDTO.getIds());
        for (CraftEntity craft : crafts) {
            versionChangeRecordService.changeVersion(VersionChangeDTO.builder()
                    .relateType(VersionModelIdEnum.CRAFT)
                    .description("工艺 - 更新(批量状态)")
                    .relateId(craft.getCraftId())
                    .versionCurrent(craft.getCraftVersion())
                    .build()
            );
        }

        boolean update = this.lambdaUpdate().in(CraftEntity::getCraftId, batchApprovalDTO.getIds())
                .set(CraftEntity::getState, batchApprovalDTO.getState())
                .set(CraftEntity::getUpdateTime, new Date())
                .set(CraftEntity::getUpdateBy, username)
                .set(Objects.equals(CraftStateEnum.RELEASED.getCode(), integer), CraftEntity::getReleaseTime, new Date())
                .update();
        this.refreshReleasedCraft(crafts.stream().map(CraftEntity::getCraftId).collect(Collectors.toList()));
        return update;
    }

    @Override
    public List<SimpleCraftExportDTO> convertToSimpleCraftExportDTO(List<CraftEntity> records) {
        List<SimpleCraftExportDTO> exportEntities = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return exportEntities;
        }
        for (CraftEntity craftEntity : records) {
            exportEntities.add(SimpleCraftExportDTO.builder()
                    .craftCode(craftEntity.getCraftCode())
                    .craftName(craftEntity.getName())
                    .craftVersion(craftEntity.getCraftVersion())
                    .craftDesc(craftEntity.getCraftDesc())
                    .materialCode(craftEntity.getMaterialCode())
                    .materialName(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getName() : null)
                    .materialDrawingNumber(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getDrawingNumber() : null)
                    .materialStandard(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getStandard() : null)
                    .materialRawMaterial(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getRawMaterial() : null)
                    .stateName(craftEntity.getStateName())
                    .productionStateName(craftEntity.getProductionStateName())
                    .createTime(craftEntity.getCreateTime())
                    .updateTime(craftEntity.getUpdateTime())
                    .createByNickname(craftEntity.getCreateByNickname())
                    .updateByNickname(craftEntity.getUpdateByNickname())
                    .approverName(craftEntity.getApproverName())
                    .editorName(craftEntity.getEditorName())
                    .approvalStatusName(craftEntity.getApprovalStatusName())
                    .build());
        }
        return exportEntities;
    }

    @Override
    public List<SimpleCraftExportV2DTO> convertToSimpleCraftExportV2DTO(List<CraftEntity> records) {
        List<SimpleCraftExportV2DTO> exportEntities = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return exportEntities;
        }
        for (CraftEntity craftEntity : records) {
            exportEntities.add(SimpleCraftExportV2DTO.builder()
                    .originCode(craftEntity.getOriginCode())
                    .name(craftEntity.getName())
                    .craftVersion(craftEntity.getCraftVersion())
                    .craftDesc(craftEntity.getCraftDesc())
                    .materialCode(craftEntity.getMaterialCode())
                    .materialName(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getName() : null)
                    .materialDrawingNumber(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getDrawingNumber() : null)
                    .materialStandard(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getStandard() : null)
                    .materialRawMaterial(Objects.nonNull(craftEntity.getMaterialFields()) ? craftEntity.getMaterialFields().getRawMaterial() : null)
                    .stateName(craftEntity.getStateName())
                    .productionStateName(craftEntity.getProductionStateName())
                    .createTime(craftEntity.getCreateTime())
                    .updateTime(craftEntity.getUpdateTime())
                    .createByNickname(craftEntity.getCreateByNickname())
                    //.updateByNickname(craftEntity.getUpdateByNickname())
                    //.approverName(craftEntity.getApproverName())
                    .editorName(craftEntity.getEditorName())
                    //.approvalStatusName(craftEntity.getApprovalStatusName())
                    .build());
        }
        return exportEntities;
    }

    @Override
    public void uploadSimpleListExportTemplate(Boolean isTemplate, MultipartFile file, String username) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        if (Objects.nonNull(isTemplate) && isTemplate) {
            modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.CRAFT_TEMP_SIMPLE_REPORT.getCode(), username);
        } else {
            modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.CRAFT_SIMPLE_REPORT.getCode(), username);
        }
    }

    @Override
    public Long simpleListExportTask(CraftSelectDTO selectDTO, String username) {
        DataExportParam<CraftSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setLimit(10000);
        if (Objects.nonNull(selectDTO.getIsTemplate()) && selectDTO.getIsTemplate()) {
            dataExportParam.setExportFileName(BusinessCodeEnum.CRAFT_TEMP_SIMPLE_RECORD.getCodeName());
            dataExportParam.setBusinessCode(BusinessCodeEnum.CRAFT_TEMP_SIMPLE_RECORD.name());
        } else {
            dataExportParam.setExportFileName(BusinessCodeEnum.CRAFT_SIMPLE_RECORD.getCodeName());
            dataExportParam.setBusinessCode(BusinessCodeEnum.CRAFT_SIMPLE_RECORD.name());
        }
        dataExportParam.setCreateUserCode(username);
        selectDTO.setTemplateSheetName("数据源");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(CraftSelectDTO.class.getName(), selectDTO);
        dataExportParam.setParameters(parameters);
        if (Objects.nonNull(selectDTO.getIsTemplate()) && selectDTO.getIsTemplate()) {
            return excelService.doExport(dataExportParam, CraftTempSimpleListExportHandler.class);
        }
        return excelService.doExport(dataExportParam, CraftSimpleListExportHandler.class);
    }

    @Override
    public IPage<ExcelTask> simpleTaskPage(Integer current, Integer size, Boolean isTemplate) {
        ExcelTask excelTask = new ExcelTask();
        if (Objects.nonNull(isTemplate) && isTemplate) {
            excelTask.setBusinessCode(BusinessCodeEnum.CRAFT_TEMP_SIMPLE_RECORD.name());
        } else {
            excelTask.setBusinessCode(BusinessCodeEnum.CRAFT_SIMPLE_RECORD.name());
        }
        return excelService.listPage(excelTask, current, size);
    }

    @Override
    public ExcelTask simpleListTaskById(Long taskId, Boolean isTemplate) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        if (Objects.nonNull(isTemplate) && isTemplate) {
            excelTask.setBusinessCode(BusinessCodeEnum.CRAFT_TEMP_SIMPLE_RECORD.name());
        } else {
            excelTask.setBusinessCode(BusinessCodeEnum.CRAFT_SIMPLE_RECORD.name());
        }
        IPage<ExcelTask> excelTaskIPage = excelService.listPage(excelTask, 1, 1);
        List<ExcelTask> records = excelTaskIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            throw new ResponseException("没有查询到对应的导出任务详情");
        }
        return records.get(0);
    }

    @Override
    public List<CraftProcedureExportDTO> listExportDTO(String craftIds, CraftSelectDTO selectDTO) {
        List<CraftEntity> crafts;
        // 两种导出：1.按筛选条件导出 2.选择框选择导出
        if (StringUtils.isNotBlank(craftIds)) {
            crafts = this.listByIds(Arrays.stream(craftIds.split(Constant.SEP)).collect(Collectors.toList()));
            // 获取中文名称
            showName(crafts);
        } else {
            selectDTO.setCurrent(1);
            selectDTO.setSize(Integer.MAX_VALUE);
            crafts = this.getList(selectDTO).getRecords();
        }
        return getCraftProcedureExport(crafts);
    }

    @Override
    public List<CraftProcedureExportDTO> getCraftProcedureExport(List<CraftEntity> crafts) {
        if (CollectionUtils.isEmpty(crafts)) {
            return Collections.emptyList();
        }
        List<CraftProcedureExportDTO> exports = new ArrayList<>();
        Map<String, String> materialCodeNameMap = materialService.lambdaQuery()
                .select(MaterialEntity::getCode, MaterialEntity::getName)
                .in(MaterialEntity::getCode, crafts.stream().map(CraftEntity::getMaterialCode).collect(Collectors.toList()))
                .list()
                .stream().collect(Collectors.toMap(MaterialEntity::getCode, MaterialEntity::getName));

        // 查询对应的工艺工序
        List<CraftProcedureEntity> craftProcedures = craftProcedureService.lambdaQuery()
                .in(CraftProcedureEntity::getCraftId, crafts.stream().map(CraftEntity::getCraftId).collect(Collectors.toList()))
                .list();
        if (CollectionUtils.isEmpty(craftProcedures)) {
            return exports;
        }

        craftProcedureService.showName(craftProcedures);

        Map<Integer, List<CraftProcedureEntity>> craftIdListMap = craftProcedures.stream().collect(Collectors.groupingBy(CraftProcedureEntity::getCraftId));
        Map<Integer, String> idProcedureCodeMap = procedureService.lambdaQuery()
                .select(ProcedureEntity::getProcedureId, ProcedureEntity::getProcedureCode)
                .in(ProcedureEntity::getProcedureId, craftProcedures.stream().map(CraftProcedureEntity::getProcedureId).collect(Collectors.toList()))
                .list()
                .stream()
                .collect(Collectors.toMap(ProcedureEntity::getProcedureId, ProcedureEntity::getProcedureCode));
        showName(crafts);
        for (CraftEntity craft : crafts) {
            List<CraftProcedureEntity> tempCraftProcedures = craftIdListMap.getOrDefault(craft.getCraftId(), new ArrayList<>());
            for (CraftProcedureEntity craftProcedure : tempCraftProcedures) {
                exports.add(CraftProcedureExportDTO.builder()
                        .craftProcedureId(craftProcedure.getId())
                        .craftId(craft.getCraftId())
                        .craftCode(craft.getCraftCode())
                        .originCode(craft.getOriginCode())
                        .craftName(craft.getName())
                        .version(craft.getCraftVersion())
                        .materialCode(craft.getMaterialCode())
                        .materialName(materialCodeNameMap.get(craft.getMaterialCode()))
                        .procedureCode(idProcedureCodeMap.get(craftProcedure.getProcedureId()))
                        .serialNumber(String.valueOf(craftProcedure.getId()))
                        .procedureName(craftProcedure.getProcedureName())
                        .procedureAlias(craftProcedure.getAlias())
                        .superSerialNumber(craftProcedure.getSupProcedureId())
                        .lineModelName(craftProcedure.getLineModelName())
                        .facModelName(craftProcedure.getFacType())
                        .workCenterNames(craftProcedure.getWorkCenterNames())
                        .procedureControllerCheckStr(craft.getProcedureControllerCheck() ? "是" : "否")
                        .isOutsourcingStr(OutsourcingProcedureEnum.getNameByCode(craftProcedure.getIsSubContractingOperation()))
                        .outsourcingSupplierNames(craftProcedure.getOutSourcingSupplier())
                        .isInspectionOperationStr(craftProcedure.getIsInspectionOperation() ? "是" : "否")
                        .isQualityProcessStr(craftProcedure.getIsQualityProcess() ? "是" : "否")
                        .isMaintenanceProcedureStr(craftProcedure.getIsMaintenanceProcedure() ? "是" : "否")
                        .stateName(craft.getStateName())
                        .productionStateName(craft.getProductionStateName())
                        .editorName(craft.getEditorName())
                        .createByNickname(craft.getCreateByNickname())
                        .updateByNickname(craft.getUpdateByNickname())
                        .createTime(craft.getCreateTime())
                        .updateTime(craft.getUpdateTime())
                        .typeName(craft.getTypeName())
                        .approvalStatusName(craft.getApprovalStatusName())
                        .approverName(sysUserService.getNicknameByUsername(craft.getApprover()))
                        .actualApproverName(sysUserService.getNicknameByUsername(craft.getActualApprover()))
                        .approvalTime(craft.getApprovalTime())
                        .build());
            }
        }
        return exports;
    }

    @Override
    public Page<ImpactAnalysisDTO> impactAnalysis(ImpactAnalysisSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();
        List<ImpactAnalysisDTO> list = new ArrayList<>();
        // 获取工艺关联的生产工单(生效、投产、挂起、完成)
        List<WorkOrderEntity> workOrderEntities = getRelatedWorkOrder(selectDTO.getCraftCode(), list, selectDTO);
        // 获取工艺关联的生产订单(生效)
        getRelatedProductOrder(list, workOrderEntities, selectDTO);
        // 查询工艺关联的作业工单（生效、投产、挂起、完成）
//        getRelatedOperationOrder(list, workOrderEntities, selectDTO);
        // 分页展示
        Page<ImpactAnalysisDTO> page = new Page<>(current, size, list.size());
        page.setRecords(PageUtil.startPage(list, current, size));
        return page;
    }

    @Override
    public void impactAnalysisExport(ImpactAnalysisSelectDTO selectDTO, HttpServletResponse response) throws IOException {
        // 获取导出的数据
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        List<ImpactAnalysisDTO> records = impactAnalysis(selectDTO).getRecords();
        if (CollectionUtils.isEmpty(records)) {
            EasyExcelUtil.export(response, TABLE_NAME, SHEET_NAME, new ArrayList<>(), ImpactAnalysisDTO.class);
            return;
        }
        // 导出
        EasyExcelUtil.export(response, TABLE_NAME, SHEET_NAME, records, ImpactAnalysisDTO.class);
    }

    /**
     * 获取工艺关联的生产工单(生效、投产、挂起、完成)
     */
    private List<WorkOrderEntity> getRelatedWorkOrder(String craftCode, List<ImpactAnalysisDTO> list, ImpactAnalysisSelectDTO selectDTO) {
        List<Integer> workOrderStates = Arrays.asList(WorkOrderStateEnum.RELEASED.getCode(), WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode(), WorkOrderStateEnum.FINISHED.getCode());
        // 通过工单工序关联查询工单
        CraftEntity craftEntity = getCraftEntityByCraftCode(craftCode);
        List<Integer> workOrderIds = workOrderProcedureRelationService.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getCraftId, craftEntity.getCraftId())
                .list().stream()
                .map(WorkOrderProcedureRelationEntity::getWorkOrderId).distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workOrderIds)) {
            return new ArrayList<>();
        }
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderId, workOrderIds)
                .in(WorkOrderEntity::getState, workOrderStates)
                .list();
        if (StringUtils.isNotBlank(selectDTO.getOrderType()) && !selectDTO.getOrderType().equals(OrderTypeEnum.WORK_ORDER.getTypeName())) {
            return workOrderEntities;
        }
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            List<WorkOrderProcedureRelationEntity> relationEntities = workOrderProcedureRelationService.getWorkOrderProcedureRelationEntities(workOrderEntity.getWorkOrderNumber());
            List<Integer> procedureIds = relationEntities.stream().map(WorkOrderProcedureRelationEntity::getProcedureId).collect(Collectors.toList());
            String procedureCodes = null;
            if (!CollectionUtils.isEmpty(procedureIds)) {
                procedureCodes = procedureService.lambdaQuery().in(ProcedureEntity::getProcedureId, procedureIds).list()
                        .stream().map(ProcedureEntity::getProcedureCode).collect(Collectors.joining(Constant.SEP));
            }
            String procedureNames = relationEntities.stream().map(WorkOrderProcedureRelationEntity::getProcedureName).collect(Collectors.joining(Constant.SEP));
            list.add(
                    ImpactAnalysisDTO.builder()
                            .orderCode(workOrderEntity.getWorkOrderNumber())
                            .orderStateName(WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()))
                            .orderType("生产工单")
                            .procedureCode(procedureCodes)
                            .procedureName(procedureNames)
                            .build()
            );
        }
        return workOrderEntities;
    }

    /**
     * 获取关联的生产订单(生效)
     */
    private void getRelatedProductOrder(List<ImpactAnalysisDTO> list, List<WorkOrderEntity> workOrderEntities, ImpactAnalysisSelectDTO selectDTO) {
        if (StringUtils.isNotBlank(selectDTO.getOrderType()) && !selectDTO.getOrderType().equals(OrderNumTypeEnum.PRODUCT_ORDER.getTypeName())) {
            return;
        }
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return;
        }
        List<Integer> workOrderIds = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
        List<Integer> productOrderIds = orderWorkOrderService.lambdaQuery()
                .in(OrderWorkOrderEntity::getWorkOrderId, workOrderIds)
                .eq(OrderWorkOrderEntity::getOrderType, OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode())
                .list()
                .stream().map(OrderWorkOrderEntity::getOrderId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(productOrderIds)) {
            return;
        }
        PageResult<ProductOrderEntity> pageResult = extProductOrderInterface.getPage(ProductOrderSelectOpenDTO.builder().productOrderIds(productOrderIds).build());
        if (CollectionUtils.isEmpty(pageResult.getRecords())) {
            return;
        }
        List<ProductOrderEntity> releasedProductOrders = pageResult.getRecords().stream().filter(o -> o.getState().equals(OrderStateEnum.RELEASED.getCode())).collect(Collectors.toList());
        for (ProductOrderEntity productOrderEntity : releasedProductOrders) {
            list.add(
                    ImpactAnalysisDTO.builder()
                            .orderCode(productOrderEntity.getProductOrderNumber())
                            .orderStateName(OrderStateEnum.getNameByCode(productOrderEntity.getState()))
                            .orderType("生产订单")
                            .build()
            );
        }
    }

    /**
     * 查询关联的作业工单（生效、投产、挂起、完成）
     */
    /*private void getRelatedOperationOrder(List<ImpactAnalysisDTO> list, List<WorkOrderEntity> workOrderEntities, ImpactAnalysisSelectDTO selectDTO) {
        if (StringUtils.isNotBlank(selectDTO.getOrderType()) && !selectDTO.getOrderType().equals(OrderTypeEnum.OPERATION_ORDER.getTypeName())) {
            return;
        }
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return;
        }
        List<Integer> operationOrderStates = Arrays.asList(OperationStateEnum.RELEASED.getCode(), OperationStateEnum.INVESTMENT.getCode(), OperationStateEnum.HANG_UP.getCode(), OperationStateEnum.FINISHED.getCode());
        List<String> workOrderNumbers = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        List<OperationOrderEntity> operationOrderEntities = JacksonUtil.getResponseArray(assignmentInterface.getOperationOrderList(workOrderNumbers), OperationOrderEntity.class);
        List<OperationOrderEntity> allowOperationOrders = operationOrderEntities.stream().filter(o -> operationOrderStates.contains(o.getState())).collect(Collectors.toList());
        for (OperationOrderEntity operationOrderEntity : allowOperationOrders) {
            list.add(
                    ImpactAnalysisDTO.builder()
                            .orderCode(operationOrderEntity.getOperationNumber())
                            .orderStateName(WorkOrderStateEnum.getNameByCode(operationOrderEntity.getState()))
                            .orderType("作业工单")
                            .build()
            );
        }
    }*/

    private static final String CRAFT_ID = "craft_id";
    private static final String CRAFT_CODE = "craft_code";
    private static final String CRAFT_PROCEDURE_ID = "craft_procedure_id";

    @Override
    public List<DataDelSchema> getCheckSchemas() {
        return Arrays.asList(
                DataDelSchema.builder().tableName("dfs_work_order").originColumnName(CRAFT_CODE).tableNickName("工单").build(),
                DataDelSchema.builder().tableName("dfs_work_order_procedure_relation").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("工单工艺工序").build(),
                DataDelSchema.builder().tableName("dfs_work_order_procedure_inspect_result").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("工单工序的检验项结果").build(),
                DataDelSchema.builder().tableName("dfs_bom").originColumnName(CRAFT_CODE).tableNickName("BOM").build(),
                DataDelSchema.builder().tableName("dfs_fac_abnormal_type").originColumnName(CRAFT_CODE).tableNickName("工位不良品类型").build(),
                DataDelSchema.builder().tableName("dfs_order_procedure_finish").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("订单工序完成数汇总").build(),
                DataDelSchema.builder().tableName("dfs_package_temp_relate_code").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("临时保存可以被包装码").build(),
                DataDelSchema.builder().tableName("dfs_procedure_inspect_record").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("工序检验记录").build(),
                DataDelSchema.builder().tableName("dfs_valuation_config").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("工资配置").build(),
                // ams
                DataDelSchema.builder().tableSchema("ams").tableName("ams_subcontract_order_detail").originColumnName(CRAFT_ID).tableNickName("委外订单关联物料").build(),
                DataDelSchema.builder().tableSchema("ams").tableName("ams_product_order_report_remark").originColumnName(CRAFT_PROCEDURE_ID).tableNickName("订单报工生产备注").build()
        );
    }

    private List<DataDelSchema> getDeleteSchemas() {
        return Arrays.asList(
                DataDelSchema.builder().tableName("dfs_craft").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_craft_procedure").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_file").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_controller_config").originColumnName(CRAFT_PROCEDURE_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_inspection_config").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_inspection_config_defect").originColumnName(CRAFT_PROCEDURE_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_inspection_controller_config").originColumnName(CRAFT_PROCEDURE_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_process_assembly").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_device_type").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_material").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_post").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_relation_work_hours").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_process_parameter_config").originColumnName(CRAFT_ID).build(),
                DataDelSchema.builder().tableName("dfs_procedure_device_target_reference").originColumnName(CRAFT_ID).tableNickName("工序设备指标参考值表").build(),
                DataDelSchema.builder().tableName("dfs_procedure_defect_scheme").originColumnName(CRAFT_ID).tableNickName("工序质检方案").build(),
                DataDelSchema.builder().tableName("dfs_procedure_maintain_scheme").originColumnName(CRAFT_ID).tableNickName("工序维修信息").build()
        );
    }

    @Override
    public String deleteCheck(Integer craftId) {
        CraftEntity craft = this.getById(craftId);
        // 赋予输入值
        List<DataDelSchema> dataDelSchemas = getCheckSchemas();
        preHandleData(craft, dataDelSchemas);
        // 关联数据校验
        commonDeleteHandler.doCheck(dataDelSchemas);
        return commonDeleteHandler.getRedisKey(dataDelSchemas);
    }

    @Override
    public void preHandleData(CraftEntity craft, List<DataDelSchema> dataDelSchemas) {
        List<CraftProcedureEntity> craftProcedures = craftProcedureService.listByCraftId(craft.getCraftId());
        List<Object> craftProcedureIds = craftProcedures.stream().map(CraftProcedureEntity::getId).collect(Collectors.toList());
        for (DataDelSchema schema : dataDelSchemas) {
            if (CRAFT_ID.equals(schema.getOriginColumnName())) {
                schema.setValues(Collections.singletonList(craft.getCraftId()));
            }
            if (CRAFT_CODE.equals(schema.getOriginColumnName())) {
                schema.setValues(Collections.singletonList(craft.getCraftCode()));
            }
            if (CRAFT_PROCEDURE_ID.equals(schema.getOriginColumnName())) {
                schema.setValues(craftProcedureIds);
            }
        }
    }


    @Override
    public Object deleteCheckProgress(String key) {
        return commonDeleteHandler.checkProgress(key);
    }

    @Override
    public CraftEntity detailPreview(Integer id) {
        CraftEntity craftEntity = this.getEntityById(id);
        List<CraftProcedureEntity> craftProcedureEntities = new ArrayList<>();
        //通话工艺id获取所有工序信息
        List<Integer> craftProcedureIds = craftProcedureService.lambdaQuery().select(CraftProcedureEntity::getId).eq(CraftProcedureEntity::getCraftId, id).list()
                .stream().map(CraftProcedureEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(craftProcedureIds)) {
            craftEntity.setCraftProcedureEntities(craftProcedureEntities);
            return craftEntity;
        }
        //通过工序id获取对应配置信息
        for (Integer craftProcedureId : craftProcedureIds) {
            CraftProcedureEntity procedureConfig = craftProcedureService.getProcedureConfig(craftProcedureId);
            if (procedureConfig != null) {
                craftProcedureEntities.add(procedureConfig);
            }
        }
        craftProcedureService.showName(craftProcedureEntities);
        // 路线排序
        craftProcedureEntities = craftProcedureService.sortCraftProceduresLine(craftProcedureEntities);
        craftEntity.setCraftProcedureEntities(craftProcedureEntities);
        return craftEntity;
    }

    @Override
    public Map<String, CraftEntity> getCodeMap(List<String> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return Maps.newHashMap();
        }
        return lambdaQuery().in(CraftEntity::getCraftCode, codes).list()
                .stream().collect(Collectors.toMap(CraftEntity::getCraftCode, Function.identity()));
    }

    @Override
    public BomEntity getProcedureMaterialByMaterialCode(String materialCode, Integer skuId, String productionState) {
        if (StringUtils.isBlank(materialCode)) {
            return null;
        }
        List<BomRawMaterialReturnDTO> list = bomService.getNextBomByCode(BomMaterialSelectDTO.builder()
                // 为空则默认为量产
                .productionState(StringUtils.isBlank(productionState) ? ProductionStateEnum.MASS_PRODUCTION.getCode() : productionState)
                .materialCode(materialCode)
                .skuId(skuId)
                .build());
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        List<BomRawMaterialEntity> bomRawMaterialEntities = JacksonUtil.convertArray(list, BomRawMaterialEntity.class);
        // 需要包含成品物料本身
        bomRawMaterialEntities.add(BomRawMaterialEntity.builder()
                .code(materialCode).skuId(skuId)
                .materialFields(materialService.getMaterialEntityByCode(materialCode))
                .build());
        return BomEntity.builder().bomRawMaterialEntities(bomRawMaterialEntities).build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void oneKeyDefault(ProcedureOneKeyDefaultDTO dto) {
        Integer craftProcedureId = dto.getCraftProcedureId();
        CraftProcedureEntity craftProcedure = craftProcedureService.getById(craftProcedureId);
        if (craftProcedure == null) {
            throw new ResponseException("工艺工序不存在");
        }
        ProcedureEntity procedure = procedureService.getById(craftProcedure.getProcedureId());
        if (procedure == null) {
            throw new ResponseException("工序不存在");
        }
        String procedureCode = procedure.getProcedureCode();
        Integer craftId = craftProcedure.getCraftId();

        FullPathCodeDTO configDto = FullPathCodeDTO.builder().fullPathCode(ConfigConstant.DEFAULT_PROCEDURE_CONFIG).build();
        DefaultProcedureConfigDTO configDTO = businessConfigService.getValueDto(configDto, DefaultProcedureConfigDTO.class);
        List<String> needExportModule = Optional.ofNullable(configDTO.getNeedExportModule()).orElse(Collections.emptyList());

        //  工序检验项目
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_INSPECT.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureInspect())) {
            procedureInspectionConfigService.addByProcedureDefaultConfig(
                    CraftProcedureDefaultConfigDTO
                            .builder()
                            .craftId(craftId)
                            .craftProcedureId(craftProcedureId)
                            .procedureId(procedure.getProcedureId())
                            .createBy(userAuthenService.getUsername())
                            .build()
            );
        }

        // 工艺参数
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_PARAMETER.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureParameter())) {
            processParameterConfigService.lambdaUpdate().eq(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureId).remove();
            List<ProcedureProcessParameterEntity> defParameterList = procedureProcessParameterService.lambdaQuery().eq(ProcedureProcessParameterEntity::getProcedureCode, procedureCode).list();
            List<ProcessParameterConfigEntity> parameterList = JacksonUtil.convertArray(defParameterList, ProcessParameterConfigEntity.class);
            parameterList.forEach(e -> {
                e.setId(null);
                e.setCraftId(craftId);
                e.setCraftProcedureId(craftProcedureId);
            });
            processParameterConfigService.saveBatch(parameterList);
        }

        // 用料
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_MATERIAL_USED.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureMaterialUsed())) {
            procedureMaterialUsedService.removeByCraftId(craftId);
            List<ProcedureDefMaterialUsedEntity> defMaterialUsedList = procedureDefMaterialUsedService.listByProcedure(procedureCode);
            List<ProcedureMaterialUsedEntity> materialUsedList = JacksonUtil.convertArray(defMaterialUsedList, ProcedureMaterialUsedEntity.class);
            materialUsedList.forEach(e -> {
                e.setId(null);
                e.setCraftId(craftId);
                e.setProcedureId(craftProcedureId);
            });
            procedureMaterialUsedService.saveBatch(materialUsedList);
        }

        // 设备
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_DEVICE.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureDevice())) {
            procedureDeviceTypeService.lambdaUpdate().eq(ProcedureDeviceTypeEntity::getProcedureId, craftProcedureId).remove();
            List<ProcedureDefDeviceTypeEntity> defDeviceTypeList = procedureDefDeviceTypeService.listByProcedure(procedureCode);
            List<ProcedureDeviceTypeEntity> deviceTypeList = JacksonUtil.convertArray(defDeviceTypeList, ProcedureDeviceTypeEntity.class);
            deviceTypeList.forEach(e -> {
                e.setId(null);
                e.setCraftId(craftId);
                e.setProcedureId(craftProcedureId);
            });
            procedureDeviceTypeService.saveBatch(deviceTypeList);
        }

        // 工时
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_WORK_HOUR.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureWorkHour())) {
            procedureRelationWorkHoursService.lambdaUpdate().eq(ProcedureRelationWorkHoursEntity::getProcedureId, craftProcedureId).remove();
            ProcedureDefRelationWorkHoursEntity defRelationWorkHours = procedureDefRelationWorkHoursService.oneByProcedure(procedureCode);
            if (defRelationWorkHours != null) {
                ProcedureRelationWorkHoursEntity relationWorkHours = JacksonUtil.convertObject(defRelationWorkHours, ProcedureRelationWorkHoursEntity.class);
                relationWorkHours.setId(null);
                relationWorkHours.setCraftId(craftId);
                relationWorkHours.setProcedureId(craftProcedureId);
                // 通过业务配置对新增的工序添加该工序工时的默认值
                FullPathCodeDTO craftDefaultDto = FullPathCodeDTO.builder()
                        .fullPathCode(ConfigConstant.CRAFT_DEFAULT_CONF).build();
                CraftDefaultConfigDTO config = businessConfigService.getValueDto(craftDefaultDto, CraftDefaultConfigDTO.class);
                relationWorkHours.setDefaultTimeUnit(config.getCraftWorkHourDefaultTimeUnitDefault());
                relationWorkHours.setPreparationTimeUnit(config.getCraftWorkHourPreparationTimeUnitDefault());
                relationWorkHours.setProcessingHoursUnit(config.getCraftWorkHourProcessingHoursUnitDefault());
                procedureRelationWorkHoursService.save(relationWorkHours);
            }
        }

        // 附件
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_FILE.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureFile())) {
            procedureFileService.lambdaUpdate().eq(ProcedureFileEntity::getProcedureId, craftProcedureId).remove();
            List<ProcedureDefFileEntity> defFileList = procedureDefFileService.listByProcedure(procedureCode);
            List<ProcedureFileEntity> fileList = JacksonUtil.convertArray(defFileList, ProcedureFileEntity.class);
            fileList.forEach(e -> {
                e.setId(null);
                e.setCraftId(craftId);
                e.setProcedureId(craftProcedureId);
            });
            procedureFileService.saveBatch(fileList);
        }

        // 检验方案 -- 有默认值
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_INSPECT_SCHEME.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureInspectScheme())) {
            List<CraftProcedureInspectControllerEntity> inspectControllerList = procedureInspectControllerService.lambdaQuery().eq(CraftProcedureInspectControllerEntity::getCraftProcedureId, craftProcedureId).list();
            List<ProcedureDefInspectControllerEntity> defInspectControllerList = procedureDefInspectControllerService.listByProcedure(procedureCode);
            Map<Integer, ProcedureDefInspectControllerEntity> defInspectControllerMap = defInspectControllerList.stream().collect(Collectors.toMap(ProcedureDefInspectControllerEntity::getInspectTypeCode, Function.identity(), (v1, v2) -> v1));
            inspectControllerList.forEach(e -> {
                ProcedureDefInspectControllerEntity defInspectController = defInspectControllerMap.get(e.getInspectTypeCode());
                if (defInspectController != null) {
                    e.setInspectSchemeName(defInspectController.getInspectSchemeName());
                    e.setInspectMethodCode(defInspectController.getInspectMethodCode());
                    e.setInspectTriggerConditionCode(defInspectController.getInspectTriggerConditionCode());
                }
            });
            procedureInspectControllerService.updateBatchById(inspectControllerList);
        }

        // 控制 -- 有默认值
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_CONTROLLER.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureController())) {
            ProcedureControllerConfigEntity oldControllerConfig = procedureControllerConfigService.lambdaQuery().eq(ProcedureControllerConfigEntity::getCraftProcedureId, craftProcedureId).last("limit 1").one();
            ProcedureDefControllerConfigEntity defControllerConfig = procedureDefControllerConfigService.oneByProcedure(procedureCode);
            if (oldControllerConfig != null && defControllerConfig != null) {
                ProcedureControllerConfigEntity controllerConfig = JacksonUtil.convertObject(defControllerConfig, ProcedureControllerConfigEntity.class);
                controllerConfig.setId(oldControllerConfig.getId());
                controllerConfig.setCraftProcedureId(craftProcedureId);
                procedureControllerConfigService.updateById(controllerConfig);
            }
        }

        // 工序工装
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_ASSEMBLE.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureAssemble())) {
            procedureProcessAssemblyService.lambdaUpdate().eq(ProcedureProcessAssemblyEntity::getProcedureId, craftProcedureId).remove();
            List<ProcedureDefProcessAssemblyEntity> defProcessAssemblyList = procedureDefProcessAssemblyService.listByProcedure(procedureCode);
            List<ProcedureProcessAssemblyEntity> processAssemblyList = JacksonUtil.convertArray(defProcessAssemblyList, ProcedureProcessAssemblyEntity.class);
            processAssemblyList.forEach(e -> {
                e.setId(null);
                e.setCraftId(craftId);
                e.setProcedureId(craftProcedureId);
            });
            procedureProcessAssemblyService.saveBatch(processAssemblyList);
        }

        // 质检
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_DEFECT.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureDefect())) {
            procedureDefectSchemeService.lambdaUpdate().eq(ProcedureDefectSchemeEntity::getProcedureId, craftProcedureId).remove();
            ProcedureDefDefectSchemeEntity defDefectScheme = procedureDefDefectSchemeService.oneByProcedure(procedureCode);
            if (defDefectScheme != null && defDefectScheme.getSchemeId() != null) {
                ProcedureDefectSchemeEntity defectScheme = JacksonUtil.convertObject(defDefectScheme, ProcedureDefectSchemeEntity.class);
                defectScheme.setId(null);
                defectScheme.setCraftId(craftId);
                defectScheme.setProcedureId(craftProcedureId);
                procedureDefectSchemeService.save(defectScheme);
            }
        }

        // 维修
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_MAINTAIN.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedureMaintain())) {
            procedureMaintainSchemeService.lambdaUpdate().eq(ProcedureMaintainSchemeEntity::getProcedureId, craftProcedureId).remove();
            ProcedureDefMaintainSchemeEntity defMaintainScheme = procedureDefMaintainSchemeService.oneByProcedure(procedureCode);
            if (defMaintainScheme != null && defMaintainScheme.getMaintainId() != null) {
                ProcedureMaintainSchemeEntity maintainScheme = JacksonUtil.convertObject(defMaintainScheme, ProcedureMaintainSchemeEntity.class);
                maintainScheme.setId(null);
                maintainScheme.setCraftId(craftId);
                maintainScheme.setProcedureId(craftProcedureId);
                procedureMaintainSchemeService.save(maintainScheme);
            }
        }

        // 人力
        if (needExportModule.contains(CraftProcedureConfEnum.CRAFT_PROCEDURE_POST.getCode())
                && !Boolean.FALSE.equals(dto.getIsProcedurePost())) {
            procedurePostService.lambdaUpdate().eq(ProcedurePostEntity::getProcedureId, craftProcedureId).remove();
            List<ProcedureDefPostEntity> defPostList = procedureDefPostService.listByProcedure(procedureCode);
            List<ProcedurePostEntity> postList = JacksonUtil.convertArray(defPostList, ProcedurePostEntity.class);
            postList.forEach(e -> {
                e.setId(null);
                e.setCraftId(craftId);
                e.setProcedureId(craftProcedureId);
            });
            procedurePostService.saveBatch(postList);
        }
        if (dto.getRecordChange()) {
            versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                    .description("各项配置 - 恢复默认")
                    .craftProcedureId(craftProcedureId)
                    .build()
            );
        }
    }

    @Override
    public void refreshReleasedCraft(List<Integer> originCraftIds) {
        if (CollectionUtils.isEmpty(originCraftIds)) {
            return;
        }
        // 获取版本管理的软件参数配置
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.CRAFT_VERSION_MNG).build();
        CraftVersionConfDTO config = businessConfigService.getValueDto(dto, CraftVersionConfDTO.class);
        List<String> limitRange = config.getLimitRange();
        // 不为一个 或者 没填限制范围， 则不刷新工序的状态
        if (!config.getEnableReleaseCount().equals(CraftVersionReleaseEnum.ONE.getCode()) || CollectionUtils.isEmpty(limitRange)) {
            return;
        }
        // 找出生效的
        List<CraftEntity> originCrafts = this.lambdaQuery()
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .in(CraftEntity::getCraftId, originCraftIds).list();

        for (CraftEntity originCraft : originCrafts) {
            // 当前需要矫正状态的工艺集合
            List<CraftEntity> crafts = this.lambdaQuery()
                    // 非模板
                    .eq(CraftEntity::getIsTemplate, false)
                    // 生效的
                    .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                    // 同名称 (同原始编码)
                    .eq(limitRange.contains(CraftVersionLimitRangeEnum.SAME_NAME.getCode()), CraftEntity::getOriginCode, originCraft.getOriginCode())
                    // 同物料
                    .eq(limitRange.contains(CraftVersionLimitRangeEnum.SAME_MATERIAL.getCode()), CraftEntity::getMaterialCode, originCraft.getMaterialCode())
                    // 不包含自己
                    .ne(CraftEntity::getCraftId, originCraft.getCraftId())
                    .list();
            // 存在其他生效的才进行矫正
            if (crafts.isEmpty()) {
                continue;
            }
            List<Integer> changeIds = crafts.stream().map(CraftEntity::getCraftId).collect(Collectors.toList());
            this.lambdaUpdate().set(CraftEntity::getState, CraftStateEnum.STOP_USING.getCode()).in(CraftEntity::getCraftId, changeIds).update();
            for (CraftEntity craft : crafts) {
                versionChangeRecordService.changeVersion(VersionChangeDTO.builder()
                        .relateType(VersionModelIdEnum.CRAFT)
                        .description("工艺 - 根据版本规则管理, 自动停用")
                        .relateId(craft.getCraftId())
                        .versionCurrent(craft.getCraftVersion())
                        .build()
                );
            }

        }
    }

    @Override
    public List<CraftEntity> getCrafts(String materialCode) {
        List<CraftEntity> craftEntities = this.lambdaQuery()
                .eq(CraftEntity::getMaterialCode, materialCode)
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .eq(CraftEntity::getIsTemplate, Constants.FALSE)
                .list();
        if (CollectionUtils.isEmpty(craftEntities)) {
            return new ArrayList<>();
        }
        return craftEntities;
    }

    @Override
    public List<CraftProcedureByWorkCenterDTO> getCraftProcedureByCraftId(Integer craftId) {
        List<CraftProcedureEntity> craftTree = craftProcedureService.lambdaQuery()
                .eq(CraftProcedureEntity::getCraftId, craftId)
                .ne(CraftProcedureEntity::getIsSubContractingOperation, Constants.ONE)
                .list();
        List<String> workCenterTypes = craftTree.stream().map(CraftProcedureEntity::getType).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<CraftProcedureByWorkCenterDTO> craftProcedureByWorkCenterDTOS = new ArrayList<>();
        //按照工作中心分组
        if (workCenterTypes.size() > 1) {
            Map<String, List<CraftProcedureEntity>> collect = craftTree.stream().filter(o -> WorkCenterTypeEnum.LINE.getCode().equals(o.getType())).collect(Collectors.groupingBy(CraftProcedureEntity::getWorkCenterIds));
            for (List<CraftProcedureEntity> craftProcedureEntities : collect.values()) {
                String procedureNames = craftProcedureEntities.stream().map(CraftProcedureEntity::getProcedureName).distinct().collect(Collectors.joining(Constants.DIAGONAL_LINE));
                String alias = craftProcedureEntities.stream().map(CraftProcedureEntity::getAlias).filter(Objects::nonNull).distinct().collect(Collectors.joining(Constants.DIAGONAL_LINE));
                String procedureIds = craftProcedureEntities.stream().map(o -> String.valueOf(o.getProcedureId())).distinct().collect(Collectors.joining(Constants.DIAGONAL_LINE));
                String craftProcedureIds = craftProcedureEntities.stream().map(o -> String.valueOf(o.getId())).distinct().collect(Collectors.joining(Constants.DIAGONAL_LINE));
                craftProcedureByWorkCenterDTOS.add(CraftProcedureByWorkCenterDTO.builder()
                        .craftId(craftId)
                        .craftProcedureId(craftProcedureIds)
                        .procedureName(procedureNames)
                        .alias(alias)
                        .procedureId(procedureIds)
                        .build());
            }
            List<CraftProcedureEntity> craftProcedureEntities = craftTree.stream().filter(o -> !WorkCenterTypeEnum.LINE.getCode().equals(o.getType())).collect(Collectors.toList());
            craftProcedureEntities.forEach(craftProcedureEntity -> {
                craftProcedureByWorkCenterDTOS.add(CraftProcedureByWorkCenterDTO.builder()
                        .craftId(craftId)
                        .craftProcedureId(String.valueOf(craftProcedureEntity.getId()))
                        .procedureName(craftProcedureEntity.getProcedureName())
                        .procedureId(String.valueOf(craftProcedureEntity.getProcedureId()))
                        .alias(craftProcedureEntity.getAlias())
                        .build());
            });
        } else {
            craftTree.forEach(craftProcedureEntity -> {
                craftProcedureByWorkCenterDTOS.add(CraftProcedureByWorkCenterDTO.builder()
                        .craftId(craftId)
                        .craftProcedureId(String.valueOf(craftProcedureEntity.getId()))
                        .procedureName(craftProcedureEntity.getProcedureName())
                        .procedureId(String.valueOf(craftProcedureEntity.getProcedureId()))
                        .alias(craftProcedureEntity.getAlias())
                        .build());
            });
        }
        return craftProcedureByWorkCenterDTOS;
    }

    @Override
    public List<ProcedureCapacityLabelVO> getCapacityLabelList(Integer craftId) {
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.lambdaQuery().eq(CraftProcedureEntity::getCraftId, craftId).list();
        if (CollectionUtils.isEmpty(craftProcedureEntities)) {
            return new ArrayList<>();
        }
        List<Integer> procedureDefIds = craftProcedureEntities.stream().map(CraftProcedureEntity::getProcedureId).collect(Collectors.toList());
        List<ProcedureEntity> procedureEntities = procedureService.listByIds(procedureDefIds);
        List<String> procedureDefCodes = procedureEntities.stream().map(ProcedureEntity::getProcedureCode).collect(Collectors.toList());
        Map<String, String> procedureMap = procedureEntities.stream().collect(Collectors.toMap(ProcedureEntity::getProcedureCode, ProcedureEntity::getName));
        return labelRelationService.lambdaQuery().in(ProcedureDefCapacityLabelRelationEntity::getProcedureDefCode, procedureDefCodes)
                .list().stream().map(o -> ProcedureCapacityLabelVO.builder()
                        .procedureDefName(procedureMap.get(o.getProcedureDefCode()))
                        .capacityLabelName(capacityLabelService.lambdaQuery().eq(CapacityLabelEntity::getLabelCode, o.getRelatedLabelCode()).one().getLabelName())
                        .productResourceName(capacityLabelBasicUnitRelationService.lambdaQuery()
                                .eq(CapacityLabelBasicUnitRelationEntity::getLabelCode, o.getRelatedLabelCode())
                                .list().stream()
                                .map(CapacityLabelBasicUnitRelationEntity::getProductionBasicUnitName)
                                .collect(Collectors.joining(Constants.SEP)))
                        .priority(o.getPriority()).build())
                .collect(Collectors.toList());
    }

    @Override
    public CraftEntity getCraft(String craftCode, Boolean isTemplate) {
        if (isTemplate == null) {
            isTemplate = false;
        }
        return this.lambdaQuery().eq(CraftEntity::getCraftCode, craftCode).eq(CraftEntity::getIsTemplate, isTemplate).one();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindMaterial(CraftBindMaterialDTO dto) {
        String craftCode = dto.getCraftCode();
        boolean exists = this.lambdaQuery().eq(CraftEntity::getCraftCode, craftCode).exists();
        if (!exists) {
            throw new ResponseException(RespCodeEnum.CRAFT_TEMP_NOT_FOUNT);
        }

        // ===== 修改开始：获取当前工艺模板关联的物料列表 =====
        List<String> oldMaterialCodes = craftMaterialRelationService.lambdaQuery()
                .eq(CraftMaterialRelationEntity::getCraftCode, craftCode)
                .list()
                .stream()
                .map(CraftMaterialRelationEntity::getMaterialCode)
                .toList();

        // 解绑工艺模板绑定的物料
        craftMaterialRelationService.lambdaUpdate().eq(CraftMaterialRelationEntity::getCraftCode, craftCode).remove();

        // ===== 修改开始：处理新的物料列表（可能为空） =====
        List<String> newMaterialCodes = dto.getMaterialCodes() != null ? dto.getMaterialCodes() : new ArrayList<>();

        if (!CollectionUtils.isEmpty(newMaterialCodes)) {
            // 如果关联的物料已经关联到了其他工艺/工艺模板，则进行工艺停用/工艺模板取消关联的操作
            this.lambdaUpdate()
                    .ne(CraftEntity::getCraftCode, craftCode)
                    .in(CraftEntity::getMaterialCode, newMaterialCodes)
                    .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                    .set(CraftEntity::getState, CraftStateEnum.STOP_USING.getCode())
                    .update();
            craftMaterialRelationService.lambdaUpdate().ne(CraftMaterialRelationEntity::getCraftCode, craftCode)
                    .in(CraftMaterialRelationEntity::getMaterialCode, newMaterialCodes)
                    .remove();
            // 绑定物料
            List<CraftMaterialRelationEntity> relationEntities = newMaterialCodes.stream().map(materialCode ->
                            CraftMaterialRelationEntity.builder()
                                    .craftCode(craftCode)
                                    .materialCode(materialCode)
                                    .build())
                    .collect(Collectors.toList());
            craftMaterialRelationService.saveBatch(relationEntities);
        }

        // ===== 修改开始：找出被移除的物料并更新所有受影响物料的状态 =====
        // 找出被移除的物料
        List<String> removedMaterials = oldMaterialCodes.stream()
                .filter(code -> !newMaterialCodes.contains(code))
                .collect(Collectors.toList());

        // 收集所有受影响的物料（新关联的 + 被移除的）
        Set<String> allAffectedMaterials = new HashSet<>();
        allAffectedMaterials.addAll(newMaterialCodes);  // 新关联的物料
        allAffectedMaterials.addAll(removedMaterials);  // 被移除的物料

        // 同步更新所有受影响物料的工艺状态
        if (!allAffectedMaterials.isEmpty()) {
            materialService.updateMaterialCraftStatus(new ArrayList<>(allAffectedMaterials));
        }

//        if (CollectionUtils.isEmpty(dto.getMaterialCodes())) {
//            return;
//        }
//        // 如果关联的物料已经关联到了其他工艺/工艺模板，则进行工艺停用/工艺模板取消关联的操作
//        this.lambdaUpdate()
//                .ne(CraftEntity::getCraftCode, craftCode)
//                .in(CraftEntity::getMaterialCode, dto.getMaterialCodes())
//                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
//                .set(CraftEntity::getState, CraftStateEnum.STOP_USING.getCode())
//                .update();
//        craftMaterialRelationService.lambdaUpdate().ne(CraftMaterialRelationEntity::getCraftCode, craftCode)
//                .in(CraftMaterialRelationEntity::getMaterialCode, dto.getMaterialCodes())
//                .remove();
//        // 绑定物料
//        List<CraftMaterialRelationEntity> relationEntities = dto.getMaterialCodes().stream().map(materialCode ->
//                        CraftMaterialRelationEntity.builder()
//                                .craftCode(craftCode)
//                                .materialCode(materialCode)
//                                .build())
//                .collect(Collectors.toList());
//        craftMaterialRelationService.saveBatch(relationEntities);
//        // 同步更新物料的工艺状态
//        materialService.updateMaterialCraftStatus(dto.getMaterialCodes());
    }

    @Override
    public List<MaterialFieldVO> getMaterialList(String craftCode) {
        List<String> materialCodes = craftMaterialRelationService.lambdaQuery().eq(CraftMaterialRelationEntity::getCraftCode, craftCode)
                .list().stream()
                .map(CraftMaterialRelationEntity::getMaterialCode)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(materialCodes)) {
            return new ArrayList<>();
        }
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        return JacksonUtil.convertArray(materialEntities, MaterialFieldVO.class);
    }

    @Override
    public CraftCompleteVO detailV2(CraftDetailQueryDTO dto) {
        if (StringUtils.isBlank(dto.getCraftCode()) && StringUtils.isBlank(dto.getOriginCode())) {
            throw new ResponseException("工艺唯一标识 与 工艺编码 二选一必填");
        }
        CraftEntity craft;
        if (StringUtils.isNotBlank(dto.getCraftCode())) {
            craft = this.getCraft(dto.getCraftCode(), dto.getIsTemplate());
        } else {
            List<CraftEntity> crafts = this.lambdaQuery()
                    .eq(CraftEntity::getOriginCode, dto.getOriginCode())
                    .eq(StringUtils.isNotBlank(dto.getCraftVersion()), CraftEntity::getCraftVersion, dto.getCraftVersion())
                    .eq(CraftEntity::getIsTemplate, dto.getIsTemplate() != null ? dto.getIsTemplate() : false)
                    .list();
            if (crafts.size() == 0) {
                craft = null;
            } else if (crafts.size() == 1) {
                craft = crafts.get(0);
            } else {
                throw new ResponseException("该工艺存在多版本号，请传入版本号");
            }
        }
        return getCraftVO(craft, dto.getQueryAddition());
    }

    private CraftCompleteVO getCraftVO(CraftEntity craft, List<String> queryAddition) {
        if (craft == null) {
            throw new ResponseException(RespCodeEnum.CRAFT_CODE_NOT_FOUNT);
        }
        List<CraftProcedureEntity> craftProcedures = craftProcedureService.listByCraftId(craft.getCraftId());
        // 结果
        showName(Collections.singletonList(craft));
        CraftCompleteVO craftVO = JacksonUtil.convertObject(craft, CraftCompleteVO.class);
        List<CraftProcedureVO> craftProcedureVOs = JacksonUtil.convertArray(craftProcedures, CraftProcedureVO.class);
        craftVO.setCraftProcedures(craftProcedureVOs);
        // 附加查询
        if (CollectionUtils.isNotEmpty(queryAddition) && CollectionUtils.isNotEmpty(craftProcedureVOs)) {
            List<Integer> craftProcedureIds = craftProcedureVOs.stream().map(CraftProcedureVO::getId).collect(Collectors.toList());
            // 工艺工序附件列表
            if (queryAddition.contains("craftProcedureFiles")) {
                List<ProcedureFileEntity> allAddition = procedureFileService.lambdaQuery().in(ProcedureFileEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcedureFileEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcedureFileEntity::getProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcedureFileEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    List<AppendixDTO> fileVOs = additions.stream().map(file -> AppendixDTO.builder().fileName(file.getName())
                            .filePath(file.getFileUrl())
                            .relateId(String.valueOf(file.getProcedureId()))
                            .type(AppendixTypeEnum.PROCEDURE_APPENDIX.getCode())
                            .build()
                    ).collect(Collectors.toList());
                    craftProcedureVO.setCraftProcedureFiles(fileVOs);
                }
            }
            // 工艺工序物料列表
            if (queryAddition.contains("craftProcedureMaterials") && !Boolean.TRUE.equals(craft.getIsTemplate())) {
                List<ProcedureMaterialEntity> allAddition = procedureMaterialService.lambdaQuery().in(ProcedureMaterialEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcedureMaterialEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcedureMaterialEntity::getProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcedureMaterialEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    craftProcedureVO.setCraftProcedureMaterials(JacksonUtil.convertArray(additions, CraftProcedureMaterialVO.class));
                }
            }
            // 工艺工序用料列表
            if (queryAddition.contains("craftProcedureMaterialUseds")) {
                List<ProcedureMaterialUsedEntity> allAddition = procedureMaterialUsedService.lambdaQuery().in(ProcedureMaterialUsedEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcedureMaterialUsedEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcedureMaterialUsedEntity::getProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcedureMaterialUsedEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    craftProcedureVO.setCraftProcedureMaterialUseds(JacksonUtil.convertArray(additions, CraftProcedureMaterialUsedVO.class));
                }
            }
            // 工艺工序设备类型列表
            if (queryAddition.contains("craftProcedureDeviceTypes")) {
                List<ProcedureDeviceTypeEntity> allAddition = procedureDeviceTypeService.lambdaQuery().in(ProcedureDeviceTypeEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcedureDeviceTypeEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcedureDeviceTypeEntity::getProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcedureDeviceTypeEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    craftProcedureVO.setCraftProcedureDeviceTypes(JacksonUtil.convertArray(additions, CraftProcedureDeviceTypeVO.class));
                }
            }
            // 工艺工序参数列表
            if (queryAddition.contains("craftProcedureParameters")) {
                List<ProcessParameterConfigEntity> allAddition = processParameterConfigService.lambdaQuery().in(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcessParameterConfigEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcessParameterConfigEntity::getCraftProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcessParameterConfigEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    craftProcedureVO.setCraftProcedureParameters(JacksonUtil.convertArray(additions, CraftProcedureParameterVO.class));
                }
            }
            // 工艺工序工装列表
            if (queryAddition.contains("craftProcedureAssemblies")) {
                List<ProcedureProcessAssemblyEntity> allAddition = procedureProcessAssemblyService.lambdaQuery().in(ProcedureProcessAssemblyEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcedureProcessAssemblyEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcedureProcessAssemblyEntity::getProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcedureProcessAssemblyEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    craftProcedureVO.setCraftProcedureAssemblies(JacksonUtil.convertArray(additions, CraftProcedureAssemblyVO.class));
                }
            }
            // 工艺工序人力列表
            if (queryAddition.contains("craftProcedurePosts")) {
                List<ProcedurePostEntity> allAddition = procedurePostService.lambdaQuery().in(ProcedurePostEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, List<ProcedurePostEntity>> group = allAddition.stream().collect(Collectors.groupingBy(ProcedurePostEntity::getProcedureId));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    List<ProcedurePostEntity> additions = group.getOrDefault(craftProcedureVO.getId(), Collections.emptyList());
                    craftProcedureVO.setCraftProcedurePosts(JacksonUtil.convertArray(additions, CraftProcedurePostVO.class));
                }
            }
            // 工艺工序工时
            if (queryAddition.contains("craftProcedureHour")) {
                List<ProcedureRelationWorkHoursEntity> allAddition = procedureRelationWorkHoursService.lambdaQuery().in(ProcedureRelationWorkHoursEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, ProcedureRelationWorkHoursEntity> map = allAddition.stream().collect(Collectors.toMap(ProcedureRelationWorkHoursEntity::getProcedureId, Function.identity(), (v1, v2) -> v1));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    craftProcedureVO.setCraftProcedureHour(JacksonUtil.convertObject(map.get(craftProcedureVO.getId()), CraftProcedureHourVO.class));
                }
            }
            // 工艺工序控制
            if (queryAddition.contains("craftProcedureController")) {
                List<ProcedureControllerConfigEntity> allAddition = procedureControllerConfigService.lambdaQuery().in(ProcedureControllerConfigEntity::getCraftProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, ProcedureControllerConfigEntity> map = allAddition.stream().collect(Collectors.toMap(ProcedureControllerConfigEntity::getCraftProcedureId, Function.identity(), (v1, v2) -> v1));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    craftProcedureVO.setCraftProcedureController(JacksonUtil.convertObject(map.get(craftProcedureVO.getId()), CraftProcedureControllerVO.class));
                }
            }
            // 工艺工序质检
            if (queryAddition.contains("craftProcedureDefect")) {
                List<ProcedureDefectSchemeEntity> allAddition = procedureDefectSchemeService.lambdaQuery().in(ProcedureDefectSchemeEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, ProcedureDefectSchemeEntity> map = allAddition.stream().collect(Collectors.toMap(ProcedureDefectSchemeEntity::getProcedureId, Function.identity(), (v1, v2) -> v1));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    craftProcedureVO.setCraftProcedureDefect(JacksonUtil.convertObject(map.get(craftProcedureVO.getId()), CraftProcedureDefectVO.class));
                }
            }
            // 工艺工序维修
            if (queryAddition.contains("craftProcedureMaintain")) {
                List<ProcedureMaintainSchemeEntity> allAddition = procedureMaintainSchemeService.lambdaQuery().in(ProcedureMaintainSchemeEntity::getProcedureId, craftProcedureIds).list();
                // 分组
                Map<Integer, ProcedureMaintainSchemeEntity> map = allAddition.stream().collect(Collectors.toMap(ProcedureMaintainSchemeEntity::getProcedureId, Function.identity(), (v1, v2) -> v1));
                for (CraftProcedureVO craftProcedureVO : craftProcedureVOs) {
                    craftProcedureVO.setCraftProcedureMaintain(JacksonUtil.convertObject(map.get(craftProcedureVO.getId()), CraftProcedureMaintainVO.class));
                }
            }
        }

        return craftVO;
    }

    @Override
    public Page<CraftSimpleVO> pageV2(CraftQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<CraftEntity> page = this.baseMapper.pageV2(sql, dto.getPage());
        List<CraftEntity> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new Page<>();
        }
        // 转换
        showName(records);
        Page<CraftSimpleVO> results = JacksonUtil.convertPage(page, CraftSimpleVO.class);
        // 工艺工序
        List<Integer> craftIds = records.stream().map(CraftEntity::getCraftId).collect(Collectors.toList());
        List<CraftProcedureEntity> allCraftProcedures = craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getCraftId, craftIds).list();
        Map<Integer, List<CraftProcedureEntity>> craftIdGroup = allCraftProcedures.stream().collect(Collectors.groupingBy(CraftProcedureEntity::getCraftId));
        for (CraftSimpleVO craftSimpleVO : results.getRecords()) {
            List<CraftProcedureEntity> craftProcedures = craftIdGroup.get(craftSimpleVO.getCraftId());
            // 结果
            List<CraftProcedureSimpleVO> craftProcedureVOs = JacksonUtil.convertArray(craftProcedures, CraftProcedureSimpleVO.class);
            craftSimpleVO.setCraftProcedures(craftProcedureVOs);
        }
        return results;
    }

    @Override
    public CraftCompleteVO newest(NewestCraftDTO dto) {
        CraftEntity craft = this.lambdaQuery()
                .eq(CraftEntity::getMaterialCode, dto.getMaterialCode())
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .eq(StringUtils.isNotBlank(dto.getCraftVersion()), CraftEntity::getCraftVersion, dto.getCraftVersion())
                .orderByDesc(CraftEntity::getCraftId)
                .last("limit 1")
                .one();
        return getCraftVO(craft, dto.getQueryAddition());
    }

    private void formatBaseInfo(List<CraftUpsertDTO> crafts) {
        // 物料
        Set<String> materialCodes = crafts.stream().map(CraftUpsertDTO::getMaterialCode).collect(Collectors.toSet());
        List<MaterialEntity> materials = CollectionUtils.isEmpty(materialCodes) ? Collections.emptyList() :
                materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, Integer> materialCodeIdMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, MaterialEntity::getId));
        for (CraftUpsertDTO add : crafts) {
            if (add.getIsTemplate()) {
                add.setMaterialCode(null);
            } else {
                if (StringUtils.isBlank(add.getMaterialCode())) {
                    throw new ResponseException("工艺：%s 的物料编码为空".formatted(add.getOriginCode()));
                } else {
                    Integer materialId = materialCodeIdMap.get(add.getMaterialCode());
                    if (materialId == null) {
                        throw new ResponseException("物料编码：%s 不存在".formatted(add.getMaterialCode()));
                    }
                    add.setMaterialId(materialId);
                }
            }
            Integer state = add.getState();
            if (state != null) {
                if (CraftStateEnum.getNameByCode(state) == null) {
                    throw new ResponseException("状态：%s 有误".formatted(state));
                }
            }
            String productionState = add.getProductionState();
            if (productionState != null) {
                if (ProductionStateEnum.getNameByCode(productionState) == null) {
                    throw new ResponseException("生产状态：%s 有误".formatted(productionState));
                }
            }
            String type = add.getType();
            if (type != null) {
                if (CraftTypeEnum.getNameByCode(type) == null) {
                    throw new ResponseException("类型：%s 有误".formatted(type));
                }
            }
        }
    }

    private void formatProcedure(List<CraftUpsertDTO> adds) {
        // 格式化工艺工序
        List<String> procedureNames = adds.stream()
                .map(CraftUpsertDTO::getCraftProcedures)
                .filter(Objects::nonNull)
                .flatMap(Collection::parallelStream)
                .map(CraftProcedureUpsertDTO::getProcedureName)
                .distinct()
                .toList();
        if (CollectionUtils.isEmpty(procedureNames)) {
            return;
        }
        List<ProcedureEntity> procedures = procedureService.lambdaQuery().in(ProcedureEntity::getName, procedureNames).list();
        Map<String, ProcedureEntity> procedureNameMap = procedures.stream().collect(Collectors.toMap(ProcedureEntity::getName, Function.identity(), (v1, v2) -> v1));
        // 工序与工位
        List<Integer> lineProcedureIds = procedures.stream()
                .filter(e -> WorkCenterTypeEnum.LINE.getCode().equals(e.getType()))
                .map(ProcedureEntity::getProcedureId).toList();
        List<FacTypeProcedureEntity> allFacProcedures = CollectionUtils.isEmpty(lineProcedureIds) ? Collections.emptyList() :
                facTypeProcedureService.lambdaQuery().in(FacTypeProcedureEntity::getProcedureId, lineProcedureIds).list();
        //      按工序分组
        Map<Integer, List<FacTypeProcedureEntity>> procedureGroupFac = allFacProcedures.stream().collect(Collectors.groupingBy(FacTypeProcedureEntity::getProcedureId));
        //      产线/工位类型
        List<ModelEntity> allModels = modelService.lambdaQuery().in(ModelEntity::getType, ModelEnum.LINE.getType(), ModelEnum.FACILITY.getType()).list();
        Map<Integer, ModelEntity> modelIdMap = allModels.stream().collect(Collectors.toMap(ModelEntity::getId, Function.identity()));
        Map<String, Integer> modelNameIdMap = allModels.stream().filter(e -> ModelEnum.FACILITY.getType().equals(e.getType()))
                .collect(Collectors.toMap(ModelEntity::getName, ModelEntity::getId, (v1, v2) -> v1));
        // 供应商
        List<String> supplierCodes = adds.stream()
                .map(CraftUpsertDTO::getCraftProcedures)
                .filter(Objects::nonNull)
                .flatMap(Collection::parallelStream)
                .map(CraftProcedureUpsertDTO::getOutSourcingSupplierCode)
                .distinct()
                .toList();
        List<SupplierEntity> suppliers = CollectionUtils.isEmpty(supplierCodes) ? Collections.emptyList() :
                supplierService.lambdaQuery().in(SupplierEntity::getCode, supplierCodes).list();
        Map<String, SupplierEntity> supplierCodeMap = suppliers.stream().collect(Collectors.toMap(SupplierEntity::getCode, Function.identity()));
        // 工作中心
        List<WorkCenterEntity> allWorkCenters = workCenterService.lambdaQuery().eq(WorkCenterEntity::getType, WorkCenterTypeEnum.LINE.getCode()).list();

        // 创建制造单元id到工作中心列表的映射
        Map<String, List<WorkCenterEntity>> lineModelIdGroup = allWorkCenters.stream()
                .filter(workCenter -> StringUtils.isNotBlank(workCenter.getLineModelId()))
                .flatMap(workCenter -> Arrays.stream(workCenter.getLineModelId().split(Constant.SEP))
                        .map(String::trim)
                        .filter(StringUtils::isNotBlank)
                        .map(modelId -> Map.entry(modelId, workCenter)))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));

        //Map<String, List<WorkCenterEntity>> lineModelIdGroup = allWorkCenters.stream()
        //        .filter(e -> StringUtils.isNotBlank(e.getLineModelId()))
        //        .collect(Collectors.groupingBy(WorkCenterEntity::getLineModelId));

        for (CraftUpsertDTO add : adds) {
            List<CraftProcedureUpsertDTO> craftProcedures = add.getCraftProcedures();
            if (CollectionUtils.isEmpty(craftProcedures)) {
                continue;
            }
            Map<String, Long> identifyCodeCount = craftProcedures.stream().collect(Collectors.groupingBy(CraftProcedureUpsertDTO::getIdentifyCode, Collectors.counting()));
            for (Map.Entry<String, Long> identifyCodeCountEntry : identifyCodeCount.entrySet()) {
                if (identifyCodeCountEntry.getValue() > 1) {
                    throw new ResponseException("工艺：%s 存在重复辨别标识：%s".formatted(add.getName(), identifyCodeCountEntry.getKey()));
                }
            }
            // 一些属性赋值
            for (CraftProcedureUpsertDTO craftProcedure : craftProcedures) {
                ProcedureEntity procedure = procedureNameMap.get(craftProcedure.getProcedureName());
                if (procedure == null) {
                    throw new ResponseException("工序名称：%s 不存在".formatted(craftProcedure.getProcedureName()));
                }
                if (craftProcedure.getSupIdentifyCodes() == null) {
                    craftProcedure.setSupIdentifyCodes(Collections.emptyList());
                }
                craftProcedure.setProcedureId(procedure.getProcedureId());
                String centerType = procedure.getType();
                craftProcedure.setType(centerType);
                if (WorkCenterTypeEnum.LINE.getCode().equals(centerType)) {
                    List<FacTypeProcedureEntity> facProcedures = procedureGroupFac.get(procedure.getProcedureId());
                    if (CollectionUtils.isEmpty(facProcedures)) {
                        throw new ResponseException("工序定义：%s 未配置工位".formatted(craftProcedure.getProcedureName()));
                    }
                    Set<Integer> facTypeIdSet = facProcedures.stream().map(FacTypeProcedureEntity::getModelId).collect(Collectors.toSet());
                    String inputFacType = craftProcedure.getFacType();
                    Integer facTypeId;
                    // 只有一个且不传时，取默认的那个
                    if (facProcedures.size() == 1 && StringUtils.isBlank(inputFacType)) {
                        facTypeId = facProcedures.get(0).getModelId();
                    } else {
                        facTypeId = modelNameIdMap.get(inputFacType);
                        if (facTypeId == null) {
                            throw new ResponseException("传入工序：%s 的工位不存在".formatted(craftProcedure.getProcedureName()));
                        }
                        if (!facTypeIdSet.contains(facTypeId)) {
                            throw new ResponseException("传入工序：%s 的工位不配工序定义，请检查".formatted(craftProcedure.getProcedureName()));
                        }
                    }
                    ModelEntity facModel = modelIdMap.get(facTypeId);
                    if (facModel == null) {
                        throw new ResponseException("工位类型id:%s 不存在".formatted(facTypeId));
                    }
                    ModelEntity lineModel = modelIdMap.get(facModel.getPid());
                    if (lineModel == null) {
                        throw new ResponseException("工位类型:%s 不存在上级产线类型".formatted(facModel.getName()));
                    }
                    craftProcedure.setFacType(facModel.getName());
                    craftProcedure.setLineModelId(lineModel.getId());
                    craftProcedure.setLineModelName(lineModel.getName());
                    List<WorkCenterEntity> workCenters = lineModelIdGroup.getOrDefault(lineModel.getId().toString(), Collections.emptyList());
                    craftProcedure.setWorkCenterIds(workCenters.stream().map(WorkCenterEntity::getId).map(String::valueOf).collect(Collectors.joining(Constant.SEP)));
                    craftProcedure.setWorkCenterNames(workCenters.stream().map(WorkCenterEntity::getName).collect(Collectors.joining(Constant.SEP)));

                } else {
                    String workCenterNames = procedure.getWorkCenterNames();
                    String workCenterIds = procedure.getWorkCenterIds();
                    if (workCenterNames == null || workCenterIds == null) {
                        throw new ResponseException("传入工序：%s 的工作中心不存在，请检查该工序".formatted(craftProcedure.getProcedureName()));
                    }
                    String[] workCenterNameArr = workCenterNames.split(Constant.SEP);
                    String[] workCenterIdArr = workCenterIds.split(Constant.SEP);
                    if (workCenterNameArr.length != workCenterIdArr.length) {
                        throw new ResponseException("工序定义：%s 的工作中心数据有误，请重建该工序".formatted(craftProcedure.getProcedureName()));
                    }
                    Integer idx = null;
                    if (workCenterNameArr.length == 1 && StringUtils.isBlank(craftProcedure.getWorkCenterName())) {
                        idx = 0;
                    } else {
                        for (int i = 0; i < workCenterNameArr.length; i++) {
                            String workCenterName = workCenterNameArr[i];
                            if (workCenterName.equals(craftProcedure.getWorkCenterName())) {
                                idx = i;
                            }
                        }
                        if (idx == null) {
                            throw new ResponseException("传入工序：%s 的工作中心不匹配工序定义，请检查".formatted(craftProcedure.getProcedureName()));
                        }
                    }
                    craftProcedure.setWorkCenterNames(workCenterNameArr[idx]);
                    craftProcedure.setWorkCenterIds(workCenterIdArr[idx]);
                }
                // 供应商
                String outSourcingSupplierCode = craftProcedure.getOutSourcingSupplierCode();
                if (StringUtils.isNotBlank(outSourcingSupplierCode)) {
                    SupplierEntity supplier = supplierCodeMap.get(outSourcingSupplierCode);
                    if (supplier == null) {
                        throw new ResponseException("供应商：%s 不存在".formatted(outSourcingSupplierCode));
                    }
                    craftProcedure.setOutSourcingSupplier(supplier.getName());
                }
            }
            // 判断是否循环引用
            List<CraftProcedureEntity> testCraftProcedures = craftProcedures.stream().map(craftProcedure -> {
                String supProcedureId = craftProcedure.getSupIdentifyCodes().stream()
                        .map(e -> buildMockId(e).toString())
                        .collect(Collectors.joining(Constant.SEP));
                return CraftProcedureEntity.builder().id(buildMockId(craftProcedure.getIdentifyCode())).supProcedureId(supProcedureId).build();
            }).toList();
            if (craftProcedureService.checkLoop(testCraftProcedures)) {
                throw new ResponseException("工艺：%s 的工序路线图存在循环引用".formatted(add.getName()));
            }
        }
    }


    private Integer buildMockId(String index) {
        return index.hashCode();
    }

    public void setProcedureRelations(List<CraftProcedureEntity> procedureList) {
        // 创建一个映射，以identifyCode为键，方便快速查找工序
        Map<String, CraftProcedureEntity> procedureMap = new HashMap<>();
        for (CraftProcedureEntity procedure : procedureList) {
            procedureMap.put(procedure.getIdentifyCode(), procedure);
        }

        // 设置每个工序的上下级关系
        for (CraftProcedureEntity currentProcedure : procedureList) {
            // 设置上级工序信息
            if (currentProcedure.getSupIdentifyCodes() != null && !currentProcedure.getSupIdentifyCodes().isEmpty()) {
                StringBuilder supIds = new StringBuilder();
                StringBuilder supNames = new StringBuilder();

                for (String supCode : currentProcedure.getSupIdentifyCodes()) {
                    CraftProcedureEntity supProcedure = procedureMap.get(supCode);
                    if (supProcedure != null) {
                        if (supIds.length() > 0) {
                            supIds.append(",");
                            supNames.append(",");
                        }
                        supIds.append(supProcedure.getId());
                        supNames.append(supProcedure.getProcedureName()); // 假设有一个getProcedureName方法
                    }
                }

                currentProcedure.setSupProcedureId(supIds.toString());
                currentProcedure.setSupProcedureName(supNames.toString());
            }

            // 设置下级工序信息
            StringBuilder nextIds = new StringBuilder();
            StringBuilder nextNames = new StringBuilder();

            for (CraftProcedureEntity procedure : procedureList) {
                if (procedure.getSupIdentifyCodes() != null &&
                        procedure.getSupIdentifyCodes().contains(currentProcedure.getIdentifyCode())) {
                    if (nextIds.length() > 0) {
                        nextIds.append(",");
                        nextNames.append(",");
                    }
                    nextIds.append(procedure.getId());
                    nextNames.append(procedure.getProcedureName()); // 假设有一个getProcedureName方法
                }
            }

            currentProcedure.setNextProcedureId(nextIds.toString());
            currentProcedure.setNextProcedureName(nextNames.toString());
        }
    }

    private void preCheck(List<CraftUpsertDTO> units) {
        Map<String, List<CraftUpsertDTO>> uniCodeMap = units.stream().collect(Collectors.groupingBy(CraftUpsertDTO::buildUniCode));
        for (Map.Entry<String, List<CraftUpsertDTO>> uniCodeEntry : uniCodeMap.entrySet()) {
            if (uniCodeEntry.getValue().size() > 1) {
                CraftUpsertDTO unit = uniCodeEntry.getValue().get(0);
                throw new ResponseException("工艺：编码-%s, 版本-%s, 模板-%s 存在重复".formatted(unit.getOriginCode(), unit.getCraftVersion(), unit.getIsTemplate()));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAdd(CraftBatchUpsertDTO dto) {
        List<CraftUpsertDTO> adds = dto.getUnits();
        if (CollectionUtils.isEmpty(adds)) {
            return;
        }
        preCheck(adds);
        dealBatchAdd(adds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(CraftBatchUpsertDTO dto) {
        List<CraftUpsertDTO> units = dto.getUnits();
        if (CollectionUtils.isEmpty(units)) {
            return;
        }
        preCheck(units);
        // 已存在的工艺
        for (CraftUpsertDTO unit : units) {
            CraftEntity one = lambdaQuery()
                    .eq(CraftEntity::getOriginCode, unit.getOriginCode())
                    .eq(CraftEntity::getCraftVersion, unit.getCraftVersion())
                    .eq(CraftEntity::getIsTemplate, unit.getIsTemplate())
                    .last("limit 1")
                    .one();
            if (one == null) {
                throw new ResponseException("工艺：编码-%s, 版本-%s, 模板-%s 未找到".formatted(unit.getOriginCode(), unit.getCraftVersion(), unit.getIsTemplate()));
            }
            unit.setCraftId(one.getCraftId());
        }
        dealBatchUpdate(units);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpsert(CraftBatchUpsertDTO dto) {
        List<CraftUpsertDTO> units = dto.getUnits();
        if (CollectionUtils.isEmpty(units)) {
            return;
        }
        preCheck(units);
        // 已存在的工艺
        for (CraftUpsertDTO unit : units) {
            CraftEntity one = lambdaQuery()
                    .eq(CraftEntity::getOriginCode, unit.getOriginCode())
                    .eq(CraftEntity::getCraftVersion, unit.getCraftVersion())
                    .eq(CraftEntity::getIsTemplate, unit.getIsTemplate())
                    .last("limit 1")
                    .one();
            if (one != null) {
                unit.setCraftId(one.getCraftId());
            } else {
                if (unit.getState() == null) {
                    unit.setState(CraftStateEnum.RELEASED.getCode());
                }
            }
        }
        dealBatchAdd(units.stream().filter(e -> e.getCraftId() == null).toList());
        dealBatchUpdate(units.stream().filter(e -> e.getCraftId() != null).toList());
    }

    private void dealBatchAdd(List<CraftUpsertDTO> adds) {
        // 格式化基础数据
        formatBaseInfo(adds);
        formatProcedure(adds);
        // 保存
        for (CraftUpsertDTO add : adds) {
            CraftEntity craft = JacksonUtil.convertObject(add, CraftEntity.class);
            craft.setCraftCode(add.buildCraftCode());
            saveEntity(craft);
            //
            List<CraftProcedureUpsertDTO> addCraftProcedures = add.getCraftProcedures();
            if (CollectionUtils.isEmpty(addCraftProcedures)) {
                continue;
            }
            List<CraftProcedureEntity> craftProcedures = JacksonUtil.convertArray(addCraftProcedures, CraftProcedureEntity.class);
            craftProcedures.forEach(e -> e.setCraftId(craft.getCraftId()));
            // 工艺工序
            craftProcedureService.saveBatch(craftProcedures);
            // 构建路线图
            setProcedureRelations(craftProcedures);
            craftProcedureService.updateBatchById(craftProcedures);
            // 默认配置
            for (CraftProcedureEntity craftProcedure : craftProcedures) {
                procedureControllerConfigService.saveConfig(craftProcedure.getId());
                oneKeyDefault(ProcedureOneKeyDefaultDTO.builder().craftProcedureId(craftProcedure.getId()).recordChange(true).build());
            }
        }
    }

    private void dealBatchUpdate(List<CraftUpsertDTO> units) {
        // 格式化基础数据
        formatBaseInfo(units);
        // 工艺工序数据
        List<CraftUpsertDTO> refreshUnit = units.stream().filter(CraftUpsertDTO::getRefreshRoute).toList();
        formatProcedure(refreshUnit);
        // 更新
        for (CraftUpsertDTO unit : units) {
            CraftEntity craft = JacksonUtil.convertObject(unit, CraftEntity.class);
            updateById(craft);
            // 工艺工序
            if (unit.getRefreshRoute()) {
                List<CraftProcedureUpsertDTO> refreshCraftProcedures = unit.getCraftProcedures();
                if (CollectionUtils.isEmpty(refreshCraftProcedures)) {
                    continue;
                }
                List<CraftProcedureEntity> craftProcedures = JacksonUtil.convertArray(refreshCraftProcedures, CraftProcedureEntity.class);
                craftProcedures.forEach(e -> e.setCraftId(craft.getCraftId()));
                // 旧的工艺工序
                List<CraftProcedureEntity> oldCraftProcedures = craftProcedureService.lambdaQuery()
                        .eq(CraftProcedureEntity::getCraftId, craft.getCraftId()).list();
                Map<String, Integer> oldCraftProcedureIdentifyMap = oldCraftProcedures.stream()
                        .collect(Collectors.toMap(CraftProcedureEntity::getIdentifyCode, CraftProcedureEntity::getId, (v1, v2) -> v1));
                for (CraftProcedureEntity craftProcedure : craftProcedures) {
                    Integer craftProcedureId = oldCraftProcedureIdentifyMap.get(craftProcedure.getIdentifyCode());
                    craftProcedure.setId(craftProcedureId);
                }
                // 保存或更新
                craftProcedureService.saveOrUpdateBatch(craftProcedures);
                // 【新增】为新创建的工序添加控制配置
                for (CraftProcedureEntity craftProcedure : craftProcedures) {
                    // 新加的才创建配置
                    if (!oldCraftProcedureIdentifyMap.containsKey(craftProcedure.getIdentifyCode())) {
                        procedureControllerConfigService.saveConfig(craftProcedure.getId());
                    }
                }
                // 删除旧的
                Set<String> identifyCodeSet = craftProcedures.stream().map(CraftProcedureEntity::getIdentifyCode).collect(Collectors.toSet());
                List<CraftProcedureEntity> deleteCraftProcedures = oldCraftProcedures.stream().filter(e -> !identifyCodeSet.contains(e.getIdentifyCode())).toList();
                for (CraftProcedureEntity deleteCraftProcedure : deleteCraftProcedures) {
                    craftProcedureService.removeEntityById(deleteCraftProcedure.getId(), false);
                }
                // 构建路线图
                setProcedureRelations(craftProcedures);
                craftProcedureService.updateBatchById(craftProcedures);
                // 默认配置
                for (CraftProcedureEntity craftProcedure : craftProcedures) {
                    // 新加的才刷
                    if (!oldCraftProcedureIdentifyMap.containsKey(craftProcedure.getIdentifyCode())) {
                        oneKeyDefault(ProcedureOneKeyDefaultDTO.builder().craftProcedureId(craftProcedure.getId()).recordChange(true).build());
                    }
                }
            }
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(CraftBatchDeleteDTO dto) {
        List<CraftUnitDTO> units = dto.getDeletes();
        if (CollectionUtils.isEmpty(units)) {
            return;
        }
        List<CraftEntity> crafts = new ArrayList<>();
        for (CraftUnitDTO unit : units) {
            CraftEntity one = lambdaQuery()
                    .eq(CraftEntity::getOriginCode, unit.getOriginCode())
                    .eq(CraftEntity::getCraftVersion, unit.getCraftVersion())
                    .eq(CraftEntity::getIsTemplate, unit.getIsTemplate())
                    .one();
            if (one == null) {
                continue;
            }
            crafts.add(one);
        }
        for (CraftEntity craft : crafts) {
            removeEntityById(craft.getCraftId());
        }
    }

    @Override
    public Long simpleListExportV2Task(CraftQueryExportDTO dto) {
        DataExportParam<?> dataExportParam = new DataExportParam<>();
        dataExportParam.setLimit(1000);
        dataExportParam.setCreateUserCode(dto.getUsername());
        // 入参
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(QueryDTO.class.getName(), dto);
        dataExportParam.setParameters(parameters);

        if (dto.getIsTemplate()) {
            dataExportParam.setExportFileName(BusinessCodeEnum.CRAFT_TEMP_SIMPLE_RECORD.getCodeName());
            dataExportParam.setBusinessCode(BusinessCodeEnum.CRAFT_TEMP_SIMPLE_RECORD.name());
            return excelService.doExport(dataExportParam, CraftTemplateSimpleListExportV2Handler.class);
        } else {
            dataExportParam.setExportFileName(BusinessCodeEnum.CRAFT_SIMPLE_RECORD.getCodeName());
            dataExportParam.setBusinessCode(BusinessCodeEnum.CRAFT_SIMPLE_RECORD.name());
            return excelService.doExport(dataExportParam, CraftSimpleListExportV2Handler.class);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveCraftAll(CraftUpdateAllDTO craftUpdateAllDTO) {

        CraftEntity oldCraft = getById(craftUpdateAllDTO.getCraftId());
        if (oldCraft == null) {
            throw new ResponseException(String.format("id=%s的工艺不存在", craftUpdateAllDTO.getCraftId()));
        }
        // 如果是生效状态，则量产态不能改为试产状态
        boolean changeProductionState = !Objects.equals(oldCraft.getProductionState(), craftUpdateAllDTO.getProductionState())
                && ProductionStateEnum.TEST_PRODUCTION.getCode().equals(craftUpdateAllDTO.getProductionState());
        if (oldCraft.getState() == CraftStateEnum.RELEASED.getCode() && changeProductionState) {
            throw new ResponseException(RespCodeEnum.DFS_CRAFT_STATE_NOT_CROSS_LEVEL);
        }

        if (!craftUpdateAllDTO.getSaveToCopy()) {
            // 检测工艺路线是否发生变更
            boolean routeChanged = detectCraftRouteChange(craftUpdateAllDTO.getCraftId(), craftUpdateAllDTO.getCraftRoute());

            //  保存（保存基本信息、保存工艺路线、保存工序配置） --- 直接保存/保存为新版本
            boolean saveAsNewVersion = oldCraft.getState() == CraftStateEnum.RELEASED.getCode() && routeChanged;

            if (saveAsNewVersion) {
                // 保存为新版本
                return saveAsNewVersion(craftUpdateAllDTO, oldCraft);
            } else {
                // 直接保存
                return saveDirectly(craftUpdateAllDTO, oldCraft);
            }
        } else {
            return saveAsNewVersion(craftUpdateAllDTO, oldCraft);
        }
    }

    @Override
    public boolean detectCraftRouteChange(Integer oldCraftId, List<CraftProcedureUpdateDTO> newCraftRoute) {

        // 1. 获取原工艺路线
        List<CraftProcedureEntity> oldProcedures = craftProcedureService.lambdaQuery()
                .eq(CraftProcedureEntity::getCraftId, oldCraftId)
                .orderByAsc(CraftProcedureEntity::getId)
                .list();

        boolean hasNewProcedures = newCraftRoute.stream()
                .anyMatch(dto -> dto.getId() == null);

        if (hasNewProcedures) {
            return true;
        }


        // 2. 处理新工艺路线（分离现有工序和新增工序）
        List<CraftProcedureUpdateDTO> existingNewProcedures = newCraftRoute.stream()
                .filter(dto -> dto.getId() != null)
                .sorted(Comparator.comparing(CraftProcedureUpdateDTO::getId))
                .toList();


        // 3. 数量比对
        if (oldProcedures.size() != existingNewProcedures.size()) {
            return true;
        }

        // 4. 逐一比对
        for (int i = 0; i < oldProcedures.size(); i++) {
            CraftProcedureEntity oldProcedure = oldProcedures.get(i);
            CraftProcedureUpdateDTO newProcedure = existingNewProcedures.get(i);

            // 比较主键ID
            if (!Objects.equals(oldProcedure.getId(), newProcedure.getId())) {
                return true;
            }

            // 比较nextProcedureId关系
            if (!Objects.equals(oldProcedure.getNextProcedureId(), newProcedure.getNextProcedureId())) {
                return true;
            }
        }

        // 5. 所有比对都通过，未发生变更
        return false;
    }

    /**
     * 保存为新版本
     */
    private boolean saveAsNewVersion(CraftUpdateAllDTO craftUpdateAllDTO, CraftEntity oldCraft) {
        try {
            // 1. 先判断入参的版本号与旧数据的版本号是否一致
            boolean versionConsistent = Objects.equals(craftUpdateAllDTO.getCraftVersion(), oldCraft.getCraftVersion());

            // 2. 确定最终使用的版本号
            String finalVersion;
            if (!versionConsistent) {
                // 版本号不一致 - 先检查版本是否已存在
                String originCode = oldCraft.getOriginCode();
                String inputVersion = craftUpdateAllDTO.getCraftVersion();
                Boolean isTemplate = craftUpdateAllDTO.getIsTemplate();

                // 检查是否存在相同版本（排除当前工艺自己）
                boolean exists = lambdaQuery()
                        .eq(CraftEntity::getOriginCode, originCode)
                        .eq(CraftEntity::getCraftVersion, inputVersion)
                        .eq(CraftEntity::getIsTemplate, isTemplate)
                        .ne(CraftEntity::getCraftId, oldCraft.getCraftId())
                        .exists();

                if (exists) {
                    throw new ResponseException(String.format("工艺原始编码[%s]的版本[%s]已存在，不能重复创建", originCode, inputVersion));
                }

                // 使用入参的版本号
                finalVersion = inputVersion;
            } else {
                // 版本号一致 - 使用编码规则生成新的版本号
                try {
                    finalVersion = generateVersion(oldCraft.getOriginCode());
                } catch (Exception e) {
                    log.error("生成新版本号失败: {}", e.getMessage(), e);
                    throw new ResponseException("生成新版本号失败，请检查编码规则配置");
                }
            }

            // 3. 拷贝旧数据的所有数据信息（基本信息、工艺路线、工序配置）
            // 使用确定好的最终版本号进行拷贝
            Integer newCraftId = copyCraft(CraftCopyDTO.builder()
                            .id(oldCraft.getCraftId())
                            .craftCode(buildVersionInfo(oldCraft.getOriginCode(), finalVersion))
                            .craftName(craftUpdateAllDTO.getName())
                            .craftVersion(finalVersion)
                            .innerCopy(true)
                            .build(),
                    userAuthenService.getUsername()
            );

            // 4. 获取新创建的工艺实体
            CraftEntity newCraft = this.getById(newCraftId);

            // 5. 更新craftUpdateAllDTO中的craftId和版本号为新的工艺ID和最终版本号
            craftUpdateAllDTO.setCraftId(newCraftId);
            craftUpdateAllDTO.setCraftVersion(finalVersion);

            // 5.1 检查并补全所有工序配置数据
            // 获取旧工艺的工序配置数据（通过旧工艺ID获取）
            Integer oldCraftId = oldCraft.getCraftId();
            List<CraftProcedureEntity> oldProcedures = craftProcedureService.lambdaQuery()
                    .eq(CraftProcedureEntity::getCraftId, oldCraftId)
                    .list();

            // 建立旧工序的identifyCode -> 完整工序配置的映射
            Map<String, CraftProcedureEntity> oldProcedureConfigMap = new HashMap<>();
            for (CraftProcedureEntity oldProcedure : oldProcedures) {
                if (StringUtils.isNotBlank(oldProcedure.getIdentifyCode())) {
                    // 获取完整的工序配置信息
                    CraftProcedureEntity procedureConfig = craftProcedureService.getProcedureConfig(oldProcedure.getId());
                    oldProcedureConfigMap.put(oldProcedure.getIdentifyCode(), procedureConfig);
                }
            }

            // 收集所有deviceModelId，用于批量查询设备类型名称
            Set<Integer> allDeviceModelIds = new HashSet<>();
            for (CraftProcedureEntity config : oldProcedureConfigMap.values()) {
                if (CollectionUtils.isNotEmpty(config.getProcedureParameterConfigEntities())) {
                    config.getProcedureParameterConfigEntities().stream()
                            .map(ProcessParameterConfigEntity::getDeviceModelId)
                            .filter(Objects::nonNull)
                            .forEach(allDeviceModelIds::add);
                }
            }
            // 批量查询设备类型名称
            Map<Integer, String> deviceModelIdNameMap = new HashMap<>();
            if (CollectionUtils.isNotEmpty(allDeviceModelIds)) {
                List<ModelEntity> modelEntities = modelService.lambdaQuery()
                        .in(ModelEntity::getId, allDeviceModelIds)
                        .list();
                deviceModelIdNameMap = modelEntities.stream()
                        .collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName, (v1, v2) -> v1));
            }

            // 遍历craftRoute，检查并补全所有为null的工序配置
            List<CraftProcedureUpdateDTO> craftRoute = craftUpdateAllDTO.getCraftRoute();
            if (CollectionUtils.isNotEmpty(craftRoute)) {
                // 将deviceModelIdNameMap声明为final以便在lambda中使用
                final Map<Integer, String> finalDeviceModelIdNameMap = deviceModelIdNameMap;
                for (CraftProcedureUpdateDTO procedureDTO : craftRoute) {
                    String identifyCode = procedureDTO.getIdentifyCode();
                    if (StringUtils.isBlank(identifyCode) || !oldProcedureConfigMap.containsKey(identifyCode)) {
                        continue;
                    }
                    CraftProcedureEntity oldConfig = oldProcedureConfigMap.get(identifyCode);

                    // 1. 补全工序物料
                    if (procedureDTO.getProcedureMaterialList() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureMaterialList())) {
                        procedureDTO.setProcedureMaterialList(oldConfig.getProcedureMaterialList());
                    }

                    // 2. 补全工序用料
                    if (procedureDTO.getProcedureMaterialUsedList() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureMaterialUsedList())) {
                        List<CraftProcedureMaterialUsedDTO> materialUsedDTOList = oldConfig.getProcedureMaterialUsedList().stream()
                                .map(entity -> {
                                    CraftProcedureMaterialUsedDTO dto = new CraftProcedureMaterialUsedDTO();
                                    dto.setMaterialCode(entity.getMaterialCode());
                                    dto.setNumber(entity.getNumber());
                                    dto.setUnit(entity.getUnit());
                                    dto.setExtend(entity.getExtend());
                                    dto.setExtend2(entity.getExtend2());
                                    dto.setExtend3(entity.getExtend3());
                                    dto.setExtend4(entity.getExtend4());
                                    dto.setExtend5(entity.getExtend5());
                                    return dto;
                                })
                                .collect(Collectors.toList());
                        procedureDTO.setProcedureMaterialUsedList(materialUsedDTOList);
                    }

                    // 3. 补全工序设备
                    if (procedureDTO.getProcedureDeviceList() == null && CollectionUtils.isNotEmpty(oldConfig.getDeviceTypeList())) {
                        List<CraftProcedureDeviceTypeDTO> deviceDTOList = oldConfig.getDeviceTypeList().stream()
                                .map(entity -> {
                                    CraftProcedureDeviceTypeDTO dto = new CraftProcedureDeviceTypeDTO();
                                    dto.setDeviceTypeName(entity.getDeviceTypeName());
                                    return dto;
                                })
                                .collect(Collectors.toList());
                        procedureDTO.setProcedureDeviceList(deviceDTOList);
                    }

                    // 4. 补全工艺参数
                    if (procedureDTO.getCraftParameterList() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureParameterConfigEntities())) {
                        List<CraftProcedureProcessParameterConfigDTO> parameterDTOList = oldConfig.getProcedureParameterConfigEntities().stream()
                                .map(entity -> {
                                    CraftProcedureProcessParameterConfigDTO dto = new CraftProcedureProcessParameterConfigDTO();
                                    dto.setParameterCoding(entity.getParameterCoding());
                                    dto.setParameterName(entity.getParameterName());
                                    // 通过deviceModelId查询deviceModelName
                                    if (entity.getDeviceModelId() != null) {
                                        String deviceModelName = finalDeviceModelIdNameMap.get(entity.getDeviceModelId());
                                        dto.setDeviceModelName(deviceModelName);
                                    }
                                    dto.setUnit(entity.getUnit());
                                    dto.setParameterValue(entity.getParameterValue());
                                    dto.setReferenceUpper(entity.getReferenceUpper());
                                    dto.setReferenceLower(entity.getReferenceLower());
                                    dto.setRemark(entity.getRemark());
                                    return dto;
                                })
                                .collect(Collectors.toList());
                        procedureDTO.setCraftParameterList(parameterDTOList);
                    }

                    // 5. 补全工序工时
                    if (procedureDTO.getCraftProcedureWorkHour() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureWorkHoursList())) {
                        ProcedureRelationWorkHoursEntity workHourEntity = oldConfig.getProcedureWorkHoursList().get(0);
                        CraftProcedureWorkHourUpdateDTO workHourDTO = JacksonUtil.convertObject(workHourEntity, CraftProcedureWorkHourUpdateDTO.class);
                        procedureDTO.setCraftProcedureWorkHour(workHourDTO);
                    }

                    // 6. 补全工序附件
                    if (procedureDTO.getProcedureFileList() == null && CollectionUtils.isNotEmpty(oldConfig.getFileList())) {
                        procedureDTO.setProcedureFileList(oldConfig.getFileList());
                    }

                    // 7. 补全工序检验项
                    if (procedureDTO.getProcedureInspectionConfigList() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureInspectionConfigEntityList())) {
                        procedureDTO.setProcedureInspectionConfigList(oldConfig.getProcedureInspectionConfigEntityList());
                    }

                    // 8. 补全工序控制配置
                    if (procedureDTO.getCraftProcedureControllerConfig() == null && oldConfig.getProcedureControllerConfigEntity() != null) {
                        CraftProcedureControllerConfigUpdateDTO configDTO = JacksonUtil.convertObject(
                                oldConfig.getProcedureControllerConfigEntity(), CraftProcedureControllerConfigUpdateDTO.class);
                        procedureDTO.setCraftProcedureControllerConfig(configDTO);
                    }

                    // 9. 补全工序工装
                    if (procedureDTO.getCraftProcedureProcessAssemblyList() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureProcessAssemblyEntities())) {
                        List<CraftProcedureProcessAssemblyDTO> assemblyDTOList = oldConfig.getProcedureProcessAssemblyEntities().stream()
                                .map(entity -> {
                                    CraftProcedureProcessAssemblyDTO dto = new CraftProcedureProcessAssemblyDTO();
                                    dto.setProcessAssemblyCode(entity.getProcessAssemblyCode());
                                    dto.setNumber(entity.getNumber());
                                    return dto;
                                })
                                .collect(Collectors.toList());
                        procedureDTO.setCraftProcedureProcessAssemblyList(assemblyDTOList);
                    }

                    // 10. 补全工序质检
                    if (procedureDTO.getCraftProcedureDefectScheme() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureDefectSchemeEntities())) {
                        ProcedureDefectSchemeEntity defectEntity = oldConfig.getProcedureDefectSchemeEntities().get(0);
                        CraftProcedureDefectSchemeUpdateDTO defectDTO = new CraftProcedureDefectSchemeUpdateDTO();
                        defectDTO.setSchemeName(defectEntity.getSchemeName());
                        procedureDTO.setCraftProcedureDefectScheme(defectDTO);
                    }

                    // 11. 补全工序维修
                    if (procedureDTO.getCraftProcedureMaintainScheme() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedureMaintainSchemeEntity())) {
                        ProcedureMaintainSchemeEntity maintainEntity = oldConfig.getProcedureMaintainSchemeEntity().get(0);
                        CraftProcedureMaintainSchemeUpdateDTO maintainDTO = new CraftProcedureMaintainSchemeUpdateDTO();
                        maintainDTO.setSchemeName(maintainEntity.getMaintainName());
                        procedureDTO.setCraftProcedureMaintainScheme(maintainDTO);
                    }

                    // 12. 补全工序人力
                    if (procedureDTO.getCraftProcedurePostList() == null && CollectionUtils.isNotEmpty(oldConfig.getProcedurePostEntities())) {
                        List<CraftProcedurePostDTO> postDTOList = oldConfig.getProcedurePostEntities().stream()
                                .map(entity -> {
                                    CraftProcedurePostDTO dto = new CraftProcedurePostDTO();
                                    dto.setPostCode(entity.getPostCode());
                                    dto.setNumber(entity.getNumber());
                                    return dto;
                                })
                                .collect(Collectors.toList());
                        procedureDTO.setCraftProcedurePostList(postDTOList);
                    }
                }
            }

            // 5.2 更新craftRoute中每个工序的ID为新工艺的工序ID
            // 先获取新工艺的工序列表，建立identifyCode -> 新工序ID的映射
            List<CraftProcedureEntity> newProcedures = craftProcedureService.lambdaQuery()
                    .eq(CraftProcedureEntity::getCraftId, newCraftId)
                    .list();
            Map<String, Integer> identifyCodeToNewIdMap = newProcedures.stream()
                    .filter(p -> StringUtils.isNotBlank(p.getIdentifyCode()))
                    .collect(Collectors.toMap(CraftProcedureEntity::getIdentifyCode, CraftProcedureEntity::getId, (v1, v2) -> v1));

            // 更新craftRoute中每个工序的ID
            for (CraftProcedureUpdateDTO procedureDTO : craftRoute) {
                String identifyCode = procedureDTO.getIdentifyCode();
                if (StringUtils.isNotBlank(identifyCode) && identifyCodeToNewIdMap.containsKey(identifyCode)) {
                    procedureDTO.setId(identifyCodeToNewIdMap.get(identifyCode));
                }
            }

            // 6. 执行saveDirectly保存更新的数据
            return saveDirectly(craftUpdateAllDTO, newCraft);

        } catch (Exception e) {
            log.error("保存为新版本失败: {}", e.getMessage(), e);
            throw new ResponseException("保存为新版本失败: " + e.getMessage());
        }
    }

    /**
     * 直接保存
     */
    private boolean saveDirectly(CraftUpdateAllDTO craftUpdateAllDTO, CraftEntity oldCraft) {

        // 1. 保存基本信息
        CraftEntity craftEntity = JacksonUtil.convertObject(craftUpdateAllDTO, CraftEntity.class);
        craftEntity.setCraftCode(oldCraft.getCraftCode());
        craftEntity.setOriginId(Optional.ofNullable(oldCraft.getOriginId()).orElse(oldCraft.getCraftId()));
        craftEntity.setOriginCode(Optional.ofNullable(oldCraft.getOriginCode()).orElse(oldCraft.getCraftCode()));
        craftEntity.setOriginName(Optional.ofNullable(oldCraft.getOriginName()).orElse(oldCraft.getName()));

        // 名称改变, originName一起变
        if (!Objects.equals(craftEntity.getName(), oldCraft.getName())) {
            craftEntity.setOriginName(craftEntity.getName());
        }

        craftEntity.setUpdateTime(new Date());

        // 更新基本信息
        boolean basicUpdateResult = this.updateById(craftEntity);

        // 如果是工艺模板，则执行物料绑定
        if (craftUpdateAllDTO.getIsTemplate()) {
            // 构建CraftBindMaterialDTO
            CraftBindMaterialDTO bindMaterialDTO = CraftBindMaterialDTO.builder()
                    //.craftCode(craftUpdateAllDTO.getOriginCode() + Constant.LEFT_BRACKET + craftUpdateAllDTO.getCraftVersion() + Constant.RIGHT_BRACKET)
                    .craftCode(craftEntity.getCraftCode())
                    .materialCodes(craftUpdateAllDTO.getCraftTempMaterialCodes())
                    .build();

            // 执行物料绑定
            this.bindMaterial(bindMaterialDTO);
        }

        //  为craftUpdateAllDTO中的craftRoute中有workCenterIds没workCenterNames的数据填写workCenterNames
        List<CraftProcedureUpdateDTO> craftRoute = craftUpdateAllDTO.getCraftRoute();
        if (CollectionUtils.isNotEmpty(craftRoute)) {
            // 1. 收集所有需要填充名称的工作中心ID
            Set<Integer> allWorkCenterIds = new HashSet<>();
            for (CraftProcedureUpdateDTO procedureDTO : craftRoute) {
                if (StringUtils.isNotBlank(procedureDTO.getWorkCenterIds())
                        && StringUtils.isBlank(procedureDTO.getWorkCenterNames())) {
                    String[] idArray = procedureDTO.getWorkCenterIds().split(Constant.SEP);
                    for (String id : idArray) {
                        if (StringUtils.isNotBlank(id)) {
                            allWorkCenterIds.add(Integer.valueOf(id.trim()));
                        }
                    }
                }
            }

            // 2. 批量查询工作中心名称
            if (CollectionUtils.isNotEmpty(allWorkCenterIds)) {
                Map<Integer, String> workCenterIdNameMap = workCenterService.listByIds(allWorkCenterIds)
                        .stream()
                        .collect(Collectors.toMap(WorkCenterEntity::getId, WorkCenterEntity::getName, (v1, v2) -> v1));

                // 3. 填充workCenterNames
                for (CraftProcedureUpdateDTO procedureDTO : craftRoute) {
                    if (StringUtils.isNotBlank(procedureDTO.getWorkCenterIds())
                            && StringUtils.isBlank(procedureDTO.getWorkCenterNames())) {
                        String[] idArray = procedureDTO.getWorkCenterIds().split(Constant.SEP);
                        String workCenterNames = Arrays.stream(idArray)
                                .filter(StringUtils::isNotBlank)
                                .map(id -> workCenterIdNameMap.get(Integer.valueOf(id.trim())))
                                .filter(Objects::nonNull)
                                .collect(Collectors.joining(Constant.SEP));
                        procedureDTO.setWorkCenterNames(workCenterNames);
                    }
                }
            }
        }



        // 2. 保存工艺路线
        saveCraftRoute(craftUpdateAllDTO);

        // 记录版本变更
        versionChangeRecordService.changeVersion(VersionChangeDTO.builder()
                .relateType(VersionModelIdEnum.CRAFT)
                .description("工艺 - 更新")
                .relateId(craftEntity.getCraftId())
                .versionCurrent(craftEntity.getCraftVersion())
                .build()
        );

        // 清理缓存
        clearCache(craftUpdateAllDTO.getCraftId());

        return basicUpdateResult;
    }

    /**
     * 保存工艺路线
     */
    private void saveCraftRoute(CraftUpdateAllDTO craftUpdateAllDTO) {
        Integer craftId = craftUpdateAllDTO.getCraftId();
        List<CraftProcedureUpdateDTO> craftRoute = craftUpdateAllDTO.getCraftRoute();

        if(CollectionUtils.isNotEmpty(craftRoute)){
            for (CraftProcedureUpdateDTO procedureDTO : craftRoute){
                if (procedureDTO.getIsSubContractingOperation() == 0){
                    procedureDTO.setOutSourcingSupplier("");
                    procedureDTO.setOutSourcingSupplierCode("");
                }
            }

        }

        // 1. 查询现有的工艺工序，建立ID映射
        List<CraftProcedureEntity> existingProcedures = craftProcedureService.lambdaQuery()
                .eq(CraftProcedureEntity::getCraftId, craftId)
                .list();

        Map<Integer, CraftProcedureEntity> existingProcedureMap = existingProcedures.stream()
                .collect(Collectors.toMap(CraftProcedureEntity::getId, entity -> entity));

        // ======================== 新增的删除逻辑 ========================
        // 2. 定义deleteList，找出需要删除的工序ID
        List<Integer> deleteList = new ArrayList<>();

        // 收集更新后的工序ID（排除新增的，即ID为null的）
        Set<Integer> updatedProcedureIds = craftRoute.stream()
                .filter(dto -> dto.getId() != null)
                .map(CraftProcedureUpdateDTO::getId)
                .collect(Collectors.toSet());

        // 对比找出需要删除的工序ID：存在于现有工序中，但不在更新后的工序中
        for (CraftProcedureEntity existingProcedure : existingProcedures) {
            if (!updatedProcedureIds.contains(existingProcedure.getId())) {
                deleteList.add(existingProcedure.getId());
            }
        }

        // 3. 检查和处理删除逻辑
        if (!CollectionUtils.isEmpty(deleteList)) {
            List<Integer> cannotDeleteList = new ArrayList<>();

            // 检查每个待删除的工序是否关联了工单
            for (Integer craftProcedureId : deleteList) {
                Boolean isRelatedToWorkOrder = craftProcedureService.checkCraftProcedureBeforeDelete(craftProcedureId);
                if (isRelatedToWorkOrder) {
                    cannotDeleteList.add(craftProcedureId);
                }
            }

            // 4. 如果存在关联工单的工序，抛出异常
            if (!CollectionUtils.isEmpty(cannotDeleteList)) {
                // 构建包含工序名称的错误信息
                List<String> procedureNames = cannotDeleteList.stream()
                        .map(id -> existingProcedureMap.get(id).getProcedureName())
                        .collect(Collectors.toList());

                String errorMessage = String.join("、", procedureNames) + "工序关联了工单，不可删除";
                throw new ResponseException(errorMessage);
            }

            // 5. 执行删除操作（未关联工单的工序）
            for (Integer craftProcedureId : deleteList) {
                craftProcedureService.removeEntityById(craftProcedureId, false);
            }
        }
        // ======================== 删除逻辑结束 ========================

        if (CollectionUtils.isEmpty(craftRoute)) {
            return;
        }

        // 6. 分类处理：新增和更新
        List<CraftProcedureEntity> toInsert = new ArrayList<>();    // 需要新增的
        List<CraftProcedureEntity> toUpdate = new ArrayList<>();    // 需要更新的

        // 先收集所有新增工序的信息
        List<CraftProcedureUpdateDTO> newProcedures = new ArrayList<>();
        for (CraftProcedureUpdateDTO procedureDTO : craftRoute) {
            if (procedureDTO.getId() == null || !existingProcedureMap.containsKey(procedureDTO.getId())) {
                newProcedures.add(procedureDTO);
            }
        }

        // 检查同一批次内的新增工序是否有同名情况
        Map<String, Integer> newProcedureNameCountMap = new HashMap<>();
        for (CraftProcedureUpdateDTO procedureDTO : newProcedures) {
            String procedureName = procedureDTO.getProcedureName();
            newProcedureNameCountMap.put(procedureName, newProcedureNameCountMap.getOrDefault(procedureName, 0) + 1);
        }

        // 查询所有有lineModelId的工作中心，用于后续处理
        List<WorkCenterEntity> allWorkCenters = workCenterService.lambdaQuery()
                .isNotNull(WorkCenterEntity::getLineModelId)
                .list();

        for (CraftProcedureUpdateDTO procedureDTO : craftRoute) {
            CraftProcedureEntity procedureEntity = JacksonUtil.convertObject(procedureDTO, CraftProcedureEntity.class);

            // ========== 新增：通过产线ID刷新工作中心 ==========
            if (procedureEntity.getLineModelId() != null) {
                // 根据lineModelId查询对应的工作中心
                List<WorkCenterEntity> matchedWorkCenters = new ArrayList<>();
                if (!CollectionUtils.isEmpty(allWorkCenters)) {
                    for (WorkCenterEntity workCenter : allWorkCenters) {
                        if (StringUtils.isNotBlank(workCenter.getLineModelId())) {
                            // 将工作中心的lineModelId分割成列表
                            List<String> workCenterLineModelIds = Arrays.stream(workCenter.getLineModelId().split(","))
                                    .filter(StringUtils::isNotBlank)
                                    .map(String::trim)
                                    .toList();

                            // 判断是否包含当前产线ID
                            if (workCenterLineModelIds.contains(String.valueOf(procedureEntity.getLineModelId()))) {
                                matchedWorkCenters.add(workCenter);
                            }
                        }
                    }
                }

                // 更新工作中心信息
                if (!CollectionUtils.isEmpty(matchedWorkCenters)) {
                    String workCenterIds = matchedWorkCenters.stream()
                            .map(wc -> String.valueOf(wc.getId()))
                            .collect(Collectors.joining(","));
                    String workCenterNames = matchedWorkCenters.stream()
                            .map(WorkCenterEntity::getName)
                            .collect(Collectors.joining(","));

                    procedureEntity.setWorkCenterIds(workCenterIds);
                    procedureEntity.setWorkCenterNames(workCenterNames);
                    // 同步更新DTO
                    procedureDTO.setWorkCenterIds(workCenterIds);
                    procedureDTO.setWorkCenterNames(workCenterNames);
                }
            }
            // ========== 刷新工作中心结束 ==========

            if (procedureDTO.getId() != null && existingProcedureMap.containsKey(procedureDTO.getId())) {
                // 更新现有工序
                procedureEntity.setId(procedureDTO.getId());
                procedureEntity.setCraftId(craftId);
                procedureEntity.setUpdateTime(new Date());
                // 保留原有的创建时间
                CraftProcedureEntity existing = existingProcedureMap.get(procedureDTO.getId());
                procedureEntity.setCreateTime(existing.getCreateTime());

                toUpdate.add(procedureEntity);
            } else {
                // 新增工序
                procedureEntity.setId(null);  // 确保为新增
                procedureEntity.setCraftId(craftId);
                procedureEntity.setCreateTime(new Date());
                procedureEntity.setUpdateTime(new Date());

                String procedureName = procedureEntity.getProcedureName();
                if (newProcedureNameCountMap.get(procedureName) > 1) {
                    // 当前批次内有同名工序，直接生成新名称
                    procedureEntity.setProcedureName(codeFactory.getProcedureNumber(craftId, procedureName));
                } else {
                    // 当前批次内无同名工序，检查数据库中是否存在同名工序
                    CraftProcedureEntity one = craftProcedureService.lambdaQuery()
                            .eq(CraftProcedureEntity::getCraftId, craftId)
                            .eq(CraftProcedureEntity::getProcedureName, procedureName)
                            .one();
                    if (one != null) {
                        procedureEntity.setProcedureName(codeFactory.getProcedureNumber(craftId, procedureName));
                    }
                }

                toInsert.add(procedureEntity);
            }
        }

        // 7. 执行数据库操作
        // 新增操作
        if (!toInsert.isEmpty()) {
            craftProcedureService.saveBatch(toInsert);
            // 【新增】为新创建的工序添加控制配置（仅当工序控制配置为空时才添加）
            // 建立identifyCode -> CraftProcedureUpdateDTO 的映射，用于判断是否有控制配置
            Map<String, CraftProcedureUpdateDTO> craftRouteMap = craftRoute.stream()
                    .filter(dto -> StringUtils.isNotBlank(dto.getIdentifyCode()))
                    .collect(Collectors.toMap(CraftProcedureUpdateDTO::getIdentifyCode, dto -> dto, (a, b) -> a));

            for (CraftProcedureEntity craftProcedure : toInsert) {
                // 通过identifyCode找到对应的DTO
                CraftProcedureUpdateDTO matchingDTO = craftRouteMap.get(craftProcedure.getIdentifyCode());
                // 只有当工序控制配置为空时才添加默认配置
                if (matchingDTO == null || matchingDTO.getCraftProcedureControllerConfig() == null) {
                    procedureControllerConfigService.saveConfig(craftProcedure.getId());
                }
            }
        }

        // 更新操作
        if (!toUpdate.isEmpty()) {
            craftProcedureService.updateBatchById(toUpdate);
            // 删除扫描器缓存
            toUpdate.forEach(craftProcedureService::deleteScannerRedis);
        }

        // 8. 合并所有工序列表，用于后续处理
        List<CraftProcedureEntity> allProcedures = new ArrayList<>();
        allProcedures.addAll(toInsert);
        allProcedures.addAll(toUpdate);

        // 9. 构建路线图关系
        if (!allProcedures.isEmpty()) {
            setProcedureRelations(allProcedures);
            craftProcedureService.updateBatchById(allProcedures);
        }

        //10. 校验工序物料是否是bom里的子物料
        if (!craftUpdateAllDTO.getIsTemplate()) {
            BomEntity procedureMaterialByMaterialCode = this.getProcedureMaterialByMaterialCode(craftUpdateAllDTO.getMaterialCode(), null, craftUpdateAllDTO.getProductionState());
            List<Integer> ids = allProcedures.stream().map(CraftProcedureEntity::getId).collect(Collectors.toList());
            List<CraftProcedureEntity> notInParams = craftProcedureService.lambdaQuery()
                    .eq(CraftProcedureEntity::getCraftId, craftId)
                    .notIn(CraftProcedureEntity::getId, ids)
                    .list();

            notInParams.addAll(allProcedures);

            // 收集所有工序的物料信息
            List<String> allProcedureMaterialCodes = new ArrayList<>();
            for (CraftProcedureEntity entity : notInParams) {
                List<String> procedureMaterialCodes = procedureMaterialService.lambdaQuery()
                        .eq(ProcedureMaterialEntity::getProcedureId, entity.getId())
                        .list().stream()
                        .map(ProcedureMaterialEntity::getMaterialCode)
                        .toList();
                allProcedureMaterialCodes.addAll(procedureMaterialCodes);
            }

            // 判断BOM和工序物料的情况
            boolean hasBomMaterials = procedureMaterialByMaterialCode != null
                    && !CollectionUtils.isEmpty(procedureMaterialByMaterialCode.getBomRawMaterialEntities());
            boolean hasProcedureMaterials = !CollectionUtils.isEmpty(allProcedureMaterialCodes);

            // 情况1：BOM为空但工序物料不为空 -> 报错
            if (!hasBomMaterials && hasProcedureMaterials) {
                throw new ResponseException(RespCodeEnum.MATERIAL_CODE_NOT_SUB);
            }

            // 情况2：BOM不为空且工序物料不为空 -> 执行校验
            if (hasBomMaterials && hasProcedureMaterials) {
                List<BomRawMaterialEntity> bomRawMaterialEntities = procedureMaterialByMaterialCode.getBomRawMaterialEntities();
                Set<String> bomMaterials = bomRawMaterialEntities.stream()
                        .map(BomRawMaterialEntity::getCode)
                        .collect(Collectors.toSet());

                // 遍历工序，发现不合法的物料立即抛出异常
                for (CraftProcedureEntity entity : notInParams) {
                    Set<String> procedureMaterialCodes = procedureMaterialService.lambdaQuery()
                            .eq(ProcedureMaterialEntity::getProcedureId, entity.getId())
                            .list().stream()
                            .map(ProcedureMaterialEntity::getMaterialCode)
                            .collect(Collectors.toSet());

                    // 找出不在BOM中的物料编码
                    Set<String> invalidMaterialCodes = procedureMaterialCodes.stream()
                            .filter(code -> !bomMaterials.contains(code))
                            .collect(Collectors.toSet());

                    // 如果存在不合法的物料，立即抛出异常
                    if (!invalidMaterialCodes.isEmpty()) {
                        String invalidInfo = entity.getProcedureName() + "(" + String.join("、", invalidMaterialCodes) + ")";
                        throw new ResponseException(RespCodeEnum.MATERIAL_CODE_NOT_SUB_OF_MAIN_IN_OPERATION.fmtDes(invalidInfo));
                    }
                }
            }

            // 情况3：BOM为空且工序物料为空 或 BOM不为空但工序物料为空 -> 不做任何处理
        }

        // 11. 保存工序配置
        for (CraftProcedureEntity craftProcedure : allProcedures) {
            CraftProcedureUpdateDTO matchingDTO = craftRoute.stream()
                    .filter(dto -> Objects.equals(dto.getIdentifyCode(), craftProcedure.getIdentifyCode()))
                    .findFirst()
                    .orElse(null);

            if (matchingDTO != null) {
                try {
                    saveProcedureConfigurations(craftId, craftProcedure.getId(), matchingDTO);
                } catch (Exception e) {
                    log.error("保存工序配置失败，craftProcedureId: {}", craftProcedure.getId(), e);
                    throw new ResponseException("保存工序配置失败: " + e);
                }
            }
        }
    }


    /**
     * 保存工序配置
     */
    private void saveProcedureConfigurations(Integer craftId, Integer craftProcedureId, CraftProcedureUpdateDTO procedureDTO) {
        if (procedureDTO == null) {
            return;
        }
            // 1、保存工序物料 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getProcedureMaterialList() != null) {
                // 1.1 先删除该工序下的所有旧工序物料数据
                procedureMaterialService.lambdaUpdate().eq(ProcedureMaterialEntity::getProcedureId, craftProcedureId).remove();

                // 1.2 如果有新数据，则插入新的工序物料数据
                if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureMaterialList())) {
                    List<ProcedureMaterialEntity> materialEntityList = procedureDTO.getProcedureMaterialList()
                            .stream()
                            .map(material -> {
                                // 重新设置关联关系，确保与当前工序关联
                                material.setProcedureId(craftProcedureId);
                                material.setCraftId(craftId);
                                // 清除原有ID，确保是新增操作
                                material.setId(null);
                                return material;
                            })
                            .collect(Collectors.toList());

                    procedureMaterialService.saveBatch(materialEntityList);
                }
            }

            // 2. 保存工序用料 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getProcedureMaterialUsedList() != null) {
                // 2.1 先删除该工序下的所有旧工序用料数据
                procedureMaterialUsedService.lambdaUpdate().eq(ProcedureMaterialUsedEntity::getProcedureId, craftProcedureId).remove();
                // 2.2 如果有新数据，则插入新的工序用料数据
                if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureMaterialUsedList())) {
                    // 获取工序信息用于设置关联关系
                    CraftProcedureEntity craftProcedure = craftProcedureService.getById(craftProcedureId);
                    if (craftProcedure == null) {
                        throw new ResponseException("找不到工序信息，craftProcedureId: " + craftProcedureId);
                    }

                    // 处理物料信息映射
                    List<String> materialCodes = procedureDTO.getProcedureMaterialUsedList()
                            .stream()
                            .map(CraftProcedureMaterialUsedDTO::getMaterialCode)
                            .distinct()
                            .collect(Collectors.toList());

                    Map<String, MaterialEntity> materialCodeMap = materialService.lambdaQuery()
                            .in(MaterialEntity::getCode, materialCodes)
                            .list()
                            .stream()
                            .collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));

                    // 构建新的工序用料数据
                    List<ProcedureMaterialUsedEntity> materialUsedEntityList = procedureDTO.getProcedureMaterialUsedList()
                            .stream()
                            .map(unit -> {
                                String materialCode = unit.getMaterialCode();
                                MaterialEntity material = materialCodeMap.get(materialCode);
                                if (material == null) {
                                    throw new ResponseException("找不到物料: " + materialCode);
                                }

                                return ProcedureMaterialUsedEntity.builder()
                                        .id(null)
                                        .materialCode(materialCode)
                                        .materialName(material.getName())
                                        .unit(StringUtils.isNotBlank(unit.getUnit()) ? unit.getUnit() : material.getUnit())
                                        .number(unit.getNumber())
                                        .dataSource(CraftProcedureMaterialDataSourceEnum.MATERIAL.getCode())
                                        .extend(unit.getExtend())
                                        .extend2(unit.getExtend2())
                                        .extend3(unit.getExtend3())
                                        .extend4(unit.getExtend4())
                                        .extend5(unit.getExtend5())
                                        // 设置关联关系
                                        .craftId(craftProcedure.getCraftId())
                                        .procedureId(craftProcedureId)
                                        // 确保是新增操作
                                        .id(null)
                                        .build();
                            })
                            .collect(Collectors.toList());

                    // 批量插入新数据
                    procedureMaterialUsedService.saveBatch(materialUsedEntityList);
                }
            }

            // 3. 保存工序设备类型 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getProcedureDeviceList() != null) {
                // 3.1 先删除该工序下的所有旧工序设备类型数据
                procedureDeviceTypeService.lambdaUpdate()
                        .eq(ProcedureDeviceTypeEntity::getProcedureId, craftProcedureId)
                        .remove();

                // 3.2 如果有新数据，则插入新的工序设备类型数据
                if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureDeviceList())) {
                    CraftProcedureDeviceTypeBatchUpsertDTO deviceDTO = new CraftProcedureDeviceTypeBatchUpsertDTO();
                    deviceDTO.setCraftProcedureId(craftProcedureId);
                    deviceDTO.setConfigUnits(procedureDTO.getProcedureDeviceList());
                    // 设置id为null
                    deviceDTO.getConfigUnits().forEach(unit -> unit.setId(null));
                    craftProcedureService.batchUpsertDeviceType(deviceDTO);
                }
            }

            // 4. 保存工艺参数 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getCraftParameterList() != null) {
                // 4.1 先删除该工序下的所有旧工艺参数数据
                processParameterConfigService.lambdaUpdate()
                        .eq(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureId)
                        .remove();

                // 4.2 如果有新数据，则插入新的工艺参数数据
                if (CollectionUtils.isNotEmpty(procedureDTO.getCraftParameterList())) {
                    CraftProcedureProcessParameterConfigBatchUpsertDTO parameterDTO = new CraftProcedureProcessParameterConfigBatchUpsertDTO();
                    parameterDTO.setCraftProcedureId(craftProcedureId);
                    parameterDTO.setConfigUnits(procedureDTO.getCraftParameterList());
                    // 设置 parameterDTO 中 configUnits 中的数据的 id 为 null
                    parameterDTO.getConfigUnits().forEach(unit -> unit.setId(null));
                    craftProcedureService.batchUpsertProcessParameterConfig(parameterDTO);
                }
            }

            // 5. 保存工序工时 -- 如果为 null，不做任何操作
            if (procedureDTO.getCraftProcedureWorkHour() != null) {
                CraftProcedureWorkHourBatchUpdateDTO workHourDTO = new CraftProcedureWorkHourBatchUpdateDTO();

                CraftProcedureWorkHourUpdateDTO workHour = procedureDTO.getCraftProcedureWorkHour();
                workHour.setCraftProcedureId(craftProcedureId);

                workHourDTO.setUpdates(Arrays.asList(workHour));
                craftProcedureService.batchUpsertWorkHour(workHourDTO);
            }

            // 6. 保存工序附件 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getProcedureFileList() != null) {
                // 获取当前工序信息
                CraftProcedureEntity craftProcedureEntity = craftProcedureService.getById(craftProcedureId);
                if (craftProcedureEntity == null) {
                    throw new ResponseException("找不到工序信息，craftProcedureId: " + craftProcedureId);
                }

                // 设置附件列表和必要的更新信息
                craftProcedureEntity.setFileList(procedureDTO.getProcedureFileList());
                craftProcedureEntity.setUpdateTime(new Date());
                // 这里可能需要设置updateBy，如果有当前用户信息的话
                 craftProcedureEntity.setUpdateBy(userAuthenService.getUsername());

                // 调用updateProcedureFile方法，实现删除旧数据，插入新数据
                craftProcedureService.updateProcedureFile(craftProcedureEntity);
            }

            // 7. 保存工序检验项 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getProcedureInspectionConfigList() != null) {
                saveProcedureInspectionConfigs(craftId, craftProcedureId, procedureDTO.getProcedureInspectionConfigList());
            }

            // 8. 保存工序控制配置 -- 如果为 null，不做任何操作
            if (procedureDTO.getCraftProcedureControllerConfig() != null) {
                CraftProcedureControllerConfigBatchUpdateDTO controllerDTO = new CraftProcedureControllerConfigBatchUpdateDTO();

                CraftProcedureControllerConfigUpdateDTO controllerConfig = procedureDTO.getCraftProcedureControllerConfig();
                controllerConfig.setCraftProcedureId(craftProcedureId);

                controllerDTO.setUpdates(Arrays.asList(controllerConfig));
                craftProcedureService.batchUpsertControllerConfig(controllerDTO);
            }

            // 9. 保存工序工装 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getCraftProcedureProcessAssemblyList() != null) {
                // 9.1 先删除该工序下的所有旧工序工装数据
                procedureProcessAssemblyService.lambdaUpdate()
                        .eq(ProcedureProcessAssemblyEntity::getProcedureId, craftProcedureId)
                        .remove();

                // 9.2 如果有新数据，则插入新的工序工装数据
                if (CollectionUtils.isNotEmpty(procedureDTO.getCraftProcedureProcessAssemblyList())) {
                    CraftProcedureProcessAssemblyBatchUpsertDTO assemblyDTO = new CraftProcedureProcessAssemblyBatchUpsertDTO();
                    assemblyDTO.setCraftProcedureId(craftProcedureId);
                    assemblyDTO.setConfigUnits(procedureDTO.getCraftProcedureProcessAssemblyList());
                    // 9.3 设置 assemblyDTO 中 configUnits 中的数据的 id 为 null
                    procedureDTO.getCraftProcedureProcessAssemblyList().forEach(unit -> unit.setId(null));
                    craftProcedureService.batchUpsertProcessAssembly(assemblyDTO);
                }
            }

            // 10. 保存工序质检方案 -- 如果为 null，不做任何操作
            if (procedureDTO.getCraftProcedureDefectScheme() != null) {
                CraftProcedureDefectSchemeBatchUpdateDTO defectDTO = new CraftProcedureDefectSchemeBatchUpdateDTO();

                CraftProcedureDefectSchemeUpdateDTO defectScheme = procedureDTO.getCraftProcedureDefectScheme();
                defectScheme.setCraftProcedureId(craftProcedureId);

                defectDTO.setUpdates(Arrays.asList(defectScheme));
                craftProcedureService.batchUpsertDefectScheme(defectDTO);
            }

            // 11. 保存工序维修方案 -- 如果为 null，不做任何操作
            if (procedureDTO.getCraftProcedureMaintainScheme() != null) {
                CraftProcedureMaintainSchemeBatchUpdateDTO maintainDTO = new CraftProcedureMaintainSchemeBatchUpdateDTO();

                CraftProcedureMaintainSchemeUpdateDTO maintainScheme = procedureDTO.getCraftProcedureMaintainScheme();
                maintainScheme.setCraftProcedureId(craftProcedureId);

                maintainDTO.setUpdates(Arrays.asList(maintainScheme));
                craftProcedureService.batchUpsertMaintainScheme(maintainDTO);
            }

            // 12. 保存工序人力 -- 如果为 null，不做任何操作；如果为空列表，删除所有旧数据
            if (procedureDTO.getCraftProcedurePostList() != null) {
                // 12.1 先删除该工序下的所有旧工序人力数据
                procedurePostService.lambdaUpdate()
                        .eq(ProcedurePostEntity::getProcedureId, craftProcedureId)
                        .remove();

                // 12.2 如果有新数据，则插入新的工序人力数据
                if (CollectionUtils.isNotEmpty(procedureDTO.getCraftProcedurePostList())) {
                    CraftProcedurePostBatchUpsertDTO postDTO = new CraftProcedurePostBatchUpsertDTO();
                    postDTO.setCraftProcedureId(craftProcedureId);
                    postDTO.setConfigUnits(procedureDTO.getCraftProcedurePostList());
                    // 设置id为null
                    procedureDTO.getCraftProcedurePostList().forEach(unit -> unit.setId(null));
                    craftProcedureService.batchUpsertPost(postDTO);
                }
            }


    }

    /**
     * 清理缓存
     */
    private void clearCache(Integer craftId) {
        // 刷新生效工艺
        this.refreshReleasedCraft(Collections.singletonList(craftId));

        // 删除缓存
        redisTemplate.delete(RedisKeyPrefix.SCANNER_LAST_PROCEDURES);

        // 删除工序相关缓存
        LambdaQueryWrapper<CraftProcedureEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(CraftProcedureEntity::getCraftId, craftId);
        List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.list(qw);
        for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntityList) {
            redisTemplate.delete(RedisKeyPrefix.SCANNER_PROCEDURE_CONTROLLER_CONFIG + craftProcedureEntity.getId());
        }

        // 发送kafka消息
        CraftEntity entity = getById(craftId);
        if (entity != null) {
            boolean isTemplate = Optional.ofNullable(entity.getIsTemplate()).orElse(false);
            if (!isTemplate) {
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_UPDATE_MESSAGE);
                applicationContext.publishEvent(new MaterialHaveReleasedStateCraftEvent(this, entity));
            } else {
                messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CRAFT_TEMPLATE_UPDATE_MESSAGE);
            }
        }
    }


    private void saveProcedureInspectionConfigs(Integer craftId, Integer craftProcedureId, List<ProcedureInspectionConfigEntity> inspectionConfigList) {

        // 如果为空列表，删除所有旧数据
        if (CollectionUtils.isEmpty(inspectionConfigList)) {
            procedureInspectionConfigService.lambdaUpdate()
                    .eq(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureId)
                    .remove();
            return;
        }

        // 获取现有检验项
        List<ProcedureInspectionConfigEntity> existingConfigs =
                procedureInspectionConfigService.getProcedureInspectionConfigEntities(craftProcedureId);

        // 找出要删除的检验项（现有但不在入参中的）
        List<Integer> inputConfigIds = inspectionConfigList.stream()
                .map(ProcedureInspectionConfigEntity::getId)
                .filter(Objects::nonNull)
                .toList();

        List<Integer> configsToDelete = existingConfigs.stream()
                .map(ProcedureInspectionConfigEntity::getId)
                .filter(id -> !inputConfigIds.contains(id))
                .collect(Collectors.toList());

        // 删除不需要的检验项
        if (!CollectionUtils.isEmpty(configsToDelete)) {
            procedureInspectionConfigService.removeByIds(configsToDelete);
        }

        String username = userAuthenService.getUsername();
        Date now = new Date();
        // 处理更新和新增
        inspectionConfigList.forEach(config -> {
            config.setCraftId(craftId);
            config.setCraftProcedureId(craftProcedureId);
            config.setUpdateBy(username);
            config.setUpdateTime(now);
            if (config.getId() == null) {
                // 新增
                config.setCreateBy(username);
                config.setCreateTime(now);
                procedureInspectionConfigService.saveProcedureInspectionConfig(config);
            } else {
                // 更新
                procedureInspectionConfigService.updateProcedureInspectionConfig(config);
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer insertCraftAll(CraftInsertAllDTO insertAllDTO, String username) {

        if (insertAllDTO == null) {
            throw new ResponseException("请求参数不能为空");
        }

        // 1. 格式化基础数据
        CraftUpsertDTO craftUpsertDTO = JacksonUtil.convertObject(insertAllDTO, CraftUpsertDTO.class);

        // 处理工艺路线数据转换
        if (CollectionUtils.isNotEmpty(insertAllDTO.getCraftRoute())) {
            List<CraftProcedureUpsertDTO> procedures = JacksonUtil.convertArray(
                    insertAllDTO.getCraftRoute(),
                    CraftProcedureUpsertDTO.class
            );
            craftUpsertDTO.setCraftProcedures(procedures);
        }

        // 应用现有的格式化逻辑
        List<CraftUpsertDTO> crafts = Collections.singletonList(craftUpsertDTO);
        if (!insertAllDTO.getIsTemplate()) {
            formatBaseInfo(crafts);
        }
        formatProcedure(crafts);

        // 2. 通过JacksonUtil转换数据为CraftEntity，补充缺失字段
        CraftEntity craft = JacksonUtil.convertObject(crafts.get(0), CraftEntity.class);

        // 处理编码生成逻辑
        if (StringUtils.isBlank(insertAllDTO.getOriginCode()) && Objects.nonNull(insertAllDTO.getNumberRuleId())) {
            // originCode为空且有numberRuleId时，不设置craftCode，让saveEntity方法通过编码规则生成
            craft.setNumberRuleId(insertAllDTO.getNumberRuleId());
            craft.setCraftCode(null); // 确保为空，让saveEntity生成
        } else {
            // 其他情况按原逻辑处理
            craft.setCraftCode(craftUpsertDTO.buildCraftCode());
        }

        // 补充审计字段
        Date now = new Date();
        craft.setCreateTime(now);
        craft.setUpdateTime(now);
        craft.setCreateBy(username);
        craft.setUpdateBy(username);

        // 3. 保存基本信息
        saveEntity(craft);
        Integer craftId = craft.getCraftId();

        // 如果是工艺模板，则执行物料绑定
        if (insertAllDTO.getIsTemplate()) {
            // 构建CraftBindMaterialDTO - 使用生成后的实际编码
            String actualOriginCode = craft.getOriginCode(); // 使用生成后的originCode
            CraftBindMaterialDTO bindMaterialDTO = CraftBindMaterialDTO.builder()
                    .craftCode(actualOriginCode + Constant.LEFT_BRACKET + insertAllDTO.getCraftVersion() + Constant.RIGHT_BRACKET)
                    .materialCodes(insertAllDTO.getCraftTempMaterialCodes())
                    .build();

            // 执行物料绑定
            this.bindMaterial(bindMaterialDTO);
        }

        // 4. 保存工艺路线
        List<CraftProcedureUpsertDTO> craftProcedures = crafts.get(0).getCraftProcedures();
        if (CollectionUtils.isNotEmpty(craftProcedures)) {
            List<CraftProcedureEntity> craftProcedureEntities = JacksonUtil.convertArray(
                    craftProcedures,
                    CraftProcedureEntity.class
            );

            // 补充关联字段和审计字段
            craftProcedureEntities.forEach(e -> {
                e.setCraftId(craftId);
                e.setCreateTime(now);
                e.setUpdateTime(now);
                e.setCreateBy(username);
                e.setUpdateBy(username);
            });

            // 保存工艺工序前，检查并处理同名工序
            // 1. 先检查当前批次内是否有同名工序
            Map<String, Integer> procedureNameCountMap = new HashMap<>();
            for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
                String procedureName = craftProcedureEntity.getProcedureName();
                procedureNameCountMap.put(procedureName, procedureNameCountMap.getOrDefault(procedureName, 0) + 1);
            }

            // 2. 处理当前批次内的同名工序
            for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
                String procedureName = craftProcedureEntity.getProcedureName();
                if (procedureNameCountMap.get(procedureName) > 1) {
                    // 当前批次内有同名工序，直接生成新名称
                    craftProcedureEntity.setProcedureName(codeFactory.getProcedureNumber(craftId, procedureName));
                }
            }

            // 保存工艺工序
            craftProcedureService.saveBatch(craftProcedureEntities);

            // 5. 构建路线图
            setProcedureRelations(craftProcedureEntities);
            craftProcedureService.updateBatchById(craftProcedureEntities);

            // 6. 校验工序物料是否是bom里的子物料
            if (!insertAllDTO.getIsTemplate()) {
                BomEntity procedureMaterialByMaterialCode = this.getProcedureMaterialByMaterialCode(insertAllDTO.getMaterialCode(), null, insertAllDTO.getProductionState());

                // 收集所有工序的物料信息
                List<String> allProcedureMaterialCodes = new ArrayList<>();
                for (CraftProcedureInsertDTO procedureDTO : insertAllDTO.getCraftRoute()) {
                    if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureMaterialList())) {
                        List<String> procedureMaterialCodes = procedureDTO.getProcedureMaterialList()
                                .stream()
                                .map(ProcedureMaterialEntity::getMaterialCode)
                                .collect(Collectors.toList());
                        allProcedureMaterialCodes.addAll(procedureMaterialCodes);
                    }
                }

                // 判断BOM和工序物料的情况
                boolean hasBomMaterials = procedureMaterialByMaterialCode != null
                        && !CollectionUtils.isEmpty(procedureMaterialByMaterialCode.getBomRawMaterialEntities());
                boolean hasProcedureMaterials = !CollectionUtils.isEmpty(allProcedureMaterialCodes);

                // 情况1：BOM为空但工序物料不为空 -> 报错
                if (!hasBomMaterials && hasProcedureMaterials) {
                    throw new ResponseException(RespCodeEnum.MATERIAL_CODE_NOT_SUB);
                }

                // 情况2：BOM不为空且工序物料不为空 -> 执行校验
                if (hasBomMaterials && hasProcedureMaterials) {
                    List<BomRawMaterialEntity> bomRawMaterialEntities = procedureMaterialByMaterialCode.getBomRawMaterialEntities();
                    Set<String> bomMaterials = bomRawMaterialEntities.stream()
                            .map(BomRawMaterialEntity::getCode)
                            .collect(Collectors.toSet());

                    // 遍历工序，发现不合法的物料立即抛出异常
                    for (int i = 0; i < craftProcedureEntities.size() && i < insertAllDTO.getCraftRoute().size(); i++) {
                        CraftProcedureEntity entity = craftProcedureEntities.get(i);
                        CraftProcedureInsertDTO procedureDTO = insertAllDTO.getCraftRoute().get(i);

                        if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureMaterialList())) {
                            Set<String> procedureMaterialCodes = procedureDTO.getProcedureMaterialList()
                                    .stream()
                                    .map(ProcedureMaterialEntity::getMaterialCode)
                                    .collect(Collectors.toSet());

                            // 找出不在BOM中的物料编码
                            Set<String> invalidMaterialCodes = procedureMaterialCodes.stream()
                                    .filter(code -> !bomMaterials.contains(code))
                                    .collect(Collectors.toSet());

                            // 如果存在不合法的物料，立即抛出异常
                            if (!invalidMaterialCodes.isEmpty()) {
                                String invalidInfo = entity.getProcedureName() + "(" + String.join("、", invalidMaterialCodes) + ")";
                                throw new ResponseException(RespCodeEnum.MATERIAL_CODE_NOT_SUB_OF_MAIN_IN_OPERATION.fmtDes(invalidInfo));
                            }
                        }
                    }
                }

                // 情况3：BOM为空且工序物料为空 或 BOM不为空但工序物料为空 -> 不做任何处理
            }

            // 7. 保存工序配置 - 直接保存用户提供的完整配置
            for (int i = 0; i < craftProcedureEntities.size() && i < insertAllDTO.getCraftRoute().size(); i++) {
                CraftProcedureEntity craftProcedure = craftProcedureEntities.get(i);
                CraftProcedureInsertDTO originalDTO = insertAllDTO.getCraftRoute().get(i);

                // 直接保存用户提供的详细配置，不需要其他额外操作
                insertProcedureConfigurations(craftId, craftProcedure.getId(), originalDTO, username);
            }
        }

        return craftId;
    }

    /**
     * 新增工序配置 - 纯插入操作，不删除任何数据
     */
    private void insertProcedureConfigurations(Integer craftId, Integer craftProcedureId,
                                               CraftProcedureInsertDTO procedureDTO,
                                               String username) {
        if (procedureDTO == null) {
            return;
        }

        try {
            Date now = new Date();

            // 1. 保存工序物料 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureMaterialList())) {
                List<ProcedureMaterialEntity> materialEntityList = procedureDTO.getProcedureMaterialList()
                        .stream()
                        .map(material -> {
                            // 设置关联关系
                            material.setProcedureId(craftProcedureId);
                            material.setCraftId(craftId);
                            // 确保是新增操作
                            material.setId(null);
                            return material;
                        })
                        .collect(Collectors.toList());

                procedureMaterialService.saveBatch(materialEntityList);
            }

            // 2. 保存工序用料 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureMaterialUsedList())) {
                // 获取工序信息用于设置关联关系
                CraftProcedureEntity craftProcedure = craftProcedureService.getById(craftProcedureId);
                if (craftProcedure == null) {
                    throw new ResponseException("找不到工序信息，craftProcedureId: " + craftProcedureId);
                }

                // 处理物料信息映射
                List<String> materialCodes = procedureDTO.getProcedureMaterialUsedList()
                        .stream()
                        .map(CraftProcedureMaterialUsedDTO::getMaterialCode)
                        .distinct()
                        .collect(Collectors.toList());

                Map<String, MaterialEntity> materialCodeMap = materialService.lambdaQuery()
                        .in(MaterialEntity::getCode, materialCodes)
                        .list()
                        .stream()
                        .collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));

                // 构建新的工序用料数据
                List<ProcedureMaterialUsedEntity> materialUsedEntityList = procedureDTO.getProcedureMaterialUsedList()
                        .stream()
                        .map(unit -> {
                            String materialCode = unit.getMaterialCode();
                            MaterialEntity material = materialCodeMap.get(materialCode);
                            if (material == null) {
                                throw new ResponseException("找不到物料: " + materialCode);
                            }

                            return ProcedureMaterialUsedEntity.builder()
                                    .materialCode(materialCode)
                                    .materialName(material.getName())
                                    .unit(StringUtils.isNotBlank(unit.getUnit()) ? unit.getUnit() : material.getUnit())
                                    .number(unit.getNumber())
                                    .dataSource(CraftProcedureMaterialDataSourceEnum.MATERIAL.getCode())
                                    .extend(unit.getExtend())
                                    .extend2(unit.getExtend2())
                                    .extend3(unit.getExtend3())
                                    .extend4(unit.getExtend4())
                                    .extend5(unit.getExtend5())
                                    // 设置关联关系
                                    .craftId(craftProcedure.getCraftId())
                                    .procedureId(craftProcedureId)
                                    // 确保是新增操作
                                    .id(null)
                                    .build();
                        })
                        .collect(Collectors.toList());

                procedureMaterialUsedService.saveBatch(materialUsedEntityList);
            }

            // 3. 保存工序设备类型 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureDeviceList())) {
                CraftProcedureDeviceTypeBatchUpsertDTO deviceDTO = new CraftProcedureDeviceTypeBatchUpsertDTO();
                deviceDTO.setCraftProcedureId(craftProcedureId);
                deviceDTO.setConfigUnits(procedureDTO.getProcedureDeviceList());
                // 设置id为null
                deviceDTO.getConfigUnits().forEach(unit -> unit.setId(null));
                craftProcedureService.batchUpsertDeviceType(deviceDTO);
            }

            // 4. 保存工艺参数 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getCraftParameterList())) {
                CraftProcedureProcessParameterConfigBatchUpsertDTO parameterDTO = new CraftProcedureProcessParameterConfigBatchUpsertDTO();
                parameterDTO.setCraftProcedureId(craftProcedureId);
                parameterDTO.setConfigUnits(procedureDTO.getCraftParameterList());
                parameterDTO.getConfigUnits().forEach(unit -> unit.setId(null));
                craftProcedureService.batchUpsertProcessParameterConfig(parameterDTO);
            }

            // 5. 保存工序工时 - 直接插入
            if (procedureDTO.getCraftProcedureWorkHour() != null) {
                CraftProcedureWorkHourBatchUpdateDTO workHourDTO = new CraftProcedureWorkHourBatchUpdateDTO();
                CraftProcedureWorkHourUpdateDTO workHour = procedureDTO.getCraftProcedureWorkHour();
                workHour.setCraftProcedureId(craftProcedureId);
                workHourDTO.setUpdates(Arrays.asList(workHour));
                craftProcedureService.batchUpsertWorkHour(workHourDTO);
            }

            // 6. 保存工序附件 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureFileList())) {
                // 设置关联关系和审计字段
                procedureDTO.getProcedureFileList().forEach(file -> {
                    file.setProcedureId(craftProcedureId);
                    file.setId(null); // 确保是新增
                    file.setCreateBy(username);
                    file.setUpdateBy(username);
                    file.setCreateTime(now);
                    file.setUpdateTime(now);
                });

                // 直接保存附件列表
                procedureFileService.saveBatch(procedureDTO.getProcedureFileList());
            }

            // 7. 保存工序检验项 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getProcedureInspectionConfigList())) {
                procedureDTO.getProcedureInspectionConfigList().forEach(config -> {
                    config.setCraftId(craftId);
                    config.setCraftProcedureId(craftProcedureId);
                    config.setId(null); // 确保是新增
                    config.setCreateBy(username);
                    config.setUpdateBy(username);
                    config.setCreateTime(now);
                    config.setUpdateTime(now);
                    // 直接保存检验项
                    procedureInspectionConfigService.saveProcedureInspectionConfig(config);
                });
            }

            // 8. 保存工序控制配置 - 直接插入
            if (procedureDTO.getCraftProcedureControllerConfig() != null) {
                CraftProcedureControllerConfigBatchUpdateDTO controllerDTO = new CraftProcedureControllerConfigBatchUpdateDTO();
                CraftProcedureControllerConfigUpdateDTO controllerConfig = procedureDTO.getCraftProcedureControllerConfig();
                controllerConfig.setCraftProcedureId(craftProcedureId);
                controllerDTO.setUpdates(Arrays.asList(controllerConfig));
                craftProcedureService.batchUpsertControllerConfig(controllerDTO);
            }

            // 9. 保存工序工装 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getCraftProcedureProcessAssemblyList())) {
                CraftProcedureProcessAssemblyBatchUpsertDTO assemblyDTO = new CraftProcedureProcessAssemblyBatchUpsertDTO();
                assemblyDTO.setCraftProcedureId(craftProcedureId);
                assemblyDTO.setConfigUnits(procedureDTO.getCraftProcedureProcessAssemblyList());
                assemblyDTO.getConfigUnits().forEach(unit -> unit.setId(null));
                craftProcedureService.batchUpsertProcessAssembly(assemblyDTO);
            }

            // 10. 保存工序质检方案 - 直接插入
            if (procedureDTO.getCraftProcedureDefectScheme() != null) {
                CraftProcedureDefectSchemeBatchUpdateDTO defectDTO = new CraftProcedureDefectSchemeBatchUpdateDTO();
                CraftProcedureDefectSchemeUpdateDTO defectScheme = procedureDTO.getCraftProcedureDefectScheme();
                defectScheme.setCraftProcedureId(craftProcedureId);
                defectDTO.setUpdates(Arrays.asList(defectScheme));
                craftProcedureService.batchUpsertDefectScheme(defectDTO);
            }

            // 11. 保存工序维修方案 - 直接插入
            if (procedureDTO.getCraftProcedureMaintainScheme() != null) {
                CraftProcedureMaintainSchemeBatchUpdateDTO maintainDTO = new CraftProcedureMaintainSchemeBatchUpdateDTO();
                CraftProcedureMaintainSchemeUpdateDTO maintainScheme = procedureDTO.getCraftProcedureMaintainScheme();
                maintainScheme.setCraftProcedureId(craftProcedureId);
                maintainDTO.setUpdates(Arrays.asList(maintainScheme));
                craftProcedureService.batchUpsertMaintainScheme(maintainDTO);
            }

            // 12. 保存工序人力 - 直接插入
            if (CollectionUtils.isNotEmpty(procedureDTO.getCraftProcedurePostList())) {
                CraftProcedurePostBatchUpsertDTO postDTO = new CraftProcedurePostBatchUpsertDTO();
                postDTO.setCraftProcedureId(craftProcedureId);
                postDTO.setConfigUnits(procedureDTO.getCraftProcedurePostList());
                postDTO.getConfigUnits().forEach(unit -> unit.setId(null));
                craftProcedureService.batchUpsertPost(postDTO);
            }

        } catch (Exception e) {
            log.error("保存工序配置失败，craftProcedureId: {}", craftProcedureId, e);
            throw new ResponseException("保存工序配置失败: " + e);
        }
    }

    @Override
    public CraftInformationVO getCraftInformation(Integer craftId) {
        // 获取工艺基本信息
        CraftEntity craftEntity = this.getEntityById(craftId);

        // 获取工序列表
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.getProcedureList(craftId);

        // 为每个工序获取详细配置信息
        if (CollectionUtils.isNotEmpty(craftProcedureEntities)) {
            craftProcedureEntities = craftProcedureEntities.stream()
                    .map(craftProcedure -> craftProcedureService.getProcedureConfig(craftProcedure.getId()))
                    .collect(Collectors.toList());
        }

        // 组装成CraftInformationVO返回
        return CraftInformationVO.builder()
                .craftEntity(craftEntity)
                .craftProcedureEntities(craftProcedureEntities)
                .build();
    }

}



