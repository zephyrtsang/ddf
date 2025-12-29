package com.yelink.dfs.service.impl.product;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.MaterialConfigFieldEntity;
import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfs.open.v2.common.config.vo.MaterialExtendUsingFieldVO;
import com.yelink.dfs.mapper.product.MaterialConfigFieldMapper;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.product.MaterialConfigFieldService;
import com.yelink.dfs.service.product.MaterialTypeConfigFieldService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.InputTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.common.config.FormFieldOptionDTO;
import com.yelink.dfscommon.dto.common.config.FormFieldRuleSycnDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-07-19 16:35
 */
@Service
public class MaterialConfigFieldServiceImpl extends ServiceImpl<MaterialConfigFieldMapper, MaterialConfigFieldEntity> implements MaterialConfigFieldService {

    @Resource
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @Resource
    private MaterialTypeConfigFieldService materialTypeConfigFieldService;

    @Override
    public void update(MaterialConfigFieldEntity entity) {
        // 如果自定义名称为空，则默认取默认字段名称
        if (StringUtils.isBlank(entity.getFieldName())) {
            entity.setFieldName(entity.getDefaultFieldName());
        }
        // 名称不能重复
        Long count = this.lambdaQuery().eq(MaterialConfigFieldEntity::getFieldName, entity.getFieldName()).ne(MaterialConfigFieldEntity::getId, entity.getId()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.MATERIAL_CONFIG_FIELD_NAME_NOT_REPEAT);
        }
        this.updateById(entity);
        // 同步更新到  物料类型可配置字段配置表
        MaterialTypeConfigFieldService materialTypeConfigFieldService = SpringUtil.getBean(MaterialTypeConfigFieldService.class);
        materialTypeConfigFieldService.lambdaUpdate()
                .eq(MaterialTypeConfigFieldEntity::getFieldCode, entity.getFieldCode())
                .set(MaterialTypeConfigFieldEntity::getFieldName, entity.getFieldName())
                .set(MaterialTypeConfigFieldEntity::getRemark, entity.getRemark())
                .set(MaterialTypeConfigFieldEntity::getIsChange, entity.getIsChange())
                .set(MaterialTypeConfigFieldEntity::getIsNotNull, entity.getIsNotNull())
                .set(MaterialTypeConfigFieldEntity::getIsUsing, entity.getIsUsing())
                .update();
    }

    @Override
    public void setExcelPropertyAnnotationVale(Class<?> exportClass) {
        // 查询所有的物料可配置字段
        List<Field> fields = Arrays.stream(exportClass.getDeclaredFields())
                .filter(field -> !Objects.isNull(field.getAnnotation(ExcelProperty.class)))
                .toList();
        Map<String, Field> nameFieldMap = fields.stream().collect(Collectors.toMap(Field::getName, v -> v));
        List<MaterialExtendUsingFieldVO> fieldNames = materialTypeConfigFieldService.listUsing();
        try {
            for (MaterialExtendUsingFieldVO fieldEntity : fieldNames) {
                Field field = nameFieldMap.get(fieldEntity.getFieldCode());
                if (Objects.isNull(field)) {
                    continue;
                }
                field.setAccessible(true);
                ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
                //获取该对象的代理对象
                InvocationHandler invocationHandler = Proxy.getInvocationHandler(annotation);
                //通过反射获取代理对象里面的memberValues(里面有注解值)
                Field memberValues = invocationHandler.getClass().getDeclaredField("memberValues");
                memberValues.setAccessible(true);
                // 设置注解value新的值  @ExcelProperty(value = "扩展字段1")
                Map<String, Object> map = (Map<String, Object>) memberValues.get(invocationHandler);
                map.put("value", new String[]{fieldEntity.getFieldName()});
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.error("配置的可扩展物料字段名称替换出错", e);
            throw new ResponseException("配置的可扩展物料字段名称替换出错");
        }
    }

    @Override
    public void syncUpdate(List<MaterialTypeConfigFieldEntity> typeList) {
        if (CollectionUtils.isEmpty(typeList)) {
            return;
        }
        // 同步更新是否启用
        List<String> fieldCodes = typeList.stream().filter(o -> Boolean.TRUE.equals(o.getIsUsing()))
                .map(MaterialTypeConfigFieldEntity::getFieldCode).collect(Collectors.toList());
        this.lambdaUpdate().in(MaterialConfigFieldEntity::getFieldCode, fieldCodes)
                .set(MaterialConfigFieldEntity::getIsUsing, Boolean.TRUE)
                .update();
    }

    @Override
    public void sycnMaterialTypeOptionConf(FormFieldRuleSycnDTO sycnDTO) {
        // 将配置同步更新到物料类型配置中
        MaterialTypeConfigFieldService typeConfigFieldService = SpringUtil.getBean(MaterialTypeConfigFieldService.class);
        FormFieldOptionDTO optionDTO = sycnDTO.getOptionDTO();
        String fieldCode = sycnDTO.getFieldCode();
        switch (optionDTO.getType()) {
            case Constants.API:
                typeConfigFieldService.lambdaUpdate()
                        .eq(MaterialTypeConfigFieldEntity::getFieldCode, fieldCode)
                        .set(MaterialTypeConfigFieldEntity::getInputType, optionDTO.getInputType())
                        .set(MaterialTypeConfigFieldEntity::getOptionValuesType, optionDTO.getType())
                        .set(MaterialTypeConfigFieldEntity::getRelatedApiCode, optionDTO.getRelatedApiCode())
                        .set(MaterialTypeConfigFieldEntity::getAllOption, null)
                        .set(MaterialTypeConfigFieldEntity::getFormula, null)
                        .update();
                break;
            case Constants.FORMULA:
                typeConfigFieldService.lambdaUpdate()
                        .eq(MaterialTypeConfigFieldEntity::getFieldCode, fieldCode)
                        .set(MaterialTypeConfigFieldEntity::getOptionValuesType, optionDTO.getType())
                        .set(MaterialTypeConfigFieldEntity::getFormula, optionDTO.getFormula())
                        .set(MaterialTypeConfigFieldEntity::getInputType, InputTypeEnum.INPUT.getType())
                        .set(MaterialTypeConfigFieldEntity::getSubType, optionDTO.getSubType())
                        .set(MaterialTypeConfigFieldEntity::getRelatedApiCode, null)
                        .set(MaterialTypeConfigFieldEntity::getAllOption, null)
                        .update();
                break;
            case Constants.TIME_FORMULA:
                typeConfigFieldService.lambdaUpdate()
                        .eq(MaterialTypeConfigFieldEntity::getFieldCode, fieldCode)
                        .set(MaterialTypeConfigFieldEntity::getOptionValuesType, optionDTO.getType())
                        .set(MaterialTypeConfigFieldEntity::getFormula, optionDTO.getFormula())
                        .set(MaterialTypeConfigFieldEntity::getInputType, InputTypeEnum.DATE_TIME_PICKER.getType())
                        .set(MaterialTypeConfigFieldEntity::getRelatedApiCode, null)
                        .set(MaterialTypeConfigFieldEntity::getAllOption, null)
                        .update();
                break;
            case Constants.TABLE:
                // 表单选项值字段校验
                formFieldRuleConfigService.fieldJudge(optionDTO);
                // 根据显示顺序排列数据
                List<FormFieldOptionDTO.EnumDTO> orderEnums = optionDTO.getEnums().stream()
                        .peek(o -> o.setIsBan(false))
                        .sorted(Comparator.comparing(FormFieldOptionDTO.EnumDTO::getShowOrder))
                        .collect(Collectors.toList());
                Map<String, FormFieldOptionDTO.EnumDTO> map = orderEnums.stream().collect(Collectors.toMap(FormFieldOptionDTO.EnumDTO::getValue, o -> o));
                // 用户删除数据后仅对删除的数据进行禁用处理，不进行硬删除
                List<FormFieldRuleConfigEntity> ruleConfigEntities = formFieldRuleConfigService.lambdaQuery().eq(FormFieldRuleConfigEntity::getRoute, sycnDTO.getRoute())
                        .eq(FormFieldRuleConfigEntity::getFieldCode, fieldCode)
                        .list();
                String allOption = ruleConfigEntities.get(0).getAllOption();
                if (StringUtils.isNotBlank(allOption)) {
                    List<FormFieldOptionDTO.EnumDTO> historyEnums = JSON.parseArray(allOption, FormFieldOptionDTO.EnumDTO.class);
                    for (FormFieldOptionDTO.EnumDTO historyEnum : historyEnums) {
                        if (!map.containsKey(historyEnum.getValue())) {
                            historyEnum.setIsBan(true);
                            orderEnums.add(historyEnum);
                        }
                    }
                }

                // 如果为枚举，转换为json存入数据库
                String enums = JSON.toJSONString(orderEnums);
                typeConfigFieldService.lambdaUpdate()
                        .eq(MaterialTypeConfigFieldEntity::getFieldCode, fieldCode)
                        .set(MaterialTypeConfigFieldEntity::getInputType, optionDTO.getInputType())
                        .set(MaterialTypeConfigFieldEntity::getOptionValuesType, optionDTO.getType())
                        .set(MaterialTypeConfigFieldEntity::getAllOption, enums)
                        .set(MaterialTypeConfigFieldEntity::getRelatedApiCode, null)
                        .set(MaterialTypeConfigFieldEntity::getFormula, null)
                        .update();
                break;
            default:
                // 人工输入
                typeConfigFieldService.lambdaUpdate()
                        .eq(MaterialTypeConfigFieldEntity::getFieldCode, fieldCode)
                        .set(MaterialTypeConfigFieldEntity::getInputType, optionDTO.getInputType())
                        .set(MaterialTypeConfigFieldEntity::getOptionValuesType, null)
                        .set(MaterialTypeConfigFieldEntity::getAllOption, null)
                        .set(MaterialTypeConfigFieldEntity::getRelatedApiCode, null)
                        .set(MaterialTypeConfigFieldEntity::getFormula, null)
                        .update();
                break;
        }
    }

    @Override
    public FormFieldOptionDTO getOptionConf(Integer id) {
        MaterialConfigFieldEntity ruleConfigEntity = this.getById(id);
        List<FormFieldOptionDTO.EnumDTO> enums = null;
        if (StringUtils.isNotBlank(ruleConfigEntity.getOptionValuesType()) && ruleConfigEntity.getOptionValuesType().equals(Constants.TABLE)) {
            enums = JSON.parseArray(ruleConfigEntity.getAllOption(), FormFieldOptionDTO.EnumDTO.class);
            enums = enums.stream().filter(o -> !o.getIsBan()).collect(Collectors.toList());
        }
        return FormFieldOptionDTO.builder()
                .id(id)
                .inputType(ruleConfigEntity.getInputType())
                .type(ruleConfigEntity.getOptionValuesType())
                .enums(enums)
                .relatedApiCode(ruleConfigEntity.getRelatedApiCode())
                .formula(ruleConfigEntity.getFormula())
                .subType(ruleConfigEntity.getSubType())
                .build();
    }

    @Override
    public void batchUpdate(List<MaterialConfigFieldEntity> list) {
        // 参数校验：如果传入的列表为空，直接返回
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 1. 处理自定义名称为空的情况，如果fieldName为空，则使用默认字段名称
        list.forEach(entity -> {
            if (StringUtils.isBlank(entity.getFieldName())) {
                entity.setFieldName(entity.getDefaultFieldName());
            }
        });
        // 2. 检查list中的名称是否重复
        Map<String, Long> fieldNameCountMap = list.stream()
                .map(MaterialConfigFieldEntity::getFieldName)
                .collect(Collectors.groupingBy(fieldName -> fieldName, Collectors.counting()));
        boolean hasRepeat = fieldNameCountMap.values().stream().anyMatch(count -> count > 1);
        if (hasRepeat) {
            throw new ResponseException(RespCodeEnum.MATERIAL_CONFIG_FIELD_NAME_NOT_REPEAT);
        }
        // 3. 批量更新主表数据
        this.updateBatchById(list);
        // 4. 同步更新到物料类型配置字段表
        MaterialTypeConfigFieldService materialTypeConfigFieldService = SpringUtil.getBean(MaterialTypeConfigFieldService.class);
        list.forEach(entity -> materialTypeConfigFieldService.lambdaUpdate()
                .eq(MaterialTypeConfigFieldEntity::getFieldCode, entity.getFieldCode())
                .set(MaterialTypeConfigFieldEntity::getFieldName, entity.getFieldName())
                .set(MaterialTypeConfigFieldEntity::getRemark, entity.getRemark())
                .set(MaterialTypeConfigFieldEntity::getIsChange, entity.getIsChange())
                .set(MaterialTypeConfigFieldEntity::getIsNotNull, entity.getIsNotNull())
                .set(MaterialTypeConfigFieldEntity::getIsUsing, entity.getIsUsing())
                .update());
    }
}
