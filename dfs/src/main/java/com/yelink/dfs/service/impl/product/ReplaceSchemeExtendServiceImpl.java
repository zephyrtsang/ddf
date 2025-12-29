package com.yelink.dfs.service.impl.product;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.constant.product.MaterialReplaceStrategyEnum;
import com.yelink.dfs.constant.product.ReplaceSchemeStateEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ReplaceBomMaterialEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.dto.ReplaceSchemeImportDTO;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ReplaceBomMaterialService;
import com.yelink.dfs.service.product.ReplaceSchemeExtendService;
import com.yelink.dfs.service.product.ReplaceSchemeMaterialService;
import com.yelink.dfs.service.product.ReplaceSchemeService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import com.yelink.dfscommon.dto.ExcelTemplateSetDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelDeleteRowUtils;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.PathUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.BaseFormulaEvaluator;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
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
@Slf4j
@Service
@RequiredArgsConstructor
public class ReplaceSchemeExtendServiceImpl implements ReplaceSchemeExtendService {


    private final ReplaceSchemeService replaceSchemeService;
    private final ImportProgressService importProgressService;
    private final ImportDataRecordService importDataRecordService;
    private final MaterialService materialService;
    private final ApproveConfigService approveConfigService;
    private final SysUserService sysUserService;
    private final ReplaceSchemeMaterialService replaceSchemeMaterialService;
    private final ReplaceBomMaterialService replaceBomMaterialService;
    private final BomService bomService;
    private final UploadService uploadService;
    private final BomRawMaterialService bomRawMaterialService;

    @Override
    public ReplaceSchemeEntity detail(Integer id) {
        ReplaceSchemeEntity schemeEntity = replaceSchemeService.getById(id);
        // 获取主物料拓展字段
        schemeEntity.setMaterialFields(materialService.getEntityByCodeAndSkuId(schemeEntity.getMainMaterialCode(), schemeEntity.getSkuId()));
        // 查询关联的物料
        List<ReplaceSchemeMaterialEntity> schemeMaterialEntities = replaceSchemeMaterialService.lambdaQuery()
                .eq(ReplaceSchemeMaterialEntity::getSchemeCode, schemeEntity.getSchemeCode())
                .list();
        // 获取中文名称及物料的拓展字段
        showName(Stream.of(schemeEntity).collect(Collectors.toList()));
        // 获取替代物的物料拓展字段
        for (ReplaceSchemeMaterialEntity schemeMaterialEntity : schemeMaterialEntities) {
            schemeMaterialEntity.setMaterialFields(materialService.getEntityByCodeAndSkuId(schemeMaterialEntity.getReplaceMaterialCode(),
                    schemeMaterialEntity.getSkuId()));
        }
        schemeEntity.setSchemeMaterialEntities(schemeMaterialEntities);
        //获取关联BOM
        List<ReplaceBomMaterialEntity> replaceBomMaterialEntities = replaceBomMaterialService.lambdaQuery().in(ReplaceBomMaterialEntity::getReplaceMaterialId, schemeMaterialEntities.stream().map(ReplaceSchemeMaterialEntity::getId)
                .collect(Collectors.toSet())).list();
        List<ReplaceSchemeRelateBomVO> replaceSchemeRelateBomVOS = bomService.getReplaceBomDetailId(replaceBomMaterialEntities);
        schemeEntity.setReplaceSchemeRelateBomVOS(replaceSchemeRelateBomVOS);
        return schemeEntity;
    }


    /**
     * 获取中文名称以及关联的替代物料
     */
    private void showName(List<ReplaceSchemeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = sysUserService.getSignatureUrlMap(null);
        for (ReplaceSchemeEntity entity : list) {
            // 获取状态名称
            entity.setStateName(ReplaceSchemeStateEnum.getNameByCode(entity.getState()));
            // 获取替代方案中文名
            entity.setReplaceStrategyName(MaterialReplaceStrategyEnum.getNameByCode(entity.getReplaceStrategy()));
            // 获取关联替代物个数
            Long count = replaceSchemeMaterialService.lambdaQuery().eq(ReplaceSchemeMaterialEntity::getSchemeCode, entity.getSchemeCode()).count();
            entity.setReplaceMaterialRelatedCount(count);
            // 获取人名
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            entity.setApproverName(nickNames.get(entity.getApprover()) == null ? entity.getApprover() : nickNames.get(entity.getApprover()));
            entity.setActualApproverName(nickNames.get(entity.getActualApprover()) == null ? entity.getActualApprover() : nickNames.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setCreateByNickname(nickNames.get(entity.getCreateBy()) == null ? entity.getCreateBy() : nickNames.get(entity.getCreateBy()));
            entity.setUpdateByNickname(nickNames.get(entity.getUpdateBy()) == null ? entity.getUpdateBy() : nickNames.get(entity.getUpdateBy()));
            //获取物料
            entity.setMaterialFields(materialService.getEntityByCodeAndSkuId(entity.getMainMaterialCode(), entity.getSkuId()));
        }
    }


    @Async
    @Transactional(rollbackFor = ResponseException.class)
    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        final String lockKey = RedisKeyPrefix.REPLACE_SCHEME_IMPORT_LOCK;
        importProgressKey = RedisKeyPrefix.REPLACE_SCHEME_IMPORT_PROGRESS;
        importProgressService.initLockProgress(lockKey, importProgressKey);
        InputStream templateInputStream;
        File templateFile;
        try {
            //1、获取模板文件 ： 用户自定义/默认模板,转成文件
            templateInputStream = getTransferTemplate();
            // 创建一个空的临时文件
            templateFile = new File(PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX);
            if (!templateFile.getParentFile().exists()) {
                templateFile.getParentFile().mkdirs();
            }
            FileUtils.copyInputStreamToFile(templateInputStream, templateFile);
            templateInputStream.close();
            //2、读取模板配置说明
            ExcelTemplateSetDTO excelTemplateSetDTO = EasyExcelUtil.read(new FileInputStream(templateFile), ExcelTemplateSetDTO.class, 0, 3).get(0);
            //3、通过配置将数据转换并复制到模板原始数据
            List<ReplaceSchemeImportDTO> totalImportRecords = executeDataToTarget(WorkbookFactory.create(inputStream), templateFile, excelTemplateSetDTO);
            //2、校验并转换数据，设置校验结果到源对象：一对多的数据，子数据不合法，整条数据都校验不通过
            List<ReplaceSchemeImportDTO> canImportRecords = this.verifyFormat(totalImportRecords);
            //4、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, ReplaceSchemeImportDTO.class, operationUsername);
            //5、保存导入记录
            Date nowDate = new Date();
            int failCount = totalImportRecords.size() - canImportRecords.size();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.REPLACE_SCHEME_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.REPLACE_SCHEME_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(nowDate)
                    .failNumber(failCount)
                    .successNumber(canImportRecords.size())
                    .importTime(nowDate)
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //5、保存数据
            int successCount = 0;
            Map<String, List<ReplaceSchemeImportDTO>> schemeCodeMap = canImportRecords.stream().collect(Collectors.groupingBy(ReplaceSchemeImportDTO::getSchemeCode));
            for (Map.Entry<String, List<ReplaceSchemeImportDTO>> entry : schemeCodeMap.entrySet()) {
                String schemeCode = entry.getKey();
                List<ReplaceSchemeImportDTO> imports = entry.getValue();

                List<ReplaceSchemeRelateBomVO> replaceSchemeRelateBoms = imports.get(0).getReplaceSchemeRelateBomVOS();
                ReplaceSchemeEntity importReplaceSchemeEntity = ReplaceSchemeEntity.builder()
                        .schemeCode(schemeCode)
                        .schemeName(imports.get(0).getSchemeName())
                        .state(imports.get(0).getState())
                        .replaceStrategy(imports.get(0).getReplaceStrategy())
                        .approver(imports.get(0).getApprover())
                        .mainMaterialCode(imports.get(0).getMainMaterialCode())
                        .mainBomType(BomItemTypeEnum.ORDINARY_PARTS.getCode())
                        .mainMolecule(imports.get(0).getMainMolecule())
                        .mainDenominator(imports.get(0).getMainDenominator())
                        .replaceSchemeRelateBomVOS(replaceSchemeRelateBoms)
                        .createTime(imports.get(0).getCreateTime())
                        .build();
                List<ReplaceSchemeMaterialEntity> replaceSchemeMaterials = imports.stream().filter(res -> !res.getExistReplaceMaterialCode()).map(replaceSchemeImportDTO ->
                        ReplaceSchemeMaterialEntity.builder()
                                .schemeCode(schemeCode)
                                .replaceMaterialCode(replaceSchemeImportDTO.getReplaceMaterialCode())
                                .replaceBomType(BomItemTypeEnum.REPLACE_ITEM.getCode())
                                .replaceMolecule(replaceSchemeImportDTO.getReplaceMolecule())
                                .replaceDenominator(replaceSchemeImportDTO.getReplaceDenominator())
                                .priority(replaceSchemeImportDTO.getPriority())
                                .remark(replaceSchemeImportDTO.getRemark())
                                .build()).collect(Collectors.toList());
                importReplaceSchemeEntity.setSchemeMaterialEntities(replaceSchemeMaterials);

                Integer replaceSchemeId = imports.get(0).getReplaceSchemeId();
                if (Objects.nonNull(replaceSchemeId)) {
                    // 创建、生效状态可以修改替换方案,只能增加替代物料
                    replaceSchemeService.updateById(ReplaceSchemeEntity.builder().id(replaceSchemeId).updateBy(operationUsername).updateTime(nowDate).approver(importReplaceSchemeEntity.getApprover()).build());
                    replaceSchemeMaterialService.saveBatch(replaceSchemeMaterials);

                    if (ReplaceSchemeStateEnum.RELEASED.getCode() == importReplaceSchemeEntity.getState()) {
                        // 关联BOM
                        if ("覆盖".equals(imports.get(0).getRelateBomUpdateMethod())) {
                            // 删除关联的所有记录,然后重新添加
                            replaceBomMaterialService.removeAllRelateBomAndAgainAdd(replaceSchemeRelateBoms, schemeCode);
                        } else {
                            // 在原来基础上，新添加bom关联
                            replaceBomMaterialService.addNewRelateBom(replaceSchemeRelateBoms, schemeCode);
                        }
                    }
                } else {
                    replaceSchemeService.add(importReplaceSchemeEntity, operationUsername);
                }
                successCount += imports.size();
                importProgressService.updateProgress(importProgressKey, false, totalImportRecords.size(), successCount, failCount, fileName);
            }
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalImportRecords.size(), successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.error("excel导入数据错误", e);
            throw new ResponseException(RespCodeEnum.IMPORT_FAIL);
        } finally {
            // 释放锁
            importProgressService.releaseLock(lockKey);
            IOUtils.closeQuietly(inputStream);
        }
    }

    private List<ReplaceSchemeImportDTO> executeDataToTarget(Workbook importWorkbook, File templateFile, ExcelTemplateSetDTO excelTemplateSetDTO) throws IOException {
        List<ReplaceSchemeImportDTO> list = new ArrayList<>();
        Sheet importSheet = importWorkbook.getSheetAt(0);
        int rowTotal = importSheet.getPhysicalNumberOfRows() - 1;
        Workbook templateWorkbook = WorkbookFactory.create(templateFile);
        try {
            //清空模板中的导入数据防止执行公式占用大量内存，再创建一个空的sheet用于接收数据
            templateWorkbook.removeSheetAt(2);
            templateWorkbook.createSheet("导入数据");
            Sheet templateResourceSheet = templateWorkbook.getSheetAt(2);
            for (int i = 2; i <= rowTotal; i++) {
                // 模板只有第一行数据有公式映射,所有都写到第一行
                ExcelUtil.clearSheet(templateResourceSheet, 3, excelTemplateSetDTO.getColumnNum());
                Row templateResourceSheetRow = templateResourceSheet.getRow(2);
                if (templateResourceSheetRow == null) {
                    templateResourceSheetRow = templateResourceSheet.createRow(2);
                }
                for (int k = 0; k < excelTemplateSetDTO.getColumnNum(); k++) {
                    Row row = importSheet.getRow(i);
                    if (row == null) {
                        continue;
                    }
                    Cell xssfCell = row.getCell(k);
                    if (xssfCell != null) {
                        // 复制之前清除公式
                        ExcelDeleteRowUtils.clearExcelFormal(xssfCell);
                        ExcelUtil.copyCell(xssfCell, templateResourceSheetRow.createCell(k));
                    }
                }
                log.info("读取" + i + "条数据");
                // 打开工作簿时应用程序是否应执行完全重新计算。
                templateWorkbook.setForceFormulaRecalculation(true);
                // 强行刷新单元格公式 计算公式保存结果，但不改变公式
                BaseFormulaEvaluator.evaluateAllFormulaCells(templateWorkbook);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                templateWorkbook.write(outputStream);
                ByteArrayInputStream byteStream = new ByteArrayInputStream(outputStream.toByteArray());
                IOUtils.closeQuietly(outputStream);
                List<ReplaceSchemeImportDTO> read = EasyExcelUtil.read(byteStream, ReplaceSchemeImportDTO.class, 1, 2);
                if (!CollectionUtils.isEmpty(read)) {
                    ReplaceSchemeImportDTO saleOrderImportDTO = read.get(0);
                    list.add(saleOrderImportDTO);
                }
            }
            return list;
        } finally {
            ExcelUtil.closeWorkBook(templateWorkbook);
            ExcelUtil.closeWorkBook(importWorkbook);
        }
    }


    /**
     * 校验并转换数据，设置校验结果到源对象：一对多的数据，子数据不合法，整条数据都校验不通过
     */
    private List<ReplaceSchemeImportDTO> verifyFormat(List<ReplaceSchemeImportDTO> replaceSchemeImports) {
        List<String> replaceSchemeCodes = replaceSchemeImports.stream().map(ReplaceSchemeImportDTO::getSchemeCode).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, ReplaceSchemeEntity> codeReplaceSchemeEntityMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(replaceSchemeCodes)) {
            codeReplaceSchemeEntityMap = replaceSchemeService.lambdaQuery()
                    .in(ReplaceSchemeEntity::getSchemeCode, replaceSchemeCodes)
                    .list().stream().collect(Collectors.toMap(ReplaceSchemeEntity::getSchemeCode, v -> v));
        }

        boolean temp;
        StringBuilder verifyInfo;
        List<ReplaceSchemeImportDTO> canImports = new ArrayList<>();
        //1、单条数据校验
        for (ReplaceSchemeImportDTO replaceSchemeImportDTO : replaceSchemeImports) {
            temp = true;
            verifyInfo = new StringBuilder();
            if (StringUtils.isBlank(replaceSchemeImportDTO.getSchemeCode())) {
                verifyInfo.append("替代方案编号不能为空；");
                temp = false;
            } else {
                ReplaceSchemeEntity replaceScheme = codeReplaceSchemeEntityMap.get(replaceSchemeImportDTO.getSchemeCode());
                if (Objects.nonNull(replaceScheme)) {
                    if (ReplaceSchemeStateEnum.CREATED.getCode() == replaceScheme.getState() || ReplaceSchemeStateEnum.RELEASED.getCode() == replaceScheme.getState()) {
                        // 创建、生效状态可以修改替换方案,只能增加替代物料
                        replaceSchemeImportDTO.setReplaceSchemeId(replaceScheme.getId());

                        Integer importState = ReplaceSchemeStateEnum.getCodeByName(replaceSchemeImportDTO.getStateName());
                        String importMaterialReplaceStrategy = MaterialReplaceStrategyEnum.getCodeByName(replaceSchemeImportDTO.getReplaceStrategyName().trim());
                        if (!replaceScheme.getSchemeName().equals(replaceSchemeImportDTO.getSchemeName())
                                || !replaceScheme.getReplaceStrategy().equals(importMaterialReplaceStrategy)
                                || !replaceScheme.getMainMaterialCode().equals(replaceSchemeImportDTO.getMainMaterialCode())
                                || !replaceScheme.getState().equals(importState)
                                || !replaceScheme.getMainMolecule().equals(replaceSchemeImportDTO.getMainMolecule())
                                || !replaceScheme.getMainDenominator().equals(replaceSchemeImportDTO.getMainDenominator())) {
                            verifyInfo.append("主物料信息与已有替代方案不一致；");
                            temp = false;
                        }
                        // 查询出该方案已经关联的替代物料
                        List<ReplaceSchemeMaterialEntity> replaceSchemeMaterials = replaceSchemeMaterialService.lambdaQuery()
                                .eq(ReplaceSchemeMaterialEntity::getSchemeCode, replaceScheme.getSchemeCode())
                                .list();
                        List<ReplaceSchemeMaterialEntity> existMaterials = replaceSchemeMaterials.stream().filter(res -> res.getReplaceMaterialCode().equals(replaceSchemeImportDTO.getReplaceMaterialCode())).collect(Collectors.toList());
                        if (existMaterials.size() > 0) {
                            // 导入要支持修改关联bom，即使导入的替代物料在系统方案中已存在,也需要通过校验，但后续不对替代物料做操作
                            replaceSchemeImportDTO.setExistReplaceMaterialCode(true);
                            ReplaceSchemeMaterialEntity replaceSchemeMaterial = existMaterials.get(0);
                            if (!replaceSchemeMaterial.getPriority().equals(replaceSchemeImportDTO.getPriority())
                                    || !replaceSchemeMaterial.getReplaceMolecule().equals(replaceSchemeImportDTO.getReplaceMolecule())
                                    || !replaceSchemeMaterial.getReplaceDenominator().equals(replaceSchemeImportDTO.getReplaceDenominator())) {
                                verifyInfo.append("替代物料信息与已有替代方案不一致；");
                                temp = false;
                            }
                        }
                    } else {
                        //如果存在生效状态数据，不能更改
                        verifyInfo.append("系统存在相同替代方案编号的替代方案(非创建和生效)；");
                        temp = false;
                    }
                }
            }
            if (StringUtils.isBlank(replaceSchemeImportDTO.getSchemeName())) {
                verifyInfo.append("替代方案名称不能为空；");
                temp = false;
            }
            if (StringUtils.isBlank(replaceSchemeImportDTO.getReplaceStrategyName())) {
                verifyInfo.append("方案策略不能为空；");
                temp = false;
            } else {
                String materialReplaceStrategy = MaterialReplaceStrategyEnum.getCodeByName(replaceSchemeImportDTO.getReplaceStrategyName().trim());
                if (materialReplaceStrategy == null) {
                    verifyInfo.append("方案策略必须是：不限制。dfs3.15前历史版本可为混用替代、整批替代、手工替代、或者 整批 + 混用替代；");
                    temp = false;
                } else {
                    replaceSchemeImportDTO.setReplaceStrategy(materialReplaceStrategy);
                }
            }
            if (StringUtils.isBlank(replaceSchemeImportDTO.getMainMaterialCode())) {
                verifyInfo.append("主物料编码不能为空；");
                temp = false;
            } else {
                MaterialEntity mainMaterialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, replaceSchemeImportDTO.getMainMaterialCode()).one();
                if (mainMaterialEntity == null) {
                    verifyInfo.append("主物料不存在系统中；");
                    temp = false;
                }
            }
            if (replaceSchemeImportDTO.getMainMolecule() == null) {
                verifyInfo.append("主物料用量:分子不能为空；");
                temp = false;
            } else {
                if (replaceSchemeImportDTO.getMainMolecule() <= 0) {
                    verifyInfo.append("主物料用量:分子必须大于0；");
                    temp = false;
                }
            }
            if (replaceSchemeImportDTO.getMainDenominator() == null) {
                verifyInfo.append("主物料用量:分母不能为空；");
                temp = false;
            } else {
                if (replaceSchemeImportDTO.getMainDenominator() < 0) {
                    verifyInfo.append("主物料用量:分母必须大于0；");
                    temp = false;
                }
            }
            //开启了审批功能:审批人必填
            if (approveConfigService.getConfigByCode(ApproveModuleEnum.REPLACE_SCHEME.getCode())) {
                if (StringUtils.isBlank(replaceSchemeImportDTO.getApproverName())) {
                    verifyInfo.append("审批人不能为空；");
                    temp = false;
                } else {
                    SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getNickname, replaceSchemeImportDTO.getApproverName().trim()).eq(SysUserEntity::getEnabled, Constant.ENABLE).one();
                    if (sysUserEntity == null) {
                        verifyInfo.append("审批人在系统中不存在；");
                        temp = false;
                    } else {
                        replaceSchemeImportDTO.setApprover(sysUserEntity.getUsername());
                    }
                }
            }

            if (replaceSchemeImportDTO.getPriority() == null) {
                verifyInfo.append("替代物料优先级不能为空；");
                temp = false;
            } else {
                if (replaceSchemeImportDTO.getPriority() <= 0) {
                    verifyInfo.append("替代物料优先级必须为正整数；");
                    temp = false;
                }
            }
            if (StringUtils.isBlank(replaceSchemeImportDTO.getReplaceMaterialCode())) {
                verifyInfo.append("替代物料编码不能为空；");
                temp = false;
            } else {
                MaterialEntity replaceMaterialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, replaceSchemeImportDTO.getReplaceMaterialCode()).one();
                if (replaceMaterialEntity == null) {
                    verifyInfo.append("替代物料不存在系统中；");
                    temp = false;
                }
            }
            if (replaceSchemeImportDTO.getReplaceMolecule() == null) {
                verifyInfo.append("替代物料用量:分子不能为空；");
                temp = false;
            } else {
                if (replaceSchemeImportDTO.getReplaceMolecule() < 0) {
                    verifyInfo.append("替代物料用量:分子必须大于0；");
                    temp = false;
                }
            }
            if (replaceSchemeImportDTO.getReplaceDenominator() == null) {
                verifyInfo.append("替代物料用量:分母不能为空；");
                temp = false;
            } else {
                if (replaceSchemeImportDTO.getReplaceDenominator() < 0) {
                    verifyInfo.append("替代物料用量:分母必须大于0；");
                    temp = false;
                }
            }
            //校验状态
            if (StringUtils.isBlank(replaceSchemeImportDTO.getStateName())) {
                verifyInfo.append("状态字段必填，请确认；");
                temp = false;
            } else {
                if (!(replaceSchemeImportDTO.getStateName().equals(ReplaceSchemeStateEnum.CREATED.getName()) || replaceSchemeImportDTO.getStateName().equals(ReplaceSchemeStateEnum.RELEASED.getName()))) {
                    verifyInfo.append("状态字段只能是创建或生效，请确认；");
                    temp = false;
                } else {
                    replaceSchemeImportDTO.setState(ReplaceSchemeStateEnum.getCodeByName(replaceSchemeImportDTO.getStateName()));
                    //生效状态才需要导入关联BOM
                    if (ReplaceSchemeStateEnum.RELEASED.getCode() == replaceSchemeImportDTO.getState() && StringUtils.isNotBlank(replaceSchemeImportDTO.getBomNums())) {
                        List<String> bomNums = new ArrayList<>(Arrays.asList(replaceSchemeImportDTO.getBomNums().split(Constant.SEP)));

                        List<ReplaceSchemeRelateBomVO> replaceSchemeRelateBoms = new ArrayList<>();
                        for (String bomNum : bomNums) {
                            BomEntity one = bomService.lambdaQuery().eq(BomEntity::getBomNum, bomNum).one();
                            if (one == null) {
                                verifyInfo.append("BOM编码不存在，请确认；");
                                temp = false;
                                break;
                            } else {
                                //2.17，关联一个BOM时，BOM的子物料拓展字段有效
                                String extendOne = bomNums.size() > 1 ? null : replaceSchemeImportDTO.getExtendOne();

                                List<BomRawMaterialEntity> bomRawMaterialEntities = bomRawMaterialService.lambdaQuery()
                                        .eq(BomRawMaterialEntity::getCode, replaceSchemeImportDTO.getMainMaterialCode())
                                        .eq(BomRawMaterialEntity::getBomId, one.getId())
                                        .eq(StringUtils.isNotBlank(extendOne), BomRawMaterialEntity::getExtendOne, extendOne)
                                        .list();
                                if (CollectionUtils.isEmpty(bomRawMaterialEntities)) {
                                    verifyInfo.append("主物料不属于BOM子物料");
                                    temp = false;
                                    break;
                                }
                                ReplaceSchemeRelateBomVO build = ReplaceSchemeRelateBomVO.builder()
                                        .id(one.getId())
                                        .bomMaterialId(bomRawMaterialEntities.get(0).getId())
                                        .extendOne(extendOne)
                                        .build();
                                replaceSchemeRelateBoms.add(build);
                            }
                        }
                        replaceSchemeImportDTO.setReplaceSchemeRelateBomVOS(replaceSchemeRelateBoms);
                    }
                }
            }
            //相同方案的物料子物料不可重复
            List<ReplaceSchemeImportDTO> replaceSchemeImportDTOS1 = replaceSchemeImports.stream()
                    .filter(replaceSchemeImportDTO1 -> replaceSchemeImportDTO1.getSchemeCode().equals(replaceSchemeImportDTO.getSchemeCode()))
                    .collect(Collectors.toList());
            int size = replaceSchemeImportDTOS1.stream().map(ReplaceSchemeImportDTO::getReplaceMaterialCode).collect(Collectors.toSet()).size();
            //相同方案下有相同的子物料编码
            if (size != replaceSchemeImportDTOS1.size()) {
                verifyInfo.append("相同方案下的替代料数据不能重复；");
                temp = false;
            }

            replaceSchemeImportDTO.setVerifyPass(temp);
            if (Boolean.TRUE.equals(replaceSchemeImportDTO.getVerifyPass())) {
                canImports.add(replaceSchemeImportDTO);
                replaceSchemeImportDTO.setImportResult("数据校验通过");
            } else {
                replaceSchemeImportDTO.setImportResult(verifyInfo.toString());
            }
        }
        return canImports;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.REPLACE_SCHEME_IMPORT_PROGRESS);
    }

    @Override
    public void uploadCustomTemplate(MultipartFile file, String operationUsername) {
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName)) {
            throw new ResponseException(RespCodeEnum.FILE_NAME_NOT_EMPTY);
        }
        // 上传
        uploadService.uploadReferencedFile(UploadFileCodeEnum.REPLACE_SCHEME_TEMPLATE.getCode(), operationUsername, file);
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

    @Override
    public InputStream downloadCustomImportTemplate() throws IOException {
        byte[] download = uploadService.download(UploadFileCodeEnum.REPLACE_SCHEME_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            return new ByteArrayInputStream(download);
        }
        throw new ResponseException("未配置自定义转换模板");
    }

    /**
     * 获取转换表格文件
     *
     * @return
     * @throws IOException
     */
    private InputStream getTransferTemplate() throws IOException {
        InputStream inputStream;
        byte[] download = uploadService.download(UploadFileCodeEnum.REPLACE_SCHEME_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            inputStream = new ByteArrayInputStream(download);
        } else {
            //默认模板
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource resource = resolver.getResource("classpath:template/replaceSchemeTemplate.xlsx");
            inputStream = resource.getInputStream();
        }
        return inputStream;
    }
}
