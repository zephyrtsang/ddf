package com.yelink.dfs.service.impl.product;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.product.DataTypeEnum;
import com.yelink.dfs.constant.product.InspectItemTypeEnum;
import com.yelink.dfs.constant.product.ProcedureInspectStateEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.defect.dto.DefineBatchUpdateDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordInspectionEntity;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.ProcedureInspectDTO;
import com.yelink.dfs.mapper.product.ProcedureInspectionMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.impl.product.dto.ProcedureInspectDefineExcelDTO;
import com.yelink.dfs.service.product.ProcedureDefInspectionConfigService;
import com.yelink.dfs.service.product.ProcedureInspectRecordInspectionService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.product.ProcedureInspectionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author yangyang
 * @Date 2022/5/6 11:48
 */
@Service
@Slf4j
public class ProcedureInspectionServiceImpl extends ServiceImpl<ProcedureInspectionMapper, ProcedureInspectionEntity> implements ProcedureInspectionService {

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    @Lazy
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Autowired
    private ImportDataRecordService importDataRecordService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private ImportProgressService importProgressService;
    @Autowired
    private DictService dictService;
    @Resource
    private ProcedureDefInspectionConfigService procedureDefInspectionConfigService;
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    private ProcedureInspectRecordInspectionService procedureInspectRecordInspectionService;

    @Override
    public Page<ProcedureInspectionEntity> getList(ProcedureInspectDTO procedureInspectDTO) {
        Page<ProcedureInspectionEntity> page = new Page<>();
        LambdaQueryWrapper<ProcedureInspectionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(!CollectionUtils.isEmpty(procedureInspectDTO.getIds()), ProcedureInspectionEntity::getId, procedureInspectDTO.getIds());
        WrapperUtil.like(wrapper, ProcedureInspectionEntity::getInspectionCode, procedureInspectDTO.getInspectionCode());
        WrapperUtil.like(wrapper, ProcedureInspectionEntity::getInspectionName, procedureInspectDTO.getInspectionName());
        WrapperUtil.like(wrapper, ProcedureInspectionEntity::getInspectionInstrument, procedureInspectDTO.getInspectionInstrument());
        WrapperUtil.like(wrapper, ProcedureInspectionEntity::getInspectionStandard, procedureInspectDTO.getInspectionStandard());
        if (StringUtils.isNotBlank(procedureInspectDTO.getInspectType())) {
            WrapperUtil.like(wrapper, ProcedureInspectionEntity::getInspectType, procedureInspectDTO.getInspectType());
        }
        //状态
        if (StringUtils.isNotBlank(procedureInspectDTO.getStatus())) {
            List<Integer> states = Arrays.stream(procedureInspectDTO.getStatus().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(ProcedureInspectionEntity::getStatus, states);
        }
        //检查方法
        if (StringUtils.isNotBlank(procedureInspectDTO.getDateType())) {
            List<String> dataType = Arrays.stream(procedureInspectDTO.getDateType().split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(ProcedureInspectionEntity::getDataType, dataType);
        }
        // 检验项目组编码
        if (StringUtils.isNotBlank(procedureInspectDTO.getGroupCodes())) {
            List<String> groupCodes = Arrays.stream(procedureInspectDTO.getGroupCodes().split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(ProcedureInspectionEntity::getGroupCode, groupCodes);
        }
        wrapper.orderByDesc(ProcedureInspectionEntity::getCreateTime)
                .orderByDesc(ProcedureInspectionEntity::getId);
        if (procedureInspectDTO.getCurrent() == null || procedureInspectDTO.getSize() == null) {
            List<ProcedureInspectionEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(procedureInspectDTO.getCurrent(), procedureInspectDTO.getSize()), wrapper);
        }
        List<ProcedureInspectionEntity> records = page.getRecords();
        showStateAndName(records);
        return page;
    }

    @Override
    public void saveProcedureInspection(ProcedureInspectionEntity entity) {
        entity.setStatus(ProcedureInspectStateEnum.CREATE.getFieldEname());
        //重复性校验
        ProcedureInspectionEntity procedureInspectionEntity = getByCode(entity.getInspectionCode());
        if (procedureInspectionEntity != null) {
            //工序检验代号不能重复
            throw new ResponseException(RespCodeEnum.PROCEDURE_INSPECTION_CODE_NO_SPECT);
        }
        ProcedureInspectionEntity procedureInspectionEntity1 = getProcedureInspectionByName(entity.getInspectionName());
        if (procedureInspectionEntity1 != null) {
            //工序检验名称不能重复
            throw new ResponseException(RespCodeEnum.PROCEDURE_INSPECTION_NAME_NO_SPECT);
        }
        this.save(entity);
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PROCEDURE_INSPECTION_ADD_MESSAGE);
    }

    @Override
    public void updateProcedureInspection(ProcedureInspectionEntity entity) {
//        ProcedureInspectionEntity procedureInspectionEntity = this.getById(entity.getId());
//        检验标准、检验仪器、数据类型 只有在创建状态可以修改
//        if (!procedureInspectionEntity.getStatus().equals(ProcedureInspectStateEnum.CREATE.getFieldEname())) {
//            //非创建状态不可以修改
//            throw new ResponseException(RespCodeEnum.NOT_CREATE_STATE_NO_UPDATE);
//        }
        Integer id = entity.getId();
        ProcedureInspectionEntity oldEntity = this.getById(id);
        // 废弃校验
        if (ProcedureInspectStateEnum.ABANDON.getFieldEname().equals(entity.getStatus()) && !oldEntity.getStatus().equals(entity.getStatus())) {
            Long count = procedureDefInspectionConfigService.lambdaQuery().eq(ProcedureDefInspectionConfigEntity::getProcedureInspectionId, id).count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.USED_NOT_ABANDON);
            }
            Long count2 = procedureInspectionConfigService.lambdaQuery().eq(ProcedureInspectionConfigEntity::getProcedureInspectionId, id).count();
            if (count2 > 0) {
                throw new ResponseException(RespCodeEnum.USED_NOT_ABANDON);
            }
        }
        updateById(entity);
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PROCEDURE_INSPECTION_UPDATE_MESSAGE);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ProcedureInspectionEntity removeProcedureInspectionById(Integer id) {
        ProcedureInspectionEntity procedureInspectionEntity = this.getById(id);
        //删除
        this.removeById(id);
        //删除工序检验配置关联表
        procedureInspectionConfigService.removeProcedureInspectById(id);
        //推送消息
        messagePushToKafkaService.pushNewMessage(procedureInspectionEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PROCEDURE_INSPECTION_DELETE_MESSAGE);
        return procedureInspectionEntity;
    }

    @Override
    public ProcedureInspectionEntity getProcedureInspectionDetail(Integer id) {
        ProcedureInspectionEntity entity = this.getById(id);
        showStateAndName(Collections.singletonList(entity));
        return entity;
    }

    @Override
    public List<ProcedureInspectionEntity> getProcedureInspectionListByState(String fieldEname) {
        LambdaQueryWrapper<ProcedureInspectionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectionEntity::getStatus, fieldEname);
        List<ProcedureInspectionEntity> list = this.list(wrapper);
        showStateAndName(list);
        return list;
    }

    @Override
    public ProcedureInspectionEntity getProcedureInspectionByName(String name) {
        LambdaQueryWrapper<ProcedureInspectionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectionEntity::getInspectionName, name);
        return this.getOne(wrapper);
    }

    @Async
    @Override
    public void importExcel(String filename, InputStream inputStream, String username) {
        final String lockKey = RedisKeyPrefix.PROCEDURE_INSPECT_DEFINE_LOCK, importProgressKey = RedisKeyPrefix.PROCEDURE_INSPECT_DEFINE_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);

        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
            List<ProcedureInspectDefineExcelDTO> totalImportRecords = EasyExcelUtil.read(inputStream, ProcedureInspectDefineExcelDTO.class, 1, 2);
            //2、校验数据
            importProgressService.updateProgress(importProgressKey, "校验数据中...", 0.1, false, null);
            List<ProcedureInspectDefineExcelDTO> canImportRecords = checkProcedureInspectDefineList(totalImportRecords);

            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, ProcedureInspectDefineExcelDTO.class, username);
            //4、保存导入记录
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(ProcedureInspectDefineExcelDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(filename)
                    .importType(ImportTypeEnum.PROCEDURE_INSPECT_DEFINE.getType())
                    .importTypeName(ImportTypeEnum.PROCEDURE_INSPECT_DEFINE.getTypeName())
                    .createBy(username)
                    .createTime(new Date())
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(username).build());
            //5、保存数据
            int successCount = canImportRecords.size(), failCount = totalImportRecords.size() - canImportRecords.size();
            importProgressService.updateProgress(importProgressKey, "保存数据中...", 0.5, false, null);
            saveProcedureInspects(canImportRecords, username);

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

    @Override
    public void addReleasedDefine(ProcedureInspectionEntity entity) {
        saveProcedureInspection(entity);
        entity.setStatus(ProcedureInspectStateEnum.RELEASED.getFieldEname());
        updateProcedureInspection(entity);
    }

    @Override
    public void batchUpdateDefine(DefineBatchUpdateDTO batchUpdateDTO) {
        this.lambdaUpdate()
                .in(ProcedureInspectionEntity::getId, batchUpdateDTO.getIds())
                .set(ProcedureInspectionEntity::getStatus, batchUpdateDTO.getState())
                .update();
    }

    /**
     * 保存工序检验项定义
     */
    private void saveProcedureInspects(List<ProcedureInspectDefineExcelDTO> inspectDefineExcels, String username) {
        List<ProcedureInspectionEntity> entities = new ArrayList<>();
        Date importTime = new Date();
        for (ProcedureInspectDefineExcelDTO inspectDefineExcel : inspectDefineExcels) {
            ProcedureInspectionEntity build = ProcedureInspectionEntity.builder()
                    .status(ProcedureInspectStateEnum.CREATE.getFieldEname())
                    .inspectionCode(inspectDefineExcel.getInspectionCode())
                    .inspectionName(inspectDefineExcel.getInspectionName())
                    .inspectionStandard(inspectDefineExcel.getInspectionStandard())
                    .inspectionInstrument(inspectDefineExcel.getInspectionInstrument())
                    .dataType(DataTypeEnum.getCodeByName(inspectDefineExcel.getDateTypeName()))
                    .inspectType(inspectDefineExcel.getInspectType())
                    .valueCheck(inspectDefineExcel.getValueCheck())
                    .ngController(inspectDefineExcel.getNgController())
                    .unit(inspectDefineExcel.getUnit())
                    .groupCode(inspectDefineExcel.getGroupCode())
                    .createBy(username)
                    .updateBy(username)
                    .createTime(Objects.nonNull(inspectDefineExcel.getCreateTime()) ? inspectDefineExcel.getCreateTime() : importTime)
                    .updateTime(importTime)
                    .build();

            // 查看数据库是否存在，存更不存增
            ProcedureInspectionEntity controllerConfigDefineEntity = this.lambdaQuery()
                    .eq(ProcedureInspectionEntity::getInspectionCode, inspectDefineExcel.getInspectionCode())
                    .one();
            if (controllerConfigDefineEntity != null) {
                build.setId(controllerConfigDefineEntity.getId());
            }
            controllerConfigDefineEntity = build;
            entities.add(controllerConfigDefineEntity);
        }
        if (!CollectionUtils.isEmpty(entities)) {
            List<ProcedureInspectionEntity> saveList = entities.stream().filter(o -> Objects.isNull(o.getId())).collect(Collectors.toList());
            this.saveBatch(saveList);
            List<ProcedureInspectionEntity> updateList = entities.stream().filter(o -> Objects.nonNull(o.getId())).collect(Collectors.toList());
            for (ProcedureInspectionEntity entity : updateList) {
                this.lambdaUpdate()
                        .eq(ProcedureInspectionEntity::getId, entity.getId())
                        .set(ProcedureInspectionEntity::getInspectionName, entity.getInspectionName())
                        .set(ProcedureInspectionEntity::getInspectionStandard, entity.getInspectionStandard())
                        .set(ProcedureInspectionEntity::getInspectionInstrument, entity.getInspectionInstrument())
                        .set(ProcedureInspectionEntity::getDataType, entity.getDataType())
                        .set(ProcedureInspectionEntity::getValueCheck, entity.getValueCheck())
                        .set(ProcedureInspectionEntity::getNgController, entity.getNgController())
                        .set(ProcedureInspectionEntity::getUnit, entity.getUnit())
                        .set(ProcedureInspectionEntity::getGroupCode, entity.getGroupCode())
                        .set(ProcedureInspectionEntity::getUpdateTime, importTime)
                        .set(ProcedureInspectionEntity::getUpdateBy, username)
                        .update();
            }
        }
    }

    /**
     * 校验工序检验项定义配置
     */
    private List<ProcedureInspectDefineExcelDTO> checkProcedureInspectDefineList(List<ProcedureInspectDefineExcelDTO> imports) {
        List<ProcedureInspectDefineExcelDTO> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;
        // 系统中所有单位
        List<String> allUnitList = dictService.lambdaQuery().eq(DictEntity::getType, DictTypeEnum.UNIT.getType()).list()
                .stream().map(DictEntity::getName).collect(Collectors.toList());
        // 检验类型
        List<TypeEnumDTO> types = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_ITEM_TYPE.getType(), null);
        Map<String, String> typeNameCodeMap = types.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getName, TypeEnumDTO::getCode, (v1, v2) -> v1));
        // 检验项目组
        List<TypeEnumDTO> groupList = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_GROUP.getType(), null);
        Map<String, String> groupNameMap = groupList.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getName, TypeEnumDTO::getCode, (v1, v2) -> v1));
        for (ProcedureInspectDefineExcelDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;

            // 检验代号、检验项目、数据类型、工序间互检、NG控制项都不能为空
            if (StringUtils.isAnyBlank(importDTO.getInspectionCode(), importDTO.getInspectionName(), importDTO.getDateTypeName())) {
                importResult.append("检验代号、检验项目、数据类型不能为空；");
                canImport = false;
            }
            // 重复编号校验
            Long codeCount = this.lambdaQuery().eq(ProcedureInspectionEntity::getInspectionCode, importDTO.getInspectionCode()).count();
            if (codeCount > 0) {
                importResult.append("检验代号:").append(importDTO.getInspectionCode()).append("在系统中已存在；");
                canImport = false;
            }
            // 重复导入相同的
            long count = canImports.stream().filter(res -> res.getInspectionCode().equals(importDTO.getInspectionCode())).count();
            if (count > 0) {
                importResult.append("相同检验代号的数据重复导入；");
                canImport = false;
            }
            // 重复名称校验
            Long nameCount = this.lambdaQuery().eq(ProcedureInspectionEntity::getInspectionName, importDTO.getInspectionName()).count();
            if (nameCount > 0) {
                importResult.append("检验名称:").append(importDTO.getInspectionName()).append("在系统中已存在；");
                canImport = false;
            }
            // 数据类型校验
            String dataType = DataTypeEnum.getCodeByName(importDTO.getDateTypeName());
            if (StringUtils.isBlank(dataType)) {
                importResult.append("数据类型只能是数值型、字符型、布尔型；");
                canImport = false;
            }
            // 工序互检校验、NG控制项校验
            importDTO.setValueCheck(StringUtils.isNotBlank(importDTO.getValueCheckName()) && com.yelink.dfs.constant.Constant.TRUE.equals(importDTO.getValueCheckName()));
            importDTO.setNgController(StringUtils.isNotBlank(importDTO.getNgControllerName()) && com.yelink.dfs.constant.Constant.TRUE.equals(importDTO.getNgControllerName()));

            // 单位校验
            if (StringUtils.isNotBlank(importDTO.getUnit()) && !allUnitList.contains(importDTO.getUnit())) {
                importResult.append("单位必须在系统中存在；");
                canImport = false;
            }
            // 检验类型校验
            if(StringUtils.isNotBlank(importDTO.getInspectTypeStr())) {
                String[] inspectTypeNames = importDTO.getInspectTypeStr().split(Constant.SEP);
                List<String> typeCodes = new ArrayList<>();
                for (String inspectTypeNameOrigin : inspectTypeNames) {
                    String inspectTypeName = inspectTypeNameOrigin.trim();
                    String typeCode = typeNameCodeMap.get(inspectTypeName);
                    if(StringUtils.isBlank(typeCode)) {
                        importResult.append("检验类型%s不存在；".formatted(inspectTypeName));
                        canImport = false;
                    }
                    typeCodes.add(typeCode);
                }
                importDTO.setInspectType(String.join(Constant.SEP, typeCodes));
            }

            // 检验项目组名称
            if(StringUtils.isNotBlank(importDTO.getGroupName())) {
                String groupCode = groupNameMap.get(importDTO.getGroupName());
                if (StringUtils.isBlank(groupCode)) {
                    importResult.append("检验项目组必须在系统中存在；");
                    canImport = false;
                }
                importDTO.setGroupCode(groupCode);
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

    private ProcedureInspectionEntity getByCode(String inspectionCode) {
        LambdaQueryWrapper<ProcedureInspectionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectionEntity::getInspectionCode, inspectionCode);
        return getOne(wrapper);
    }

    private void showStateAndName(List<ProcedureInspectionEntity> procedureInspections) {
        if(CollUtil.isEmpty(procedureInspections)) {
            return;
        }
        List<String> usernames = Stream.concat(
                procedureInspections.stream().map(ProcedureInspectionEntity::getCreateBy),
                procedureInspections.stream().map(ProcedureInspectionEntity::getUpdateBy)
        ).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(usernames);
        Map<Integer, String> unitMap = dictService.lambdaQuery()
                .eq(DictEntity::getType, DictTypeEnum.UNIT.getType()).list()
                .stream().collect(Collectors.toMap(DictEntity::getId, DictEntity::getName));

        List<TypeEnumDTO> types = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_ITEM_TYPE.getType(), null);
        Map<String, String> typeCodeNameMap = types.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));
        List<TypeEnumDTO> groupList = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_GROUP.getType(), null);
        Map<String, String> groupNameMap = groupList.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));

        for (ProcedureInspectionEntity procedureInspection : procedureInspections) {
            procedureInspection.setCreateByName(userNameNickMap.get(procedureInspection.getCreateBy()));
            procedureInspection.setUpdateByName(userNameNickMap.get(procedureInspection.getUpdateBy()));
            //状态
            procedureInspection.setStatusName(ProcedureInspectStateEnum.getNameByCode(procedureInspection.getStatus()));
            //数据类型
            procedureInspection.setDataTypeName(DataTypeEnum.getNameByCode(procedureInspection.getDataType()));
            //检验类型
            if (StringUtils.isNotBlank(procedureInspection.getInspectType())) {
                String[] inspectTypeCodes = procedureInspection.getInspectType().split(Constant.SEP);
                String inspectTypeNames = Arrays.stream(inspectTypeCodes).map(typeCodeNameMap::get).collect(Collectors.joining(Constant.SEP));
                procedureInspection.setInspectTypeName(inspectTypeNames);
            }
            if (StringUtils.isNotBlank(procedureInspection.getUnit())) {
                procedureInspection.setUnitName(unitMap.get(Integer.valueOf(procedureInspection.getUnit())));
            }
            // 检验项目组名称
            procedureInspection.setGroupName(groupNameMap.get(procedureInspection.getGroupCode()));
        }
    }

    @Override
    public void removeItemTypeByCode(String code) {
        if(InspectItemTypeEnum.getNameByCode(code) != null) {
            throw new ResponseException(RespCodeEnum.INNER_DATA_NOT_MODIFY);
        }
        boolean exists1 = this.lambdaQuery().apply("FIND_IN_SET({0}, inspect_type)", code).exists();
        if (exists1) {
            throw new ResponseException(RespCodeEnum.TYPE_IS_OCCUPIED);
        }
        boolean exist2 = procedureDefInspectionConfigService.lambdaQuery().apply("FIND_IN_SET({0}, inspect_type)", code).exists();
        if (exist2) {
            throw new ResponseException("工序定义已引用，不可以删除");
        }
        boolean exist3 = procedureInspectionConfigService.lambdaQuery().apply("FIND_IN_SET({0}, inspect_type)", code).exists();
        if (exist3) {
            throw new ResponseException("工艺工序已引用，不可以删除");
        }
        baseTypeService.removeTypeByCode(DictTypeEnum.PROCEDURE_INSPECTION_ITEM_TYPE.getType(), code);
    }

    @Override
    public void removeGroup(String code) {
        Long count1 = this.lambdaQuery().eq(ProcedureInspectionEntity::getGroupCode, code).count();
        if (count1 > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_INSPECTION_GROUP_NOT_DELETE);
        }
        Long count2 = procedureInspectionConfigService.lambdaQuery().eq(ProcedureInspectionConfigEntity::getGroupCode, code).count();
        if (count2 > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_INSPECTION_GROUP_NOT_DELETE);
        }
        Long count3 = procedureInspectRecordInspectionService.lambdaQuery().eq(ProcedureInspectRecordInspectionEntity::getGroupCode, code).count();
        if (count3 > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_INSPECTION_GROUP_NOT_DELETE);
        }
        baseTypeService.removeTypeByCode(DictTypeEnum.PROCEDURE_INSPECTION_GROUP.getType(), code);
    }
}
