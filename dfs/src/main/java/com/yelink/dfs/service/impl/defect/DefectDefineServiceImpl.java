package com.yelink.dfs.service.impl.defect;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.defect.DefectDefineStateEnum;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.constant.maintain.MaintainDefineStateEnum;
import com.yelink.dfs.constant.maintain.MaintainTypeDictEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.DefectMaintainEntity;
import com.yelink.dfs.entity.defect.DefectRecordEntity;
import com.yelink.dfs.entity.defect.DefectSchemeDetailEntity;
import com.yelink.dfs.entity.defect.dto.DefectAppointNoticeDTO;
import com.yelink.dfs.entity.defect.dto.DefectDefineExcelDTO;
import com.yelink.dfs.entity.defect.dto.DefectDefineImportDTO;
import com.yelink.dfs.entity.defect.dto.DefineBatchUpdateDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainSchemePadDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.ProcedureDefDefectDefineEntity;
import com.yelink.dfs.mapper.defect.DefectDefineMapper;
import com.yelink.dfs.mapper.maintain.MaintainDefineMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UniqueCodeGeneratorService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.defect.DefectMaintainService;
import com.yelink.dfs.service.defect.DefectRecordService;
import com.yelink.dfs.service.defect.DefectSchemeDetailService;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfs.service.maintain.MaintainDefineService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.product.ProcedureDefDefectDefineService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.NacosUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RegisterInfoTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.defect.DefectEnum;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.function.Function;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Slf4j
@Service
public class DefectDefineServiceImpl extends ServiceImpl<DefectDefineMapper, DefectDefineEntity> implements DefectDefineService {

    @Resource
    private SysUserService userService;
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    private DefectRecordService recordService;
    @Resource
    private DefectSchemeDetailService schemeDetailService;
    @Resource
    private MessagePushToKafkaService kafkaService;
    @Resource
    private DictService dictService;
    @Resource
    private DefectMaintainService defectMaintainService;
    @Resource
    private MaintainDefineMapper maintainDefineMapper;
    @Resource
    private MaintainFaultTypeDefineService maintainFaultTypeDefineService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private ProcedureDefDefectDefineService procedureDefDefectDefineService;
    @Resource
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Resource
    private MaintainDefineService maintainDefineService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private NumberRuleService numberRuleService;


    @Override
    public void defectAppointNotice(DefectAppointNoticeDTO params) {
        recordService.defectAppointNotice(params);
    }

    @Override
    public Page<DefectDefineEntity> getList(String defectName, String defectType, String start, String end, Integer current, Integer size, String states, String description, String maintainCodes, String maintainNames) {

        LambdaQueryWrapper<DefectDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end), DefectDefineEntity::getCreateTime, start, end)
                .like(StringUtils.isNotBlank(defectName), DefectDefineEntity::getDefectName, defectName)
                .like(StringUtils.isNotBlank(description), DefectDefineEntity::getDescription, description)
                .orderByDesc(DefectDefineEntity::getDefectId);
        //不良类型
        if (StringUtils.isNotBlank(defectType)) {
            List<DictEntity> dictEntities = dictService.lambdaQuery()
                    .eq(DictEntity::getType, DefectTypeDictEnum.DEFECT_TYPE.getCode())
                    .like(DictEntity::getName, defectType).list();
            if (!CollectionUtils.isEmpty(dictEntities)) {
                Set<String> collect = dictEntities.stream().map(DictEntity::getCode).collect(Collectors.toSet());
                wrapper.in(DefectDefineEntity::getDefectType, collect);
            } else {
                wrapper.isNull(DefectDefineEntity::getDefectId);
            }
        }
        //状态
        if (StringUtils.isNotBlank(states)) {
            List<Integer> processStatus = Arrays.stream(states.split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(DefectDefineEntity::getState, processStatus);
        }

        Set<Integer> maintainIdSet = new HashSet<>();
        // 维修代号
        if (StringUtils.isNotBlank(maintainCodes)) {
            List<MaintainDefineEntity> maintainCodeList = maintainDefineMapper.selectList(new LambdaQueryWrapper<MaintainDefineEntity>().like(MaintainDefineEntity::getMaintainCode, maintainCodes));
            if (!maintainCodeList.isEmpty()) {
                maintainIdSet.addAll(maintainCodeList.stream().map(MaintainDefineEntity::getMaintainId).collect(Collectors.toSet()));
            }
        }
        // 维修名称
        if (StringUtils.isNotBlank(maintainNames)) {
            List<MaintainDefineEntity> maintainNameList = maintainDefineMapper.selectList(new LambdaQueryWrapper<MaintainDefineEntity>().like(MaintainDefineEntity::getMaintainName, maintainNames));
            if (maintainIdSet.isEmpty() && !maintainNameList.isEmpty()) {
                maintainIdSet.addAll(maintainNameList.stream().map(MaintainDefineEntity::getMaintainId).collect(Collectors.toSet()));
            } else if (!maintainIdSet.isEmpty() && !maintainNameList.isEmpty()) {
                maintainIdSet.retainAll(maintainNameList.stream().map(MaintainDefineEntity::getMaintainId).collect(Collectors.toSet()));
            }
        }
        if (!maintainIdSet.isEmpty()) {
            List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.list(new LambdaQueryWrapper<DefectMaintainEntity>().in(DefectMaintainEntity::getMaintainId, maintainIdSet));
            if (defectMaintainEntityList.isEmpty()) {
                return new Page<>(current, size, 0);
            }
            wrapper.in(DefectDefineEntity::getDefectId, defectMaintainEntityList.stream().map(DefectMaintainEntity::getDefectId).collect(Collectors.toSet()));
        } else if ((!StringUtils.isEmpty(maintainCodes) || !StringUtils.isEmpty(maintainNames)) && maintainIdSet.isEmpty()) {
            return new Page<>(current, size, 0);
        }


        Page<DefectDefineEntity> page = new Page<>();
        if (current == null || size == null) {
            List<DefectDefineEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        List<DefectDefineEntity> records = page.getRecords();
        setNameByList(records);
        setMaintainByList(records);
        return page;
    }

    @Override
    public void setMaintainByList(List<DefectDefineEntity> defectDefineEntityList) {

        if (CollUtil.isEmpty(defectDefineEntityList)) {
            return;
        }
        List<Integer> maintainIds = null;
        StringBuilder maintainCodesSB = null;
        StringBuilder maintainNamesSB = null;
        for (DefectDefineEntity defineEntity : defectDefineEntityList) {
            List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByDefectId(defineEntity.getDefectId());
            maintainIds = new ArrayList<>();
            maintainCodesSB = new StringBuilder();
            maintainNamesSB = new StringBuilder();
            if (!defectMaintainEntityList.isEmpty()) {
                for (DefectMaintainEntity item : defectMaintainEntityList) {
                    MaintainDefineEntity maintainDefineEntity = maintainDefineMapper.selectById(item.getMaintainId());
                    if (maintainDefineEntity != null) {
                        maintainIds.add(maintainDefineEntity.getMaintainId());
                        maintainCodesSB.append(maintainDefineEntity.getMaintainCode()).append(",");
                        maintainNamesSB.append(maintainDefineEntity.getMaintainName()).append(",");
                    }
                }
                defineEntity.setMaintainIds(maintainIds);
                defineEntity.setMaintainCodes(maintainCodesSB.length() > 0 ? maintainCodesSB.substring(0, maintainCodesSB.length() - 1) : "");
                defineEntity.setMaintainNames(maintainNamesSB.length() > 0 ? maintainNamesSB.substring(0, maintainNamesSB.length() - 1) : "");
            }
        }
    }

    @Override
    public DefectDefineEntity getDetailById(Integer defectId) {
        DefectDefineEntity entity = this.getById(defectId);
        List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByDefectId(defectId);
        List<Integer> maintains = new ArrayList<>();
        StringBuilder maintainCodeNamesSB = new StringBuilder();
        if (!defectMaintainEntityList.isEmpty()) {
            for (DefectMaintainEntity item : defectMaintainEntityList) {
                MaintainDefineEntity maintainDefineEntity = maintainDefineMapper.selectById(item.getMaintainId());
                if (maintainDefineEntity != null) {
                    item.setMaintainCode(maintainDefineEntity.getMaintainCode());
                    item.setMaintainName(maintainDefineEntity.getMaintainName());
                    item.setMaintainType(maintainDefineEntity.getMaintainType());
                    item.setMaintainTypeName(maintainDefineEntity.getMaintainTypeName());
                    maintains.add(maintainDefineEntity.getMaintainId());
                    maintainCodeNamesSB.append(maintainDefineEntity.getMaintainCode()).append("-").append(maintainDefineEntity.getMaintainName()).append(",");
                }
            }
        }
        if (entity != null) {
            setNameByList(Stream.of(entity).collect(Collectors.toList()));
            entity.setDefectMaintainEntityList(defectMaintainEntityList);
            entity.setMaintainIds(maintains);
            entity.setMaintainCodeNames(maintainCodeNamesSB.length() > 0 ? maintainCodeNamesSB.substring(0, maintainCodeNamesSB.length() - 1) : "");
        }
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDefine(DefectDefineEntity entity) {
        // 不良定义编码生成逻辑调整
        Map<String, String> numberMap = new HashMap<>();
        numberMap.put("30", entity.getDefectType());

        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder()
                    .id(entity.getNumberRuleId())
                    .numberMap(numberMap);

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getDefectCode())) {
                Map<String, String> artificialMap = new HashMap<>(numberMap);
                artificialMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getDefectCode());
                ruleSeqBuilder.numberMap(artificialMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, DefectDefineEntity::getDefectCode);
            entity.setDefectCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getDefectCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 检查重复
                DefectDefineEntity defineEntity = getByCode(entity.getDefectCode());
                if (defineEntity != null) {
                    throw new ResponseException("编号重复");
                }
            }
        }

        entity.setState(DefectDefineStateEnum.CREATE.getCode());
        this.save(entity);
        // 保存 维修
        if (CollUtil.isNotEmpty(entity.getMaintainIds())) {
            defectMaintainService.saveByDefectId(entity.getDefectId(), entity.getMaintainIds());
        }
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_DEFINE_ADD_MESSAGE);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDefine(DefectDefineEntity entity) {
        String code = entity.getDefectCode();
        DefectDefineEntity defineEntity = getByCode(code);
        if (defineEntity != null && !defineEntity.getDefectId().equals(entity.getDefectId())) {
            throw new ResponseException("编号重复");
        }
        this.updateById(entity);
        // 保存 维修
        defectMaintainService.saveByDefectId(entity.getDefectId(), entity.getMaintainIds());

        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_DEFINE_UPDATE_MESSAGE);
    }

    private DefectDefineEntity getByCode(String defectCode) {
        LambdaQueryWrapper<DefectDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectDefineEntity::getDefectCode, defectCode);
        return this.getOne(wrapper);
    }

    @Override
    public List<DefectDefineEntity> getReleasedList(String defectCode, String defectName) {
        LambdaQueryWrapper<DefectDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectDefineEntity::getState, DefectDefineStateEnum.RELEASED.getCode());
        if (StringUtils.isNotBlank(defectCode)) {
            wrapper.like(DefectDefineEntity::getDefectCode, defectCode);
        }
        if (StringUtils.isNotBlank(defectName)) {
            wrapper.like(DefectDefineEntity::getDefectName, defectName);
        }
        List<DefectDefineEntity> list = this.list(wrapper);
        setNameByList(list);
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeDefineById(Integer defectId) {
        DefectDefineEntity entity = this.getById(defectId);
        if (entity == null) {
            return;
        }
        // 如果是生效状态的删除：需满足：无关联的工位质检-质检记录、工位质检方案、产品检验方案、工序定义
        if (entity.getState().equals(DefectDefineStateEnum.RELEASED.getCode())) {
            Long workOrderRecordCount = recordWorkOrderUnqualifiedService.lambdaQuery().eq(RecordWorkOrderUnqualifiedEntity::getDefectId, defectId).count();
            if (workOrderRecordCount > 0) {
                throw new ResponseException(RespCodeEnum.EXIST_RELATED_FAC_QUALITY_INSPECT_RECORD);
            }
            Long schemeDetailCount = schemeDetailService.lambdaQuery().eq(DefectSchemeDetailEntity::getDefectId, defectId).count();
            if (schemeDetailCount > 0) {
                throw new ResponseException(RespCodeEnum.EXIST_RELATED_FAC_QUALITY_INSPECT_PLAN);
            }
            Long procedureCount = procedureDefDefectDefineService.lambdaQuery().eq(ProcedureDefDefectDefineEntity::getDefectDefineId, defectId).count();
            if (procedureCount > 0) {
                throw new ResponseException(RespCodeEnum.EXIST_RELATED_PROCEDURE_DEFINE);
            }
            Long procedureInspectCount = procedureInspectionConfigService.lambdaQuery().eq(ProcedureInspectionConfigEntity::getDefectId, defectId).count();
            if (procedureInspectCount > 0) {
                throw new ResponseException(RespCodeEnum.EXIST_RELATED_PROCEDURE_INSPECT);
            }
            List<String> serviceNames = NacosUtil.getServiceNames();
            if (serviceNames.contains(RegisterInfoTypeEnum.QMS.getCode())) {
                // 查询产品检验方案
                Integer productInspectCount = messagePushToKafkaService.parseObjectWithRedis(defectId, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_DEFINE_DELETE_MESSAGE, 5, Integer.class);
                if (Objects.nonNull(productInspectCount) && productInspectCount > 0) {
                    throw new ResponseException(RespCodeEnum.EXIST_RELATED_PRODUCT_INSPECT_PLAN);
                }
            }
        }
        this.removeById(defectId);
        LambdaQueryWrapper<DefectSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectSchemeDetailEntity::getDefectId, defectId);
        schemeDetailService.remove(wrapper);
        defectMaintainService.deleteByDefectId(defectId);
        kafkaService.pushOldMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.DEFECT_DEFINE_DELETE_MESSAGE);
    }

    @Override
    public void setNameByList(List<DefectDefineEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String[] strings = Stream.concat(list.stream().map(DefectDefineEntity::getCreateBy),
                list.stream().map(DefectDefineEntity::getUpdateBy))
                .filter(StringUtils::isNotBlank).distinct().toArray(String[]::new);
        Map<String, String> map = userService.getUserNameNickMap(Arrays.asList(strings));
        list.forEach(o -> {
            o.setStateName(DefectDefineStateEnum.getNameByCode(o.getState()));
            o.setDefectTypeName(baseTypeService.getDefectTypeNameByCode(o.getDefectType()));
            if (StringUtils.isNotBlank(o.getInvolveDefects())) {
                o.setInvolveDefectNames(Arrays.stream(o.getInvolveDefects().split(Constants.SEP)).map(DefectEnum::getNameByCode).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constants.SEP)));
            }
            o.setCreateByName(map.get(o.getCreateBy()));
            o.setUpdateByName(map.get(o.getUpdateBy()));
        });
    }

    @Override
    public void exportDefineList(String defectName, String defectType, String start, String end, HttpServletResponse response) throws IOException {
        Page<DefectDefineEntity> page = getList(defectName, defectType, start, end, null, null, null, null, null, null);
        List<DefectDefineEntity> list = page.getRecords();
        String jsonString = JSON.toJSONString(list);
        List<DefectDefineExcelDTO> dtos = JSON.parseArray(jsonString, DefectDefineExcelDTO.class);
        if (CollUtil.isNotEmpty(dtos)) {
            for (DefectDefineExcelDTO dto : dtos) {
                List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByDefectId(dto.getDefectId());
                if (CollUtil.isNotEmpty(defectMaintainEntityList)) {
                    StringBuilder maintainCodeSB = new StringBuilder();
                    StringBuilder maintainNameSB = new StringBuilder();
                    for (DefectMaintainEntity item : defectMaintainEntityList) {
                        MaintainDefineEntity maintainDefineEntity = maintainDefineMapper.selectById(item.getMaintainId());
                        if (maintainDefineEntity != null) {
                            maintainCodeSB.append(maintainDefineEntity.getMaintainCode());
                            maintainCodeSB.append(",");
                            maintainNameSB.append(maintainDefineEntity.getMaintainName());
                            maintainNameSB.append(",");
                        }
                    }
                    dto.setMaintainCodes(maintainCodeSB.substring(0, maintainCodeSB.length() - 1));
                    dto.setMaintainNames(maintainNameSB.substring(0, maintainNameSB.length() - 1));
                }
            }
        }
        EasyExcelUtil.export(response, "defectExcel", "Sheet1", dtos, DefectDefineExcelDTO.class);
    }

    /**
     * 删除不良类型
     *
     * @param code
     */
    @Override
    public void removeDefectTypeByCode(String code) {
        LambdaQueryWrapper<DefectDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectDefineEntity::getDefectType, code).last("limit 1");
        DefectDefineEntity defineEntity = this.getOne(wrapper);
        LambdaQueryWrapper<DefectRecordEntity> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(DefectRecordEntity::getDefectType, code).last("limit 1");
        DefectRecordEntity recordEntity = recordService.getOne(recordWrapper);
        if (defineEntity != null || recordEntity != null) {
            throw new ResponseException(RespCodeEnum.TYPE_IS_OCCUPIED);
        }
        baseTypeService.removeTypeByCode(DefectTypeDictEnum.DEFECT_TYPE.getCode(), code);
    }

    @Override
    public MaintainSchemePadDTO getMaintainSchemePad(Integer defectId) {
        MaintainSchemePadDTO result = new MaintainSchemePadDTO();
        List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByDefectId(defectId);
        if (defectMaintainEntityList.isEmpty()) {
            return result;
        }

        Map<String, String> maintainTYpeMap = new HashMap<>();
        List<TypeEnumDTO> maintainTypeList = baseTypeService.getTypeList(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), null);
        if (!maintainTypeList.isEmpty()) {
            maintainTYpeMap = maintainTypeList.stream().collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (k1, k2) -> k2));
        }

        List<MaintainDefineEntity> maintainDefineEntityList = new ArrayList<>();
        for (DefectMaintainEntity item : defectMaintainEntityList) {
            MaintainDefineEntity maintainDefineEntity = maintainDefineMapper.selectById(item.getMaintainId());
            maintainDefineEntity.setMaintainTypeName(maintainTYpeMap.get(maintainDefineEntity.getMaintainType()));
            if (MaintainDefineStateEnum.RELEASED.getCode() == maintainDefineEntity.getState() && !StringUtils.isEmpty(maintainDefineEntity.getMaintainTypeName())) {
                maintainDefineEntityList.add(maintainDefineEntity);
            }
        }
        Map<String, List<MaintainDefineEntity>> maintainTypeMap = maintainDefineEntityList.stream().collect(Collectors.groupingBy(MaintainDefineEntity::getMaintainTypeName));
        result.setMap(maintainTypeMap);

        result.setFaultTypes(maintainFaultTypeDefineService.listFaultTypes());
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addReleasedDefine(DefectDefineEntity entity) {
        addDefine(entity);
        entity.setState(DefectDefineStateEnum.RELEASED.getCode());
        updateDefine(entity);
    }

    @Override
    public void batchUpdateDefine(DefineBatchUpdateDTO batchUpdateDTO) {
        this.lambdaUpdate()
                .in(DefectDefineEntity::getDefectId, batchUpdateDTO.getIds())
                .set(DefectDefineEntity::getState, batchUpdateDTO.getState())
                .update();
    }

    @Async
    @Override
    public void sycImportData(String originalFilename, InputStream inputStream, String username) {
        final String lockKey = RedisKeyPrefix.DEFECT_DEFINE_IMPORT_LOCK, importProgressKey = RedisKeyPrefix.DEFECT_DEFINE_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
            List<DefectDefineImportDTO> totalImportRecords = EasyExcelUtil.read(inputStream, DefectDefineImportDTO.class, 1, 2);
            //2、校验数据
            List<DefectDefineImportDTO> canImportRecords = verifyFormat(totalImportRecords, username);

            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, DefectDefineImportDTO.class, username);
            //4、保存导入记录
            Date nowDate = new Date();
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(DefectDefineImportDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(originalFilename)
                    .importType(ImportTypeEnum.DEFECT_DEFINE_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.DEFECT_DEFINE_IMPORT.getTypeName())
                    .createBy(username)
                    .createTime(nowDate)
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(nowDate)
                    .logUrl(importUrl)
                    .operator(username).build());
            //5、保存数据
            int successCount = 0, failCount = totalImportRecords.size() - canImportRecords.size();
            for (DefectDefineImportDTO insertImport : canImportRecords) {
                // 新增
                //this.addDefine();
                DefectDefineEntity saveBuild = DefectDefineEntity.builder()
                        .defectCode(insertImport.getDefectCode())
                        .defectName(insertImport.getDefectName())
                        .defectType(insertImport.getDefectType())
                        .state(insertImport.getState())
                        .description(insertImport.getDescription())
                        .involveDefects(insertImport.getInvolveDefects())
                        .createBy(username)
                        .createTime(Objects.nonNull(insertImport.getCreateTime()) ? insertImport.getCreateTime() : nowDate)
                        .build();
                this.save(saveBuild);
                // 保存 维修
                if (CollUtil.isNotEmpty(insertImport.getMaintainIds())) {
                    defectMaintainService.saveByDefectId(saveBuild.getDefectId(), insertImport.getMaintainIds());
                }
                successCount++;
                importProgressService.updateProgress(importProgressKey, false, totalImportRecords.size(), successCount, failCount, originalFilename);
            }
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalImportRecords.size(), successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.warn("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(inputStream);
            importProgressService.releaseLock(lockKey);
        }
    }

    private List<DefectDefineImportDTO> verifyFormat(List<DefectDefineImportDTO> imports, String username) {
        if (CollectionUtils.isEmpty(imports)) {
            return new ArrayList<>();
        }
        List<String> collect = imports.stream().map(DefectDefineImportDTO::getDefectTypeName).collect(Collectors.toList());
        List<TypeEnumDTO> defectTypeList = baseTypeService.getTypeList(DefectTypeDictEnum.DEFECT_TYPE.getCode(), null);
        List<String> collect1 = defectTypeList.stream().map(TypeEnumDTO::getName).collect(Collectors.toList());
        Set<String> strings = new HashSet<>();
        collect.forEach(s -> {
            if (!collect1.contains(s)) {
                strings.add(s);
            }
        });
        //导入不良项时新增不良类型，导入没有成果不浪类型也可以新增成功
        strings.forEach(s -> {
            baseTypeService.addType(DefectTypeDictEnum.DEFECT_TYPE.getCode(), TypeEnumDTO.builder().code(s).name(s).build(), username);
        });
        List<MaintainDefineEntity> releasedMaintainDefineList = maintainDefineService.getReleasedList();
        List<DefectDefineImportDTO> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;
        for (DefectDefineImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;

            if (StringUtils.isBlank(importDTO.getDefectCode())) {
                importResult.append("不良代号不能为空；");
                canImport = false;
            } else {
                // 检验同一份数据是否导入相同的不良代号的行
                DefectDefineEntity defect = this.getByCode(importDTO.getDefectCode());
                if (Objects.nonNull(defect)) {
                    importResult.append("不良代号在系统中存在；");
                    canImport = false;
                }
                long count = imports.stream().filter(res -> importDTO.getDefectCode().equals(res.getDefectCode())).count();
                if (count > 1) {
                    importResult.append("不能同时导入相同不良代号的数据；");
                    canImport = false;
                }
            }

            if (StringUtils.isBlank(importDTO.getDefectName())) {
                importResult.append("不良名称不能为空；");
                canImport = false;
            }

            // 不良类型名称
            if (StringUtils.isBlank(importDTO.getDefectTypeName())) {
                importResult.append("不良类型名称不能为空；");
                canImport = false;
            } else {
                List<TypeEnumDTO> defectTypes = defectTypeList.stream().filter(res -> importDTO.getDefectTypeName().equals(res.getName())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(defectTypes)) {
                    importDTO.setDefectType(importDTO.getDefectTypeName());
                } else {
                    importDTO.setDefectType(defectTypes.get(0).getCode());
                }
            }

            //关联的质检返工代号
            if (StringUtils.isNotBlank(importDTO.getMaintainCodes())) {
                List<String> maintainCodes = Arrays.stream(importDTO.getMaintainCodes().split(Constant.SEP)).distinct().collect(Collectors.toList());
                List<MaintainDefineEntity> filters = releasedMaintainDefineList.stream().filter(res -> maintainCodes.contains(res.getMaintainCode())).collect(Collectors.toList());
                if (filters.size() != maintainCodes.size()) {
                    // 找出没有在系统的工作中心
                    importResult.append("关联质检返工定义必须在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setMaintainIds(filters.stream().map(MaintainDefineEntity::getMaintainId).collect(Collectors.toList()));
                }
            }

            if (StringUtils.isBlank(importDTO.getStateName())) {
                importResult.append("状态不能为空；");
                canImport = false;
            } else {
                Integer state = DefectDefineStateEnum.getCodeByName(importDTO.getStateName());
                if (Objects.isNull(state)) {
                    importResult.append("状态只能是创建或者生效；");
                    canImport = false;
                } else {
                    importDTO.setState(state);
                }
            }
            // 涉及缺陷
            if (StringUtils.isNotEmpty(importDTO.getInvolveDefectNames())) {
                List<String> involveDefectNames = Arrays.stream(importDTO.getInvolveDefectNames().split(Constant.SEP)).distinct().collect(Collectors.toList());
                List<DefectEnum> filters = Arrays.stream(DefectEnum.values()).filter(res -> involveDefectNames.contains(res.getName())).collect(Collectors.toList());
                if (filters.size() != involveDefectNames.size()) {
                    importResult.append("涉及缺陷必须在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setInvolveDefects(filters.stream().map(DefectEnum::getCode).collect(Collectors.joining(Constant.SEP)));
                }
            }
            if (StringUtils.isNotBlank(importDTO.getDescription()) && importDTO.getDescription().length() > 200) {
                importResult.append("不良描述最多200个字符；");
                canImport = false;
            }

            importDTO.setVerifyPass(canImport);
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                canImports.add(importDTO);
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(importResult.toString());
            }
        }
        return canImports;
    }

}
