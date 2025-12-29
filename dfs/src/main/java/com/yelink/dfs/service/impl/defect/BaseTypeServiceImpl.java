package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.constant.maintain.MaintainTypeDictEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.common.UniqueCodeGeneratorService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Service
public class BaseTypeServiceImpl implements BaseTypeService {
    @Resource
    private DictService dictService;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private NumberRuleService numberRuleService;


    /**
     * 获取类型列表
     *
     * @return
     */
    @Override
    public List<TypeEnumDTO> getTypeList(String typeCode, String name) {
        if (StringUtils.isBlank(typeCode)) {
            return new ArrayList<>();
        }
        List<DictEntity> dictEntities = dictService.getListByType(typeCode, name);
        if (CollectionUtils.isEmpty(dictEntities)) {
            return new ArrayList<>();
        }
        return dictEntities.stream().map(o -> TypeEnumDTO.builder()
                .code(o.getCode()).name(o.getName())
                .createByName(o.getCreateByName()).updateByName(o.getUpdateByName())
                .createTime(o.getCreateTime()).updateTime(o.getUpdateTime()).build())
                .collect(Collectors.toList());
    }

    /**
     * 添加所有类型
     *
     * @return
     */
    @Override
    public void addTypeList(List<TypeEnumDTO> list, String typeCode) {
        if (CollectionUtils.isEmpty(list) || StringUtils.isBlank(typeCode)) {
            return;
        }
        List<String> codes = list.stream().map(TypeEnumDTO::getCode).distinct().collect(Collectors.toList());
        if (codes.size() < list.size()) {
            throw new ResponseException(RespCodeEnum.BASE_TYPE_DUPLICATED_CODE);
        }
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, typeCode).in(DictEntity::getCode, codes);
        List<DictEntity> dictEntities = dictService.list(wrapper);
        if (!CollectionUtils.isEmpty(dictEntities)) {
            throw new ResponseException(RespCodeEnum.BASE_TYPE_DUPLICATED_CODE);
        }
        Date date = new Date();
        List<DictEntity> entities = list.stream()
                .map(o -> DictEntity.builder().code(o.getCode()).name(o.getName()).type(typeCode).createTime(date).build())
                .collect(Collectors.toList());
        dictService.saveBatch(entities);
    }

    /**
     * 删除所有类型
     *
     * @return
     */
    @Override
    public void removeAllType(String typeCode) {
        if (StringUtils.isBlank(typeCode)) {
            return;
        }
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, typeCode);
        dictService.remove(wrapper);
    }

    /**
     * 添加单个类型
     *
     * @return
     */
    @Override
    public void addType(String typeCode, TypeEnumDTO dto, String username) {
        if (StringUtils.isBlank(typeCode)) {
            return;
        }

        // 基础类型编码生成逻辑调整
        if (Objects.nonNull(dto.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(dto.getNumberRuleId());

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(dto.getCode())) {
                Map<String, String> numberMap = new HashMap<>();
                numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), dto.getCode());
                ruleSeqBuilder.numberMap(numberMap);
            }

            // 创建自定义重复检查函数（因为操作的是字典表）
            Function<String, Boolean> duplicateChecker = code -> {
                LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getCode, code);
                return dictService.count(wrapper) > 0;
            };

            // 生成唯一编码
            UniqueCodeGeneratorService uniqueCodeGeneratorService = SpringUtil.getBean(UniqueCodeGeneratorService.class);
            String uniqueCode = uniqueCodeGeneratorService.generateUniqueCodeString(ruleSeqBuilder.build(), duplicateChecker);
            dto.setCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(dto.getCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 检查重复
                LambdaQueryWrapper<DictEntity> codeWrapper = new LambdaQueryWrapper<>();
                codeWrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getCode, dto.getCode());
                if (dictService.count(codeWrapper) > 0) {
                    throw new ResponseException(RespCodeEnum.BASE_TYPE_DUPLICATED_CODE);
                }
            }
        }

        // 校验名称是否重复
        LambdaQueryWrapper<DictEntity> nameWrapper = new LambdaQueryWrapper<>();
        nameWrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getName, dto.getName());
        if (dictService.count(nameWrapper) > 0) {
            throw new ResponseException(RespCodeEnum.BASE_TYPE_DUPLICATED_NAME);
        }
        DictEntity entity = DictEntity.builder().code(dto.getCode()).name(dto.getName()).type(typeCode)
                .createBy(username).createTime(new Date()).build();
        dictService.save(entity);
    }

    /**
     * 修改单个类型
     *
     * @return
     */
    @Override
    public void updateType(String typeCode, TypeEnumDTO dto, String username) {
        if (StringUtils.isBlank(typeCode)) {
            return;
        }
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getCode, dto.getCode());
        DictEntity entity = dictService.getOne(wrapper);
        if (entity != null) {
            DictEntity dictEntity = getEntityByName(typeCode, dto.getName());
            if (dictEntity != null && !dictEntity.getId().equals(entity.getId())) {
                throw new ResponseException(RespCodeEnum.BASE_TYPE_DUPLICATED_NAME);
            }
            entity.setName(dto.getName());
            entity.setUpdateBy(username);
            entity.setUpdateTime(new Date());
            dictService.updateById(entity);
        }
    }

    /**
     * 删除单个类型
     *
     * @return
     */
    @Override
    public void removeTypeByCode(String typeCode, String code) {
        if (StringUtils.isBlank(typeCode) || StringUtils.isBlank(code)) {
            return;
        }
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getCode, code);
        dictService.remove(wrapper);
    }

    @Override
    public DictEntity getEntityByCode(String typeCode, String code) {
        if (StringUtils.isBlank(typeCode) || StringUtils.isBlank(code)) {
            return null;
        }
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getCode, code);
        DictEntity entity = dictService.getOne(wrapper);
        if (entity == null) {
            return null;
        }
        return entity;
    }

    @Override
    public DictEntity getEntityByName(String typeCode, String name) {
        if (StringUtils.isBlank(typeCode) || StringUtils.isBlank(name)) {
            return null;
        }
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, typeCode).eq(DictEntity::getName, name);
        DictEntity entity = dictService.getOne(wrapper);
        if (entity == null) {
            return null;
        }
        return entity;
    }

    /**
     * 获取不良类型名称
     *
     * @param defectType
     * @return
     */
    @Override
    public String getDefectTypeNameByCode(String defectType) {
        DictEntity entity = getEntityByCode(DefectTypeDictEnum.DEFECT_TYPE.getCode(), defectType);
        return entity == null ? null : entity.getName();
    }

    /**
     * 获取不良类型编号
     *
     * @param defectTypeName
     * @return
     */
    @Override
    public String getDefectTypeByName(String defectTypeName) {
        DictEntity entity = getEntityByName(DefectTypeDictEnum.DEFECT_TYPE.getCode(), defectTypeName);
        return entity == null ? null : entity.getCode();
    }

    /**
     * 获取维修类型名称
     *
     * @param maintainType
     * @return
     */
    @Override
    public String getMaintainTypeNameByCode(String maintainType) {
        DictEntity entity = getEntityByCode(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), maintainType);
        return entity == null ? null : entity.getName();
    }

    /**
     * 获取维修类型编号
     *
     * @param maintainTypeName
     * @return
     */
    @Override
    public String getMaintainTypeByName(String maintainTypeName) {
        DictEntity entity = getEntityByName(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), maintainTypeName);
        return entity == null ? null : entity.getCode();
    }


    /**
     * 模糊查询获取不良类型编号
     *
     * @param defectTypeName
     * @return
     */
    @Override
    public List<String> getDefectTypesByLikeName(String defectTypeName) {
        if (StringUtils.isBlank(defectTypeName)) {
            return new ArrayList<>();
        }
        List<DictEntity> list = dictService.lambdaQuery()
                .eq(DictEntity::getType, DefectTypeDictEnum.DEFECT_TYPE.getCode())
                .like(DictEntity::getName, defectTypeName)
                .list();
        return list.stream().map(DictEntity::getCode).collect(Collectors.toList());
    }


}
