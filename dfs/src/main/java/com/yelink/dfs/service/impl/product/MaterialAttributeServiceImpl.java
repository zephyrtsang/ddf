package com.yelink.dfs.service.impl.product;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.product.MaterialAttributeDataTypeEnum;
import com.yelink.dfs.constant.product.MaterialAttributeInputTypeEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.product.dto.MaterialAttributeSelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialAttributeImportDTO;
import com.yelink.dfs.mapper.product.MaterialAttributeMapper;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.product.MaterialAttributeService;
import com.yelink.dfs.service.product.MaterialAttributeTypeService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeTypeEntity;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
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
 * @Date 2021-04-14 14:20
 */
@Slf4j
@Service
@AllArgsConstructor
public class MaterialAttributeServiceImpl extends ServiceImpl<MaterialAttributeMapper, MaterialAttributeEntity> implements MaterialAttributeService {

    private SysUserService sysUserService;
    private MaterialAttributeTypeService materialAttributeTypeService;
    private ImportProgressService importProgressService;
    private ImportDataRecordService importDataRecordService;

    @Override
    public Page<MaterialAttributeEntity> getList(MaterialAttributeSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();
        LambdaQueryWrapper<MaterialAttributeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getAttributeCode()), MaterialAttributeEntity::getAttributeCode, selectDTO.getAttributeCode())
                .like(StringUtils.isNotBlank(selectDTO.getAttributeName()), MaterialAttributeEntity::getAttributeName, selectDTO.getAttributeName())
                .like(StringUtils.isNotBlank(selectDTO.getUnit()), MaterialAttributeEntity::getUnit, selectDTO.getUnit())
                .in(CollectionUtils.isNotEmpty(selectDTO.getAttributeCodeList()), MaterialAttributeEntity::getAttributeCode, selectDTO.getAttributeCodeList())
        ;
        // 父级分类名称
        if (StringUtils.isNotBlank(selectDTO.getParentName())) {
            List<String> parentCodes = materialAttributeTypeService.lambdaQuery().select(MaterialAttributeTypeEntity::getAttributeTypeCode)
                    .like(MaterialAttributeTypeEntity::getAttributeTypeName, selectDTO.getParentName()).list()
                    .stream().map(MaterialAttributeTypeEntity::getAttributeTypeCode).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(parentCodes)) {
                return new Page<>();
            }
            wrapper.in(MaterialAttributeEntity::getParentCode, parentCodes);
        }
        // 分类编码
        if (StringUtils.isNotBlank(selectDTO.getAttributeTypeCodes())) {
            List<String> attributeTypeCodes = Arrays.stream(selectDTO.getAttributeTypeCodes().split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(MaterialAttributeEntity::getParentCode, attributeTypeCodes);
        }
        // 状态
        if (StringUtils.isNotBlank(selectDTO.getStates())) {
            List<Integer> states = Arrays.stream(selectDTO.getStates().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(MaterialAttributeEntity::getState, states);
        }
        Page<MaterialAttributeEntity> page = this.page(new Page<>(current, size), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        // 展示名称
        showName(page.getRecords());
        return page;
    }

    private void showName(List<MaterialAttributeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<String> usernameSet = list.stream().map(MaterialAttributeEntity::getCreateBy).filter(Objects::nonNull).collect(Collectors.toSet());
        usernameSet.addAll(list.stream().map(MaterialAttributeEntity::getUpdateBy).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<String, String> nickNames = sysUserService.getUserNameNickMap(new ArrayList<>(usernameSet));
        List<MaterialAttributeTypeEntity> typeEntities = materialAttributeTypeService.lambdaQuery().list();
        Map<String, String> typeNameMap = typeEntities.stream().collect(Collectors.toMap(MaterialAttributeTypeEntity::getAttributeTypeCode, MaterialAttributeTypeEntity::getAttributeTypeName));
        Map<String, String> parentFullMap = typeEntities.stream().collect(Collectors.toMap(MaterialAttributeTypeEntity::getAttributeTypeCode, MaterialAttributeTypeEntity::getFullAttributeTypeCode));
        Map<String, String> fullParentNameMap = new HashMap<>();
        for (MaterialAttributeEntity entity : list) {
            entity.setCreateByName(nickNames.get(entity.getCreateBy()));
            entity.setUpdateByName(nickNames.get(entity.getUpdateBy()));
            // 关联状态名
            entity.setStateName(MaterialStateEnum.getNameByCode(entity.getState()));
            // 数据类型名称
            entity.setDataTypeName(MaterialAttributeDataTypeEnum.getNameByCode(entity.getDataType()));
            // 输入框类型名称
            entity.setInputTypeName(MaterialAttributeInputTypeEnum.getNameByCode(entity.getInputType()));
            // 父级分类名称
            String parentCode = entity.getParentCode();
            entity.setParentName(typeNameMap.get(parentCode));
            // 父级分类全路径名称，以"/"拼接，如一类/二类/三类
            String fullParentName = fullParentNameMap.get(parentCode);
            if (StringUtils.isBlank(fullParentName)) {
                String fullParentCode = parentFullMap.get(parentCode);
                entity.setFullParentCode(fullParentCode);
                List<String> parentCodes = Arrays.stream(fullParentCode.split(Constants.SPOT_SPLIT)).collect(Collectors.toList());
                StringBuilder sb = new StringBuilder();
                for (String typeCode : parentCodes) {
                    sb.append(typeNameMap.get(typeCode)).append("/");
                }
                fullParentName = sb.substring(0, sb.length() - 1);
                fullParentNameMap.put(parentCode, fullParentName);
            }
            entity.setFullParentName(fullParentName);
        }
    }

    @Override
    public void delete(Integer id) {
        this.removeById(id);
    }

    @Override
    public MaterialAttributeEntity detail(Integer id) {
        MaterialAttributeEntity entity = this.getById(id);
        showName(Stream.of(entity).collect(Collectors.toList()));
        return entity;
    }

    @Override
    public void saveEntity(MaterialAttributeEntity entity) {
        if (StringUtils.isBlank(entity.getAttributeCode())) {
            entity.setAttributeCode(RandomUtil.randomString(10));
        }
        Long count = this.lambdaQuery().eq(MaterialAttributeEntity::getAttributeCode, entity.getAttributeCode()).count();
        if (count > 0) {
            throw new ResponseException("物料属性编码重复");
        }
        Long count1 = this.lambdaQuery().eq(MaterialAttributeEntity::getAttributeName, entity.getAttributeName()).count();
        if (count1 > 0) {
            throw new ResponseException("物料属性名称重复");
        }
        entity.setState(MaterialStateEnum.CREATE.getCode());
        this.save(entity);
    }

    @Override
    public void updateEntity(MaterialAttributeEntity entity) {
        this.updateById(entity);
    }

    @Override
    public Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username) {
        List<MaterialAttributeEntity> list = this.lambdaQuery().in(MaterialAttributeEntity::getId, batchApprovalDTO.getIds()).list();
        // 改状态时，要求状态都是一样的才能改
        long stateCount = list.stream().map(MaterialAttributeEntity::getState).distinct().count();
        if (stateCount > 1) {
            throw new ResponseException(RespCodeEnum.MUST_BE_IN_THE_SAME_STATE_TO_MODIFY);
        }
        return this.lambdaUpdate().in(MaterialAttributeEntity::getId, batchApprovalDTO.getIds())
                .set(MaterialAttributeEntity::getState, batchApprovalDTO.getState())
                .set(MaterialAttributeEntity::getUpdateTime, new Date())
                .set(MaterialAttributeEntity::getUpdateBy, username)
                .update();
    }

    @Async
    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        final String lockKey = RedisKeyPrefix.MATERIAL_ATTRIBUTE_IMPORT_LOCK;
        importProgressKey = RedisKeyPrefix.MATERIAL_ATTRIBUTE_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
            List<MaterialAttributeImportDTO> totalImportRecords = EasyExcelUtil.read(inputStream, MaterialAttributeImportDTO.class, 1, 2);
            //2、校验数据
            List<MaterialAttributeImportDTO> canImportRecords = verifyFormat(totalImportRecords);

            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, MaterialAttributeImportDTO.class, operationUsername);
            //4、保存导入记录
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(MaterialAttributeImportDTO::getVerifyPass).count();
            Date nowDate = new Date();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.MATERIAL_ATTRIBUTE_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.MATERIAL_ATTRIBUTE_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(nowDate)
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(nowDate)
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //5、保存数据
            int successCount = canImportRecords.size(), failCount = totalImportRecords.size() - canImportRecords.size();
            // 新增
            List<MaterialAttributeEntity> list = JacksonUtil.convertArray(canImportRecords, MaterialAttributeEntity.class);
            for (MaterialAttributeEntity entity : list) {
                entity.setCreateBy(operationUsername);
                entity.setUpdateBy(operationUsername);
                entity.setCreateTime(entity.getCreateTime());
                entity.setUpdateTime(nowDate);
            }
            this.saveBatch(list);
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalImportRecords.size(), successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.error("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(inputStream);
            importProgressService.releaseLock(lockKey);
        }
    }

    private List<MaterialAttributeImportDTO> verifyFormat(List<MaterialAttributeImportDTO> imports) {
        log.info("校验物料属性导入数据：{}", JSONObject.toJSONString(imports));

        List<MaterialAttributeImportDTO> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;
        for (MaterialAttributeImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;

            // 属性编码
            if (StringUtils.isBlank(importDTO.getAttributeCode())) {
                importResult.append("属性编码不能为空；");
                canImport = false;
            } else {
                Long count = this.lambdaQuery().eq(MaterialAttributeEntity::getAttributeCode, importDTO.getAttributeCode()).count();
                if (count > 0) {
                    importResult.append("属性编码已存在；");
                    canImport = false;
                }
            }
            // 属性名称
            if (StringUtils.isBlank(importDTO.getAttributeName())) {
                importResult.append("属性名称不能为空；");
                canImport = false;
            } else {
                Long count = this.lambdaQuery().eq(MaterialAttributeEntity::getAttributeName, importDTO.getAttributeName()).count();
                if (count > 0) {
                    importResult.append("属性名称已存在；");
                    canImport = false;
                }
            }
            // 上级分类编码
            if (StringUtils.isBlank(importDTO.getParentCode())) {
                importResult.append("上级分类编码不能为空；");
                canImport = false;
            } else {
                Long count = materialAttributeTypeService.lambdaQuery().eq(MaterialAttributeTypeEntity::getAttributeTypeCode, importDTO.getParentCode()).count();
                if (count == 0) {
                    importResult.append("上级分类编码不存在；");
                    canImport = false;
                }
            }
            // 字段类型名称
            if (StringUtils.isBlank(importDTO.getDataTypeName())) {
                importResult.append("字段类型名称不能为空；");
                canImport = false;
            } else {
                String dataType = MaterialAttributeDataTypeEnum.getCodeByName(importDTO.getDataTypeName());
                if (StringUtils.isBlank(dataType)) {
                    importResult.append("字段类型名称不合法；");
                    canImport = false;
                }
                importDTO.setDataType(dataType);
            }
            // 输入框类型名称
            if (StringUtils.isNotBlank(importDTO.getInputTypeName())) {
                String inputType = MaterialAttributeInputTypeEnum.getCodeByName(importDTO.getInputTypeName());
                if (StringUtils.isBlank(inputType)) {
                    importResult.append("输入框类型名称不合法；");
                    canImport = false;
                }
                importDTO.setInputType(inputType);
            }
            // 状态
            if (Constant.TRUE.equals(importDTO.getIsRelease())) {
                importDTO.setState(MaterialStateEnum.RELEASE.getCode());
            } else {
                importDTO.setState(MaterialStateEnum.CREATE.getCode());
            }

            importDTO.setVerifyPass(canImport);
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                importDTO.setCreateTime(Objects.nonNull(importDTO.getCreateTime()) ? importDTO.getCreateTime() : new Date());
                canImports.add(importDTO);
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(importResult.toString());
            }
        }
        return canImports;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.MATERIAL_ATTRIBUTE_IMPORT_PROGRESS);
    }

}
