package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfscommon.constant.dfs.AuxiliartAttrValueStateEnum;
import com.yelink.dfscommon.constant.dfs.AuxiliaryAttrStateEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.product.AuxiliaryAttrSelectDTO;
import com.yelink.dfs.entity.product.dto.AuxiliaryAttrImportDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.product.AuxiliaryAttrMapper;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrQueryDTO;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.product.AuxiliaryAttrService;
import com.yelink.dfs.service.product.AuxiliaryAttrValueService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ExcelTemplateSetDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.PathUtils;
import jakarta.annotation.Resource;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
public class AuxiliaryAttrServiceImpl extends ServiceImpl<AuxiliaryAttrMapper, AuxiliaryAttrEntity> implements AuxiliaryAttrService {

    @Resource
    private SysUserService userService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private AuxiliaryAttrValueService attrValueService;
    @Resource
    private UploadService uploadService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    private ImportProgressService importProgressService;

    @Override
    public Page<AuxiliaryAttrEntity> getList(AuxiliaryAttrSelectDTO selectDTO) {
        //处理分页参数
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();

        LambdaQueryWrapper<AuxiliaryAttrEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper
                // 特征参数编码
                .like(StringUtils.isNotBlank(selectDTO.getAuxiliaryAttrCode()), AuxiliaryAttrEntity::getAuxiliaryAttrCode, selectDTO.getAuxiliaryAttrCode())
                // 特征参数名称
                .like(StringUtils.isNotBlank(selectDTO.getAuxiliaryAttrName()), AuxiliaryAttrEntity::getAuxiliaryAttrName, selectDTO.getAuxiliaryAttrName())
                // 创建时间
                .between(StringUtils.isNoneBlank(selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime()),
                        AuxiliaryAttrEntity::getCreateTime, selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime())
                // 更新时间
                .between(StringUtils.isNoneBlank(selectDTO.getUpdateStartTime(), selectDTO.getUpdateEndTime()),
                        AuxiliaryAttrEntity::getUpdateTime, selectDTO.getUpdateStartTime(), selectDTO.getUpdateEndTime());
        //状态
        if (StringUtils.isNotBlank(selectDTO.getStates())) {
            List<Integer> states = Arrays.stream(selectDTO.getStates().split(Constants.SEP))
                    .map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(AuxiliaryAttrEntity::getState, states);
        }
        //审批人
        if (StringUtils.isNotBlank(selectDTO.getApprover())) {
            wrapper.in(AuxiliaryAttrEntity::getApprover, Arrays.asList(selectDTO.getApprover().split(Constant.SEP)));
        }
        // 实际审批人
        if (StringUtils.isNotBlank(selectDTO.getActualApprover())) {
            wrapper.in(AuxiliaryAttrEntity::getActualApprover, Arrays.asList(selectDTO.getActualApprover().split(Constant.SEP)));
        }
        // 创建人
        if (StringUtils.isNotBlank(selectDTO.getCreateName())) {
            List<SysUserEntity> sysUserEntities = userService.lambdaQuery().like(SysUserEntity::getNickname, selectDTO.getCreateName()).list();
            if (CollectionUtils.isEmpty(sysUserEntities)) {
                return new Page<>();
            }
            wrapper
                    .in(StringUtils.isNotBlank(selectDTO.getCreateName()), AuxiliaryAttrEntity::getCreateBy, sysUserEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList()));
        }
        //审批状态
        if (StringUtils.isNotBlank(selectDTO.getApprovalStatus())) {
            List<Integer> approvalStatus = Arrays.stream(selectDTO.getApprovalStatus().split(Constant.SEP))
                    .map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(AuxiliaryAttrEntity::getApprovalStatus, approvalStatus);
        }
        wrapper.orderByDesc(AuxiliaryAttrEntity::getCreateTime).orderByDesc(AuxiliaryAttrEntity::getId);
        Page<AuxiliaryAttrEntity> page = this.page(new Page<>(current, size), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        // 展示名称
        showName(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AuxiliaryAttrEntity entity) {
        // 特征参数编码生成逻辑调整
        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(entity.getNumberRuleId());

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getAuxiliaryAttrCode())) {
                Map<String, String> numberMap = new HashMap<>();
                numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getAuxiliaryAttrCode());
                ruleSeqBuilder.numberMap(numberMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, AuxiliaryAttrEntity::getAuxiliaryAttrCode);
            entity.setAuxiliaryAttrCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getAuxiliaryAttrCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 特征参数编号和名称都不能重复，检查编码重复
                Long codeCount = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrCode, entity.getAuxiliaryAttrCode()).count();
                if (codeCount > 0) {
                    throw new ResponseException(RespCodeEnum.AUXILIARY_ATTR_REPEAT);
                }
            }
        }
        // 名称重复检查仍然需要
        Long nameCount = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrName, entity.getAuxiliaryAttrName()).count();
        if (nameCount > 0) {
            throw new ResponseException(RespCodeEnum.AUXILIARY_ATTR_REPEAT);
        }
        entity.setCreateTime(new Date());
        entity.setUpdateTime(entity.getCreateTime());
        entity.setState(AuxiliaryAttrStateEnum.CREATE.getCode());
        // 如果需要审批，则缺省为待审核状态
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.AUXILIARY_ATTR.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        this.save(entity);
        attrValueService.add(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AuxiliaryAttrEntity entity) {
        AuxiliaryAttrEntity oldEntity = this.getById(entity.getId());
        Long codeCount = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrCode, entity.getAuxiliaryAttrCode()).ne(AuxiliaryAttrEntity::getAuxiliaryAttrCode, oldEntity.getAuxiliaryAttrCode()).count();
        Long nameCount = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrName, entity.getAuxiliaryAttrName()).ne(AuxiliaryAttrEntity::getAuxiliaryAttrName, oldEntity.getAuxiliaryAttrName()).count();
        if (codeCount > 0 || nameCount > 0) {
            throw new ResponseException(RespCodeEnum.AUXILIARY_ATTR_REPEAT);
        }
        entity.setUpdateTime(new Date());
        this.updateById(entity);
        attrValueService.add(entity);
    }

    @Override
    public void delete(String auxiliaryAttrCode) {
        // 删除特征参数
        this.lambdaUpdate().eq(AuxiliaryAttrEntity::getAuxiliaryAttrCode, auxiliaryAttrCode).remove();
        // 删除特征值
        attrValueService.lambdaUpdate().eq(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, auxiliaryAttrCode).remove();
    }

    @Override
    public AuxiliaryAttrEntity detail(String auxiliaryAttrCode) {
        AuxiliaryAttrEntity auxiliaryAttrEntity = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrCode, auxiliaryAttrCode).one();
        if (auxiliaryAttrEntity == null) {
            return null;
        }
        // 获取特征值
        List<AuxiliaryAttrValueEntity> attrValueEntities = attrValueService.lambdaQuery().eq(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, auxiliaryAttrCode).list();
        auxiliaryAttrEntity.setValueEntities(attrValueEntities);
        // 获取名称
        showName(Stream.of(auxiliaryAttrEntity).collect(Collectors.toList()));
        return auxiliaryAttrEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRelease(AuxiliaryAttrEntity entity) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.AUXILIARY_ATTR.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        this.add(entity);
        entity.setState(AuxiliaryAttrStateEnum.RELEASED.getCode());
        this.update(entity);
    }

    /**
     * 展示名称
     *
     * @param
     * @return
     */
    private void showName(List<AuxiliaryAttrEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<SysUserEntity> sysUserEntities = userService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = userService.getSignatureUrlMap(null);
        for (AuxiliaryAttrEntity entity : list) {
            // 展示状态名称
            entity.setStateName(AuxiliaryAttrStateEnum.getNameByCode(entity.getState()));
            // 展示审核状态名称
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            // 展示人名
            entity.setApproverName(nickNames.get(entity.getApprover()));
            entity.setActualApproverName(nickNames.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setCreateByNickname(nickNames.get(entity.getCreateBy()));
            entity.setUpdateByNickName(nickNames.get(entity.getUpdateBy()));
            // 展示审核状态名称
            if (entity.getApprovalStatus() != null) {
                entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            }
        }
    }

    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        AuxiliaryAttrEntity entity = this.getById(id);
        if (entity == null || entity.getState() == null) {
            return;
        }

        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(AuxiliaryAttrStateEnum.CREATE.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<AuxiliaryAttrEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(AuxiliaryAttrEntity::getId, id)
                    .set(AuxiliaryAttrEntity::getApprovalStatus, approvalStatus)
                    .set(AuxiliaryAttrEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(AuxiliaryAttrEntity::getActualApprover, username)
                    .set(AuxiliaryAttrEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(AuxiliaryAttrEntity::getState, AuxiliaryAttrStateEnum.RELEASED.getCode());
                entity.setState(AuxiliaryAttrStateEnum.RELEASED.getCode());
            }
            this.update(uw);
        }
    }

    @Override
    public void approveBatch(ApproveBatchDTO dto) {
        List<Integer> ids = dto.getIds();
        Integer approvalStatus = dto.getApprovalStatus();
        if (CollectionUtils.isEmpty(ids) || approvalStatus == null) {
            return;
        }
        List<AuxiliaryAttrEntity> entities = this.listByIds(ids);
        // 判断设置的工艺路线是否正确
//        List<String> approvers = entities.stream().map(AuxiliaryAttrEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<AuxiliaryAttrEntity> list = entities.stream().filter(o -> AuxiliaryAttrStateEnum.CREATE.getCode() == o.getState())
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
        for (AuxiliaryAttrEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(approvalStatus);
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setState(AuxiliaryAttrStateEnum.RELEASED.getCode());
            }
        }
        this.updateBatchById(list);
    }

    @Override
    public void uploadCustomTemplate(MultipartFile file, String operationUsername) {
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName)) {
            throw new ResponseException(RespCodeEnum.FILE_NAME_NOT_EMPTY);
        }
        // 上传
        uploadService.uploadReferencedFile(UploadFileCodeEnum.AUXILIARY_ATTR_TEMPLATE.getCode(), operationUsername, file);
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
        byte[] download = uploadService.download(UploadFileCodeEnum.AUXILIARY_ATTR_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            inputStream = new ByteArrayInputStream(download);
        } else {
            //默认模板
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource resource = resolver.getResource("classpath:template/auxiliaryAttrTemplate.xlsx");
            inputStream = resource.getInputStream();
        }
        return inputStream;
    }

    @Override
    public InputStream downloadCustomImportTemplate() throws IOException {
        byte[] download = uploadService.download(UploadFileCodeEnum.AUXILIARY_ATTR_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            return new ByteArrayInputStream(download);
        }
        throw new ResponseException("未配置自定义转换模板");
    }

    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        //初始化锁 + 进度
        final String lockKey = RedisKeyPrefix.AUXILIARY_ATTR_IMPORT_LOCK;
        importProgressKey = RedisKeyPrefix.AUXILIARY_ATTR_IMPORT_PROGRESS;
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
            List<AuxiliaryAttrImportDTO> importDTOS = ExcelUtil.executeDataToTarget(WorkbookFactory.create(inputStream), templateFile, excelTemplateSetDTO, AuxiliaryAttrImportDTO.class);
            //4、校验并转换数据
            List<AuxiliaryAttrEntity> entities = this.verifyFormat(importDTOS, operationUsername);
            //5、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(importDTOS, AuxiliaryAttrImportDTO.class, operationUsername);
            //6、保存导入记录
            int total = importDTOS.size();
            int countPass = CollectionUtils.isEmpty(importDTOS) ? 0 : (int) importDTOS.stream().filter(AuxiliaryAttrImportDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.AUXILIARY_ATTR_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.AUXILIARY_ATTR_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(total - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //7、保存数据
            int rowTotal = entities.size();
            int successCount = 0, failCount = total - countPass;
            if (rowTotal > 0) {
                for (AuxiliaryAttrEntity entity : entities) {
                    this.save(entity);
                    attrValueService.add(entity);
                    successCount += entity.getValueEntities().size();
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
     * @param importDTOS
     * @return
     */
    private List<AuxiliaryAttrEntity> verifyFormat(List<AuxiliaryAttrImportDTO> importDTOS, String username) {
        boolean enableApproval = approveConfigService.getConfigByCode(ApproveModuleEnum.AUXILIARY_ATTR.getCode());
        boolean temp;
        StringBuilder verifyInfo;
        Date date = new Date();
        // 特征值编码
        Map<String, List<AuxiliaryAttrImportDTO>> valueCodeMap = importDTOS.stream()
                .filter(o -> StringUtils.isNotBlank(o.getValueCode()))
                .collect(Collectors.groupingBy(AuxiliaryAttrImportDTO::getValueCode));
        // 特征参数编码和特征值名称
        Map<String, List<AuxiliaryAttrImportDTO>> valueNameMap = importDTOS.stream()
                .filter(o -> StringUtils.isNotBlank(o.getAuxiliaryAttrCode()) && StringUtils.isNotBlank(o.getValueName()))
                .collect(Collectors.groupingBy(o -> this.getKey(o.getAuxiliaryAttrCode(), o.getValueName())));
        //1、单条数据校验并补充数据
        for (AuxiliaryAttrImportDTO importDTO : importDTOS) {
            temp = true;
            verifyInfo = new StringBuilder();
            //状态字段
            String stateName = importDTO.getStateName();
            Integer state = AuxiliaryAttrStateEnum.getCodeByName(stateName);
            if (StringUtils.isBlank(stateName)) {
                importDTO.setState(AuxiliaryAttrStateEnum.CREATE.getCode());
                importDTO.setStateName(AuxiliaryAttrStateEnum.CREATE.getName());
            } else if (state == null || state > AuxiliaryAttrStateEnum.RELEASED.getCode()) {
                verifyInfo.append("如果开启审批，只能是创建状态，否则，可为创建/生效状态；");
                temp = false;
            } else {
                importDTO.setState(state);
            }
            //特征参数编码
            String auxiliaryAttrCode = importDTO.getAuxiliaryAttrCode();
            if (StringUtils.isBlank(auxiliaryAttrCode)) {
                verifyInfo.append("特征参数编码不能为空；");
                temp = false;
            } else {
                if (!auxiliaryAttrCode.matches(Constant.CODE_REX)) {
                    verifyInfo.append("特征参数编码不合法；");
                    temp = false;
                } else {
                    Long count = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrCode, auxiliaryAttrCode).count();
                    if (count > 0) {
                        verifyInfo.append("特征参数编号已经存在系统中；");
                        temp = false;
                    }
                }
            }
            //特征参数名称
            if (StringUtils.isBlank(importDTO.getAuxiliaryAttrName())) {
                verifyInfo.append("特征参数名称不能为空；");
                temp = false;
            } else {
                Long count = this.lambdaQuery().eq(AuxiliaryAttrEntity::getAuxiliaryAttrName, importDTO.getAuxiliaryAttrName()).count();
                if (count > 0) {
                    verifyInfo.append("特征参数名称已经存在系统中；");
                    temp = false;
                }
            }
            // 开启了审批,必须填审批人
            if (enableApproval && StringUtils.isBlank(importDTO.getApproverName())) {
                verifyInfo.append("特征参数开启了审批，审批人不能为空；");
                temp = false;
            }
            //审批人姓名
            if (StringUtils.isNotBlank(importDTO.getApproverName())) {
                SysUserEntity userEntity = userService.getOneByNickname(importDTO.getApproverName());
                if (userEntity == null) {
                    verifyInfo.append("审批人姓名不存在系统中；");
                    temp = false;
                } else {
                    importDTO.setApprover(userEntity.getUsername());
                }
            }
            //备注
            if (StringUtils.isNotBlank(importDTO.getRemark()) && importDTO.getRemark().length() > 50) {
                verifyInfo.append("备注长度不能超过50；");
                temp = false;
            }
            //特征值编码
            String valueCode = importDTO.getValueCode();
            if (StringUtils.isBlank(valueCode)) {
                importDTO.setValueCode(UUID.randomUUID().toString());
            } else {
                if (!valueCode.matches(Constant.CODE_REX) || valueCode.contains(Constants.SPOT)) {
                    verifyInfo.append("特征值编码不合法；");
                    temp = false;
                } else {
                    Long count = attrValueService.lambdaQuery().eq(AuxiliaryAttrValueEntity::getValueCode, valueCode).count();
                    if (count > 0) {
                        verifyInfo.append("特征值编码已经存在系统中；");
                        temp = false;
                    }
                    List<AuxiliaryAttrImportDTO> values = valueCodeMap.get(valueCode);
                    if (values.size() > 1) {
                        verifyInfo.append("特征值编码重复；");
                        temp = false;
                    }
                }
            }
            //特征值名称
            if (StringUtils.isBlank(importDTO.getValueName())) {
                verifyInfo.append("特征值名称不能为空；");
                temp = false;
            } else {
                if (StringUtils.isNotBlank(auxiliaryAttrCode)) {
                    List<AuxiliaryAttrImportDTO> values = valueNameMap.get(this.getKey(auxiliaryAttrCode, importDTO.getValueName()));
                    if (values.size() > 1) {
                        verifyInfo.append("同个特征参数，特征值名称不能重复；");
                        temp = false;
                    }
                }
            }
            //特征值状态
            if (StringUtils.isBlank(importDTO.getValueStateName())) {
                importDTO.setValueState(AuxiliartAttrValueStateEnum.DISPLAY.getCode());
            } else {
                Integer valueState = AuxiliartAttrValueStateEnum.getCodeByName(importDTO.getValueStateName());
                if (valueState == null) {
                    verifyInfo.append("特征值状态不合法；");
                    temp = false;
                } else {
                    importDTO.setValueState(valueState);
                }
            }
            //特征值备注
            if (StringUtils.isNotBlank(importDTO.getValueRemark()) && importDTO.getValueRemark().length() > 50) {
                verifyInfo.append("特征值备注长度不能超过50；");
                temp = false;
            }
            importDTO.setCreateTime(Objects.nonNull(importDTO.getCreateTime()) ? importDTO.getCreateTime() : new Date());

            importDTO.setVerifyPass(temp);
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(verifyInfo.toString());
            }
        }
        //2、相同特征参数数据合并
        List<AuxiliaryAttrEntity> list = new ArrayList<>();
        Map<String, List<AuxiliaryAttrImportDTO>> collect = importDTOS.stream()
                .filter(AuxiliaryAttrImportDTO::getVerifyPass)
                .collect(Collectors.groupingBy(AuxiliaryAttrImportDTO::getAuxiliaryAttrCode));
        for (String s : collect.keySet()) {
            List<AuxiliaryAttrImportDTO> importDTOS1 = collect.get(s);
            AuxiliaryAttrImportDTO importDTO = importDTOS1.get(0);
            List<AuxiliaryAttrValueEntity> valueEntities = new ArrayList<>();
            for (AuxiliaryAttrImportDTO dto : importDTOS1) {
                AuxiliaryAttrValueEntity build = AuxiliaryAttrValueEntity.builder().auxiliaryAttrCode(dto.getAuxiliaryAttrCode())
                        .valueCode(dto.getValueCode()).valueName(dto.getValueName()).remark(dto.getValueRemark())
                        .state(dto.getValueState()).build();
                valueEntities.add(build);
            }
            Integer state;
            Integer approvalStatus;
            if (!enableApproval) {
                state = importDTO.getState();
                approvalStatus = null;
            } else {
                state = AuxiliaryAttrStateEnum.CREATE.getCode();
                approvalStatus = ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            }
            AuxiliaryAttrEntity entity = JacksonUtil.convertObject(importDTO, AuxiliaryAttrEntity.class);
            entity.setState(state);
            entity.setApprovalStatus(approvalStatus);
            entity.setCreateBy(username);
            entity.setUpdateBy(username);
            entity.setCreateTime(importDTO.getCreateTime());
            entity.setUpdateTime(date);
            entity.setValueEntities(valueEntities);
            list.add(entity);
        }
        return list;
    }

    private String getKey(String auxiliaryAttrCode, String value) {
        return auxiliaryAttrCode + "_value_" + value;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.AUXILIARY_ATTR_IMPORT_PROGRESS);
    }

    @Override
    public Page<AuxiliaryAttrEntity> getList2(AuxiliaryAttrQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<AuxiliaryAttrEntity> page = this.baseMapper.getList(sql, dto.getPage());
        this.showName(page.getRecords());
        return page;
    }


}
